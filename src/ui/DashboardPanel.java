package ui;

import model.Assignment;
import model.RankedPosterRow;
import model.Status;
import service.EvaluationService;
import service.EvaluatorService;
import service.PosterService;
import service.ReportService;
import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;

/**
 * Displays live summary metrics and the current top 3 ranked research posters.
 */
public class DashboardPanel extends BasePanel {
    private final PosterService posterService = new PosterService();
    private final EvaluatorService evaluatorService = new EvaluatorService();
    private final EvaluationService evaluationService = new EvaluationService();
    private final ReportService reportService = new ReportService();

    private final JLabel totalPostersValue = createMetricValueLabel();
    private final JLabel totalEvaluatorsValue = createMetricValueLabel();
    private final JLabel totalAssignmentsValue = createMetricValueLabel();
    private final JLabel pendingReviewsValue = createMetricValueLabel();

    private final DefaultTableModel topTableModel;
    private final JTable topTable;

    public DashboardPanel(MainFrame mainFrame) {
        super(mainFrame);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 14, 14));
        cardsRow.setOpaque(false);
        cardsRow.add(createCard("Total Posters", totalPostersValue, UiUtil.HEADER_DARK_BLUE));
        cardsRow.add(createCard("Total Evaluators", totalEvaluatorsValue, UiUtil.ACCENT_BLUE));
        cardsRow.add(createCard("Total Assignments", totalAssignmentsValue, new Color(46, 125, 50)));
        cardsRow.add(createCard("Pending Reviews", pendingReviewsValue, UiUtil.PENDING_FG));

        topTableModel = UiUtil.createReadOnlyModel(
                "Rank", "Submission ID", "Poster Title", "Category", "Final Score (/100)", "Reviews");
        topTable = new JTable(topTableModel);
        UiUtil.styleTable(topTable);

        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        tablePanel.setBackground(UiUtil.CARD_BG);
        tablePanel.setBorder(UiUtil.createTitledBorder("Top 3 Ranked Research Posters"));
        tablePanel.add(new JScrollPane(topTable), BorderLayout.CENTER);

        add(cardsRow, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        runAsync("Refreshing dashboard...", () -> {
            int posters = posterService.getAllPosters().size();
            int evaluators = evaluatorService.getAllEvaluators().size();
            List<Assignment> assignments = evaluationService.getAllAssignments();
            int totalAssignments = assignments.size();
            int pending = (int) assignments.stream()
                    .filter(a -> a.getStatus() == Status.PENDING)
                    .count();
            List<RankedPosterRow> topThree = reportService.getRankedPosters().stream()
                    .limit(3)
                    .toList();
            return new DashboardSnapshot(posters, evaluators, totalAssignments, pending, topThree);
        }, snapshot -> {
            totalPostersValue.setText(String.valueOf(snapshot.totalPosters()));
            totalEvaluatorsValue.setText(String.valueOf(snapshot.totalEvaluators()));
            totalAssignmentsValue.setText(String.valueOf(snapshot.totalAssignments()));
            pendingReviewsValue.setText(String.valueOf(snapshot.pendingReviews()));

            topTableModel.setRowCount(0);
            for (RankedPosterRow row : snapshot.topThree()) {
                topTableModel.addRow(new Object[]{
                        row.rank(),
                        row.submissionId(),
                        row.title(),
                        row.category(),
                        String.format("%.2f", row.finalScore()),
                        row.reviewCount()
                });
            }
            UiUtil.autoSizeTable(topTable);
            mainFrame.setStatusMessage("Dashboard refreshed.");
        }, null);
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 8));
        card.setBackground(UiUtil.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, accent),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(UiUtil.BOLD_FONT);
        titleLabel.setForeground(new Color(80, 92, 110));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel createMetricValueLabel() {
        JLabel label = new JLabel("0", SwingConstants.CENTER);
        label.setFont(UiUtil.STAT_FONT);
        label.setForeground(UiUtil.HEADER_DARK_BLUE);
        return label;
    }

    private record DashboardSnapshot(
            int totalPosters,
            int totalEvaluators,
            int totalAssignments,
            int pendingReviews,
            List<RankedPosterRow> topThree) {
    }
}
