package ui;

import model.Assignment;
import model.Criterion;
import model.Evaluator;
import model.Poster;
import service.EvaluationService;
import service.EvaluatorService;
import service.PosterService;
import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Captures criterion-wise scores for pending assignments with live weighted total calculation.
 */
public class ScorePanel extends BasePanel {
    private final PosterService posterService = new PosterService();
    private final EvaluatorService evaluatorService = new EvaluatorService();
    private final EvaluationService evaluationService = new EvaluationService();

    private final JComboBox<AssignmentItem> pendingCombo = new JComboBox<>();
    private final JLabel posterTitleLabel = new JLabel("-");
    private final JLabel authorsLabel = new JLabel("-");
    private final JLabel evaluatorLabel = new JLabel("-");

    private final JPanel criteriaContainer = new JPanel(new GridBagLayout());
    private final JLabel liveTotalLabel = new JLabel("Live Weighted Total: 0.00 / 100.00");
    private final JButton submitButton = new JButton("Submit Scores");
    private final JButton resetButton = new JButton("Reset");

    private final List<CriterionSpinnerRow> spinnerRows = new ArrayList<>();
    private Map<String, Poster> posterMap = new HashMap<>();
    private Map<String, Evaluator> evaluatorMap = new HashMap<>();
    private Integer pendingPreselectId = null;

    public ScorePanel(MainFrame mainFrame) {
        super(mainFrame);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel topPanel = buildSelectionPanel();
        JPanel centerPanel = buildCriteriaPanel();
        JPanel bottomPanel = buildActionPanel();

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        pendingCombo.addActionListener(e -> updateSelectedAssignmentDetails());
    }

    /**
     * Remembers an assignment ID to preselect after the tab refreshes.
     */
    public void selectAssignmentOnRefresh(int assignmentId) {
        this.pendingPreselectId = assignmentId;
    }

    private JPanel buildSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(UiUtil.createTitledBorder("Pending Evaluation Assignment"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addInfoRow(panel, gbc, 0, "Pending Assignment:", pendingCombo);
        addInfoRow(panel, gbc, 1, "Poster Title:", posterTitleLabel);
        addInfoRow(panel, gbc, 2, "Authors:", authorsLabel);
        addInfoRow(panel, gbc, 3, "Evaluator:", evaluatorLabel);
        return panel;
    }

    private JPanel buildCriteriaPanel() {
        criteriaContainer.setBackground(UiUtil.CARD_BG);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiUtil.CARD_BG);
        wrapper.setBorder(UiUtil.createTitledBorder("Criterion-Wise Score Entry"));
        wrapper.add(new JScrollPane(criteriaContainer), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        liveTotalLabel.setFont(UiUtil.TITLE_FONT);
        liveTotalLabel.setForeground(UiUtil.HEADER_DARK_BLUE);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        submitButton.setBackground(UiUtil.ACCENT_BLUE);
        submitButton.setForeground(Color.WHITE);
        buttons.add(resetButton);
        buttons.add(submitButton);

        resetButton.addActionListener(e -> resetSpinners());
        submitButton.addActionListener(e -> handleSubmitScores());

        panel.add(liveTotalLabel, BorderLayout.WEST);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UiUtil.BOLD_FONT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(value, gbc);
    }

    @Override
    public void refreshData() {
        runAsync("Loading pending assignments and criteria...", () -> new Snapshot(
                evaluationService.getPendingAssignments(),
                evaluationService.getAllCriteria(),
                posterService.getPosterMap(),
                evaluatorService.getEvaluatorMap()),
                snapshot -> {
                    posterMap = snapshot.posterMap();
                    evaluatorMap = snapshot.evaluatorMap();
                    populatePendingCombo(snapshot.pendingAssignments());
                    rebuildCriteriaInputs(snapshot.criteria());
                    updateSelectedAssignmentDetails();
                    updateLiveTotal();
                    mainFrame.setStatusMessage(snapshot.pendingAssignments().size() + " pending assignment(s) ready.");
                }, null);
    }

    private void populatePendingCombo(List<Assignment> pending) {
        DefaultComboBoxModel<AssignmentItem> model = new DefaultComboBoxModel<>();
        AssignmentItem toSelect = null;
        for (Assignment a : pending) {
            Poster poster = posterMap.get(a.getSubmissionId());
            Evaluator evaluator = evaluatorMap.get(a.getEvaluatorId());
            String label = "#" + a.getAssignmentId() + " | "
                    + a.getSubmissionId() + (poster != null ? " (" + poster.getTitle() + ")" : "")
                    + " -> " + (evaluator != null ? evaluator.getName() : a.getEvaluatorId());
            AssignmentItem item = new AssignmentItem(a, label);
            model.addElement(item);
            if (pendingPreselectId != null && a.getAssignmentId() == pendingPreselectId) {
                toSelect = item;
            }
        }
        pendingCombo.setModel(model);
        if (toSelect != null) {
            pendingCombo.setSelectedItem(toSelect);
        }
        pendingPreselectId = null;
    }

    private void rebuildCriteriaInputs(List<Criterion> criteria) {
        criteriaContainer.removeAll();
        spinnerRows.clear();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        for (Criterion criterion : criteria) {
            JLabel nameLabel = new JLabel(criterion.getName());
            nameLabel.setFont(UiUtil.BOLD_FONT);

            SpinnerNumberModel model = new SpinnerNumberModel(0.0, 0.0, (double) criterion.getMaxMarks(), 0.5);
            JSpinner spinner = new JSpinner(model);
            spinner.setPreferredSize(new java.awt.Dimension(110, 30));

            JLabel infoLabel = new JLabel(
                    String.format("max %d, weight %.0f%%", criterion.getMaxMarks(), criterion.getWeight()));

            spinner.addChangeListener(e -> updateLiveTotal());
            JFormattedTextField editorField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
            editorField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    updateLiveTotal();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    updateLiveTotal();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    updateLiveTotal();
                }
            });

            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0.4;
            criteriaContainer.add(nameLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.2;
            criteriaContainer.add(spinner, gbc);

            gbc.gridx = 2;
            gbc.weightx = 0.4;
            criteriaContainer.add(infoLabel, gbc);

            spinnerRows.add(new CriterionSpinnerRow(criterion, spinner));
            row++;
        }

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weighty = 1.0;
        criteriaContainer.add(new JPanel() {{ setOpaque(false); }}, gbc);

