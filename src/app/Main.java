package app;

import ui.MainFrame;
import util.DBConnection;
import util.UiUtil;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Entry point that installs Nimbus styling, checks database connectivity, and launches the GUI.
 */
public class Main {

    public static void main(String[] args) {
        UiUtil.installNimbusLookAndFeel();
        SwingUtilities.invokeLater(Main::startApplication);
    }

    private static void startApplication() {
        SwingWorker<Void, Void> startupCheck = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                DBConnection.testConnection();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    MainFrame frame = new MainFrame();
                    frame.setDbConnectionStatus(true, "DB: Connected (poster_eval)");
                    frame.setVisible(true);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    String message = "Unable to connect to the MySQL database.\n\n"
                            + "Details: " + cause.getMessage() + "\n\n"
                            + "How to fix:\n"
                            + "1. Ensure the MySQL service (e.g., MySQL80) is running.\n"
                            + "2. Run sql/setup.sql in MySQL to create the 'poster_eval' database.\n"
                            + "3. Verify url, user, and password in db.properties (next to the program)\n"
                            + "   or set DB_URL, DB_USER, and DB_PASSWORD environment variables.\n"
                            + "4. Ensure mysql-connector-j-*.jar is inside the lib/ folder.";
                    JOptionPane.showMessageDialog(
                            null,
                            message,
                            "Database Connection Error - JAVA-P065",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
            }
        };
        startupCheck.execute();
    }
}
