package ui;

import model.EvaluatorSummaryRow;
import model.PendingReviewRow;
import model.RankedPosterRow;
import service.ReportService;
import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Generates ranked poster results, evaluator summaries, and pending reports with CSV export.
 */
public class ReportPanel extends BasePanel {
    private static final String REPORT_RANKED = "Ranked Results";
    private static final String REPORT_EVALUATOR = "Evaluator Summary";
    private static final String REPORT_PENDING = "Pending Reviews";

    private final ReportService reportService = new ReportService();

    private final JComboBox<String> reportTypeCombo = new JComboBox<>(
            new String[]{REPORT_RANKED, REPORT_EVALUATOR, REPORT_PENDING});
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton exportButton = new JButton("Export CSV");

    private DefaultTableModel tableModel;
    private final JTable reportTable;

    public ReportPanel(MainFrame mainFrame) {
        super(mainFrame);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        tableModel = UiUtil.createReadOnlyModel();
        reportTable = new JTable(tableModel);
        UiUtil.styleTable(reportTable);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.setBackground(UiUtil.CARD_BG);
        controls.setBorder(UiUtil.createTitledBorder("Report Controls"));

        exportButton.setBackground(UiUtil.ACCENT_BLUE);
        exportButton.setForeground(Color.WHITE);

        controls.add(new JLabel("Report Type:"));
        controls.add(reportTypeCombo);
        controls.add(refreshButton);
        controls.add(exportButton);

        reportTypeCombo.addActionListener(e -> refreshData());
        refreshButton.addActionListener(e -> refreshData());
        exportButton.addActionListener(e -> exportCsv());

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(UiUtil.CARD_BG);
        tableContainer.setBorder(UiUtil.createTitledBorder("Report Output"));
        tableContainer.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        add(controls, BorderLayout.NORTH);
        add(tableContainer, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        String selected = (String) reportTypeCombo.getSelectedItem();
        refreshButton.setEnabled(false);

        runAsync("Generating " + selected + "...", () -> switch (selected) {
            case REPORT_EVALUATOR -> buildEvaluatorModel(reportService.getEvaluatorSummary());
            case REPORT_PENDING -> buildPendingModel(reportService.getPendingReviews());
            default -> buildRankedModel(reportService.getRankedPosters());
        }, model -> {
            tableModel = model;
            reportTable.setModel(tableModel);
            UiUtil.autoSizeTable(reportTable);
            mainFrame.setStatusMessage(selected + " generated (" + tableModel.getRowCount() + " row(s)).");
        }, () -> refreshButton.setEnabled(true));
    }

    private DefaultTableModel buildRankedModel(List<RankedPosterRow> rows) {
        DefaultTableModel model = UiUtil.createReadOnlyModel(
                "Rank", "Submission ID", "Title", "Category", "Final Score (/100)", "Reviews");
        for (RankedPosterRow r : rows) {
            model.addRow(new Object[]{
                    r.rank(),
                    r.submissionId(),
                    r.title(),
                    r.category(),
                    String.format("%.2f", r.finalScore()),
                    r.reviewCount()
            });
        }
        return model;
    }

    private DefaultTableModel buildEvaluatorModel(List<EvaluatorSummaryRow> rows) {
        DefaultTableModel model = UiUtil.createReadOnlyModel(
                "Evaluator ID", "Evaluator Name", "Department", "Assigned", "Completed", "Pending", "Avg Score (/100)");
        for (EvaluatorSummaryRow r : rows) {
            model.addRow(new Object[]{
                    r.evaluatorId(),
                    r.evaluatorName(),
                    r.department(),
                    r.assignedCount(),
                    r.completedCount(),
                    r.pendingCount(),
                    r.completedCount() > 0 ? String.format("%.2f", r.averageScore()) : "-"
            });
        }
        return model;
    }

    private DefaultTableModel buildPendingModel(List<PendingReviewRow> rows) {
        DefaultTableModel model = UiUtil.createReadOnlyModel(
                "Assignment ID", "Submission ID", "Poster Title", "Evaluator ID", "Evaluator Name");
        for (PendingReviewRow r : rows) {
            model.addRow(new Object[]{
                    r.assignmentId(),
                    r.submissionId(),
                    r.posterTitle(),
                    r.evaluatorId(),
                    r.evaluatorName()
            });
        }
        return model;
    }

    private void exportCsv() {
        if (tableModel.getRowCount() == 0) {
            UiUtil.showWarning(this, "There are no rows to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report as CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        String defaultName = String.valueOf(reportTypeCombo.getSelectedItem())
                .toLowerCase().replace(' ', '_') + ".csv";
        chooser.setSelectedFile(new File(defaultName));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getParentFile(), target.getName() + ".csv");
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(target, StandardCharsets.UTF_8))) {
            int cols = tableModel.getColumnCount();
            for (int c = 0; c < cols; c++) {
                if (c > 0) {
                    writer.print(',');
                }
                writer.print(escapeCsv(tableModel.getColumnName(c)));
            }
            writer.println();

            for (int r = 0; r < tableModel.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    if (c > 0) {
                        writer.print(',');
                    }
                    Object val = tableModel.getValueAt(r, c);
                    writer.print(escapeCsv(val == null ? "" : val.toString()));
                }
                writer.println();
            }
            UiUtil.showInfo(this, "Exported report to:\n" + target.getAbsolutePath());
            mainFrame.setStatusMessage("Exported CSV to " + target.getName());
        } catch (IOException ex) {
            UiUtil.showError(this, "Failed to write CSV file: " + ex.getMessage());
        }
    }

    private String escapeCsv(String value) {
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
