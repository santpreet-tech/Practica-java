package ui;

import model.Criterion;
import model.Evaluator;
import service.EvaluatorService;
import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Manages evaluator registration and displays the predefined weighted evaluation criteria.
 */
public class EvaluatorPanel extends BasePanel {
    private final EvaluatorService evaluatorService = new EvaluatorService();

    private final JTextField idField = new JTextField(14);
    private final JTextField nameField = new JTextField(18);
    private final JTextField departmentField = new JTextField(18);
    private final JButton addButton = new JButton("Add");
    private final JButton clearButton = new JButton("Clear");

    private final DefaultTableModel evaluatorTableModel;
    private final JTable evaluatorTable;
    private final DefaultTableModel criteriaTableModel;
    private final JTable criteriaTable;
    private final JLabel totalWeightLabel = new JLabel("Total Weight: 0.0%");

    public EvaluatorPanel(MainFrame mainFrame) {
        super(mainFrame);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        evaluatorTableModel = UiUtil.createReadOnlyModel("Evaluator ID", "Name", "Department");
        evaluatorTable = new JTable(evaluatorTableModel);
        UiUtil.styleTable(evaluatorTable);

        criteriaTableModel = UiUtil.createReadOnlyModel("ID", "Criterion Name", "Max Marks", "Weight (%)");
        criteriaTable = new JTable(criteriaTableModel);
        UiUtil.styleTable(criteriaTable);

        JPanel topLeftForm = buildEvaluatorForm();
        topLeftForm.setPreferredSize(new Dimension(380, 0));

        JPanel evaluatorListPanel = new JPanel(new BorderLayout(6, 6));
        evaluatorListPanel.setBackground(UiUtil.CARD_BG);
        evaluatorListPanel.setBorder(UiUtil.createTitledBorder("Registered Evaluators"));
        evaluatorListPanel.add(new JScrollPane(evaluatorTable), BorderLayout.CENTER);

        JPanel upperSection = new JPanel(new BorderLayout(12, 12));
        upperSection.setOpaque(false);
        upperSection.add(topLeftForm, BorderLayout.WEST);
        upperSection.add(evaluatorListPanel, BorderLayout.CENTER);

        JPanel criteriaSection = buildCriteriaPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, upperSection, criteriaSection);
        splitPane.setResizeWeight(0.55);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buildEvaluatorForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(UiUtil.createTitledBorder("Add Evaluator"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        addRow(panel, gbc, 0, "Evaluator ID:", idField);
        addRow(panel, gbc, 1, "Full Name:", nameField);
        addRow(panel, gbc, 2, "Department:", departmentField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttons.setOpaque(false);
        addButton.setBackground(UiUtil.ACCENT_BLUE);
        addButton.setForeground(Color.WHITE);
        buttons.add(clearButton);
        buttons.add(addButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        gbc.gridy = 4;
        gbc.weighty = 1.0;
        panel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        addButton.addActionListener(e -> handleAddEvaluator());
        clearButton.addActionListener(e -> clearForm());
        return panel;
    }

    private JPanel buildCriteriaPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(UiUtil.createTitledBorder("Predefined Scoring Criteria (Read-Only)"));

        totalWeightLabel.setFont(UiUtil.BOLD_FONT);
        totalWeightLabel.setForeground(UiUtil.HEADER_DARK_BLUE);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        footer.setOpaque(false);
        footer.add(totalWeightLabel);

        panel.add(new JScrollPane(criteriaTable), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void handleAddEvaluator() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String dept = departmentField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || dept.isEmpty()) {
            UiUtil.showWarning(this, "Evaluator ID, Name, and Department are required.");
            return;
        }

        Evaluator evaluator = new Evaluator(id, name, dept);
        addButton.setEnabled(false);

        runAsync("Saving evaluator " + id + "...", () -> {
            evaluatorService.registerEvaluator(evaluator);
            return evaluatorService.getAllEvaluators();
        }, evaluators -> {
            populateEvaluators(evaluators);
            clearForm();
            UiUtil.showInfo(this, "Evaluator " + id + " added successfully.");
            mainFrame.setStatusMessage("Added evaluator " + id + ".");
        }, () -> addButton.setEnabled(true));
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        departmentField.setText("");
    }

    @Override
    public void refreshData() {
        runAsync("Loading evaluators and criteria...", () -> new Snapshot(
                evaluatorService.getAllEvaluators(),
                evaluatorService.getAllCriteria()),
                snapshot -> {
                    populateEvaluators(snapshot.evaluators());
                    populateCriteria(snapshot.criteria());
                    mainFrame.setStatusMessage("Loaded " + snapshot.evaluators().size()
                            + " evaluator(s) and " + snapshot.criteria().size() + " criteria.");
                }, null);
    }

    private void populateEvaluators(List<Evaluator> evaluators) {
        evaluatorTableModel.setRowCount(0);
        for (Evaluator e : evaluators) {
            evaluatorTableModel.addRow(new Object[]{e.getEvaluatorId(), e.getName(), e.getDepartment()});
        }
        UiUtil.autoSizeTable(evaluatorTable);
    }

    private void populateCriteria(List<Criterion> criteria) {
        criteriaTableModel.setRowCount(0);
        double totalWeight = 0.0;
        for (Criterion c : criteria) {
            criteriaTableModel.addRow(new Object[]{
                    c.getCriterionId(),
                    c.getName(),
                    c.getMaxMarks(),
                    String.format("%.1f%%", c.getWeight())
            });
            totalWeight += c.getWeight();
        }
        totalWeightLabel.setText(String.format("Total Weight: %.1f%%", totalWeight));
        UiUtil.autoSizeTable(criteriaTable);
    }

    private record Snapshot(List<Evaluator> evaluators, List<Criterion> criteria) {
    }
}
