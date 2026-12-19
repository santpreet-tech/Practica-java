package ui;

import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Main application window hosting the tabbed workspace and bottom status bar.
 */
public class MainFrame extends JFrame {
    private final JTabbedPane tabbedPane;
    private final DashboardPanel dashboardPanel;
    private final PosterPanel posterPanel;
    private final EvaluatorPanel evaluatorPanel;
    private final AssignmentPanel assignmentPanel;
    private final ScorePanel scorePanel;
    private final ReportPanel reportPanel;
    private final JLabel dbStatusLabel;
    private final JLabel actionStatusLabel;

    public MainFrame() {
        super("Research Poster Evaluation Portal - JAVA-P065");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1120, 720));
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiUtil.LIGHT_BG);

        add(buildHeaderBanner(), BorderLayout.NORTH);

        dashboardPanel = new DashboardPanel(this);
        posterPanel = new PosterPanel(this);
        evaluatorPanel = new EvaluatorPanel(this);
        assignmentPanel = new AssignmentPanel(this);
        scorePanel = new ScorePanel(this);
        reportPanel = new ReportPanel(this);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Posters", posterPanel);
        tabbedPane.addTab("Evaluators & Criteria", evaluatorPanel);
        tabbedPane.addTab("Assignments", assignmentPanel);
        tabbedPane.addTab("Score Entry", scorePanel);
        tabbedPane.addTab("Reports", reportPanel);

        tabbedPane.addChangeListener(e -> refreshSelectedTab());
        add(tabbedPane, BorderLayout.CENTER);

        dbStatusLabel = new JLabel("DB: Connected (poster_eval)");
        dbStatusLabel.setForeground(UiUtil.DONE_FG);
        dbStatusLabel.setFont(UiUtil.BOLD_FONT);

        actionStatusLabel = new JLabel("Ready.");
        actionStatusLabel.setFont(UiUtil.BASE_FONT);

        add(buildStatusBar(), BorderLayout.SOUTH);

        dashboardPanel.refreshData();
    }

    private JPanel buildHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiUtil.HEADER_DARK_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Research Poster Evaluation Portal");
        title.setFont(UiUtil.TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("JAVA-P065  |  CA-4 Final Project Evaluation  |  Santpreet Singh");
        subtitle.setFont(UiUtil.BASE_FONT);
        subtitle.setForeground(new Color(205, 220, 240));

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(actionStatusLabel);

        bar.add(left, BorderLayout.WEST);
        bar.add(dbStatusLabel, BorderLayout.EAST);
        return bar;
    }

    /**
     * Refreshes whichever tab is currently visible.
     */
    public void refreshSelectedTab() {
        if (tabbedPane.getSelectedComponent() instanceof BasePanel panel) {
            panel.refreshData();
        }
    }

    /**
     * Switches to the Score Entry tab and preselects the chosen pending assignment.
     */
    public void openScoreEntryForAssignment(int assignmentId) {
        scorePanel.selectAssignmentOnRefresh(assignmentId);
        tabbedPane.setSelectedComponent(scorePanel);
    }

    public void setStatusMessage(String message) {
        actionStatusLabel.setText(message == null ? "" : message);
    }

    public void setDbConnectionStatus(boolean connected, String text) {
        dbStatusLabel.setText(text);
        dbStatusLabel.setForeground(connected ? UiUtil.DONE_FG : Color.RED);
    }
}
