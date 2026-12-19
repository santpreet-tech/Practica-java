package ui;

import model.Assignment;
import model.Evaluator;
import model.Poster;
import model.Status;
import service.EvaluationService;
import service.EvaluatorService;
import service.PosterService;
import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Assigns posters to evaluators, prevents duplicates, and filters assignment statuses.
 */
public class AssignmentPanel extends BasePanel {
    private final PosterService posterService = new PosterService();
    private final EvaluatorService evaluatorService = new EvaluatorService();
    private final EvaluationService evaluationService = new EvaluationService();

    private final JComboBox<Poster> posterCombo = new JComboBox<>();
    private final JComboBox<Evaluator> evaluatorCombo = new JComboBox<>();
    private final JButton assignButton = new JButton("Assign");
    private final JComboBox<String> filterCombo = new JComboBox<>(new String[]{"All", "Pending", "Done"});

    private final DefaultTableModel tableModel;
    private final JTable assignmentTable;

    private List<Assignment> cachedAssignments = new ArrayList<>();
    private Map<String, Poster> posterMap = new HashMap<>();
    private Map<String, Evaluator> evaluatorMap = new HashMap<>();

    public AssignmentPanel(MainFrame mainFrame) {
        super(mainFrame);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel topBar = buildAssignBar();

        tableModel = UiUtil.createReadOnlyModel("Assignment ID", "Poster", "Evaluator", "Status");
        assignmentTable = new JTable(tableModel);
        UiUtil.styleTable(assignmentTable);
        assignmentTable.setDefaultRenderer(Object.class, new StatusRowRenderer());

        assignmentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int viewRow = assignmentTable.getSelectedRow();
                    if (viewRow >= 0) {
                        int modelRow = assignmentTable.convertRowIndexToModel(viewRow);
                        int assignmentId = (int) tableModel.getValueAt(modelRow, 0);
                        String statusText = String.valueOf(tableModel.getValueAt(modelRow, 3));
                        if (Status.PENDING.name().equals(statusText)) {
                            mainFrame.openScoreEntryForAssignment(assignmentId);
                        }
                    }
                }
            }
        });

        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        tablePanel.setBackground(UiUtil.CARD_BG);
        tablePanel.setBorder(UiUtil.createTitledBorder("Evaluation Assignments (Double-click PENDING row to score)"));
        tablePanel.add(buildFilterBar(), BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel buildAssignBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(UiUtil.createTitledBorder("Create Evaluation Assignment"));

        assignButton.setBackground(UiUtil.ACCENT_BLUE);
        assignButton.setForeground(Color.WHITE);

        panel.add(new JLabel("Poster:"));
        panel.add(posterCombo);
        panel.add(new JLabel("Evaluator:"));
        panel.add(evaluatorCombo);
        panel.add(assignButton);

        assignButton.addActionListener(e -> handleAssign());
        return panel;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        bar.setOpaque(false);
        bar.add(new JLabel("Filter Status:"));
        bar.add(filterCombo);
        filterCombo.addActionListener(e -> applyStatusFilter());
        return bar;
    }

    private void handleAssign() {
        Poster selectedPoster = (Poster) posterCombo.getSelectedItem();
        Evaluator selectedEvaluator = (Evaluator) evaluatorCombo.getSelectedItem();
        if (selectedPoster == null || selectedEvaluator == null) {
            UiUtil.showWarning(this, "Please select both a poster and an evaluator.");
            return;
        }

        assignButton.setEnabled(false);
        runAsync("Creating assignment...", () -> {
            int newId = evaluationService.assign(
                    selectedPoster.getSubmissionId(),
                    selectedEvaluator.getEvaluatorId());
            return new AssignResult(newId, loadSnapshot());
        }, result -> {
            applySnapshot(result.snapshot());
            UiUtil.showInfo(this, "Assignment #" + result.assignmentId() + " created (PENDING).");
            mainFrame.setStatusMessage("Created assignment #" + result.assignmentId() + ".");
        }, () -> assignButton.setEnabled(true));
    }

    @Override
    public void refreshData() {
        runAsync("Loading assignments...", this::loadSnapshot, snapshot -> {
            applySnapshot(snapshot);
            mainFrame.setStatusMessage("Loaded " + snapshot.assignments().size() + " assignment(s).");
        }, null);
    }

    private Snapshot loadSnapshot() {
        List<Poster> posters = posterService.getAllPosters().stream()
                .sorted(Comparator.comparing(Poster::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
        List<Evaluator> evaluators = evaluatorService.getAllEvaluators().stream()
                .sorted(Comparator.comparing(Evaluator::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
        List<Assignment> assignments = evaluationService.getAllAssignments();
        return new Snapshot(posters, evaluators, assignments);
    }

    private void applySnapshot(Snapshot snapshot) {
        posterMap = new HashMap<>();
        DefaultComboBoxModel<Poster> posterModel = new DefaultComboBoxModel<>();
        for (Poster p : snapshot.posters()) {
            posterMap.put(p.getSubmissionId(), p);
            posterModel.addElement(p);
        }
        posterCombo.setModel(posterModel);

        evaluatorMap = new HashMap<>();
        DefaultComboBoxModel<Evaluator> evaluatorModel = new DefaultComboBoxModel<>();
        for (Evaluator ev : snapshot.evaluators()) {
            evaluatorMap.put(ev.getEvaluatorId(), ev);
            evaluatorModel.addElement(ev);
        }
        evaluatorCombo.setModel(evaluatorModel);

        cachedAssignments = snapshot.assignments();
        applyStatusFilter();
    }

    private void applyStatusFilter() {
        String filter = (String) filterCombo.getSelectedItem();
        List<Assignment> filtered = cachedAssignments.stream()
                .filter(a -> {
                    if ("Pending".equals(filter)) {
                        return a.getStatus() == Status.PENDING;
                    }
                    if ("Done".equals(filter)) {
                        return a.getStatus() == Status.DONE;
                    }
                    return true;
                })
                .toList();

        tableModel.setRowCount(0);
        for (Assignment a : filtered) {
            Poster poster = posterMap.get(a.getSubmissionId());
            Evaluator evaluator = evaluatorMap.get(a.getEvaluatorId());
            String posterDisplay = poster != null ? poster.toString() : a.getSubmissionId();
            String evaluatorDisplay = evaluator != null
                    ? evaluator.getEvaluatorId() + " - " + evaluator.getName()
                    : a.getEvaluatorId();
            tableModel.addRow(new Object[]{
                    a.getAssignmentId(),
                    posterDisplay,
                    evaluatorDisplay,
                    a.getStatus().name()
            });
        }
        UiUtil.autoSizeTable(assignmentTable);
    }

    private static class StatusRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                int modelRow = table.convertRowIndexToModel(row);
                String status = String.valueOf(table.getModel().getValueAt(modelRow, 3));
                if (Status.PENDING.name().equals(status)) {
                    comp.setBackground(UiUtil.PENDING_BG);
                    comp.setForeground(UiUtil.PENDING_FG);
                } else {
                    comp.setBackground(UiUtil.DONE_BG);
                    comp.setForeground(UiUtil.DONE_FG);
                }
            }
            return comp;
        }
    }

    private record Snapshot(List<Poster> posters, List<Evaluator> evaluators, List<Assignment> assignments) {
    }

    private record AssignResult(int assignmentId, Snapshot snapshot) {
    }
}