        criteriaContainer.revalidate();
        criteriaContainer.repaint();
    }

    private void updateSelectedAssignmentDetails() {
        AssignmentItem selected = (AssignmentItem) pendingCombo.getSelectedItem();
        if (selected == null) {
            posterTitleLabel.setText("No pending assignments available.");
            authorsLabel.setText("-");
            evaluatorLabel.setText("-");
            submitButton.setEnabled(false);
            return;
        }
        submitButton.setEnabled(true);
        Assignment a = selected.assignment();
        Poster poster = posterMap.get(a.getSubmissionId());
        Evaluator evaluator = evaluatorMap.get(a.getEvaluatorId());

        posterTitleLabel.setText(poster != null ? poster.getSubmissionId() + " - " + poster.getTitle() : a.getSubmissionId());
        authorsLabel.setText(poster != null ? poster.getAuthorsDisplay() : "-");
        evaluatorLabel.setText(evaluator != null ? evaluator.toString() : a.getEvaluatorId());
    }

    private void updateLiveTotal() {
        double total = 0.0;
        for (CriterionSpinnerRow row : spinnerRows) {
            Double parsed = readSpinnerTextOrValue(row.spinner(), false);
            if (parsed != null && row.criterion().getMaxMarks() > 0) {
                total += (parsed / row.criterion().getMaxMarks()) * row.criterion().getWeight();
            }
        }
        liveTotalLabel.setText(String.format("Live Weighted Total: %.2f / 100.00", total));
    }

    private void resetSpinners() {
        for (CriterionSpinnerRow row : spinnerRows) {
            row.spinner().setValue(0.0);
        }
        updateLiveTotal();
    }

    private void handleSubmitScores() {
        AssignmentItem selected = (AssignmentItem) pendingCombo.getSelectedItem();
        if (selected == null) {
            UiUtil.showWarning(this, "No pending assignment is selected.");
            return;
        }

        Map<Integer, Double> marksMap = new LinkedHashMap<>();
        for (CriterionSpinnerRow row : spinnerRows) {
            Double value = readSpinnerTextOrValue(row.spinner(), true);
            if (value == null) {
                UiUtil.showWarning(this,
                        "Enter a valid numeric mark for '" + row.criterion().getName() + "'.");
                return;
            }
            marksMap.put(row.criterion().getCriterionId(), value);
        }

        int assignmentId = selected.assignment().getAssignmentId();
        submitButton.setEnabled(false);

        runAsync("Submitting scores for assignment #" + assignmentId + "...", () -> {
            evaluationService.recordScores(assignmentId, marksMap);
            return null;
        }, unused -> {
            UiUtil.showInfo(this, "Scores saved and assignment #" + assignmentId + " marked DONE.");
            mainFrame.setStatusMessage("Completed evaluation for assignment #" + assignmentId + ".");
            resetSpinners();
            refreshData();
        }, () -> submitButton.setEnabled(pendingCombo.getItemCount() > 0));
    }

    private Double readSpinnerTextOrValue(JSpinner spinner, boolean strictParse) {
        String text = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().getText().trim();
        if (!text.isEmpty()) {
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException ex) {
                return strictParse ? null : ((Number) spinner.getValue()).doubleValue();
            }
        }
        return strictParse ? null : ((Number) spinner.getValue()).doubleValue();
    }

    private record CriterionSpinnerRow(Criterion criterion, JSpinner spinner) {
    }

    private record AssignmentItem(Assignment assignment, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private record Snapshot(
            List<Assignment> pendingAssignments,
            List<Criterion> criteria,
            Map<String, Poster> posterMap,
            Map<String, Evaluator> evaluatorMap) {
    }
}
