package ui;

import util.UiUtil;

import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Shared base panel providing asynchronous SwingWorker execution and status updates.
 */
public abstract class BasePanel extends JPanel {
    protected final MainFrame mainFrame;

    protected BasePanel(MainFrame mainFrame) {
        super(new BorderLayout(10, 10));
        this.mainFrame = mainFrame;
        setBackground(UiUtil.LIGHT_BG);
    }

    /**
     * Reloads panel data from the service layer whenever the tab is shown or updated.
     */
    public abstract void refreshData();

    /**
     * Runs a database/service call off the Event Dispatch Thread using SwingWorker.
     */
    protected <T> void runAsync(
            String busyMessage,
            Callable<T> task,
            Consumer<T> onSuccess,
            Runnable onFinally) {
        mainFrame.setStatusMessage(busyMessage);
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    T result = get();
                    mainFrame.setDbConnectionStatus(true, "DB: Connected (poster_eval)");
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    UiUtil.showError(BasePanel.this, "Operation interrupted.");
                    mainFrame.setStatusMessage("Operation interrupted.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    if (cause instanceof exception.DataAccessException) {
                        mainFrame.setDbConnectionStatus(false, "DB: Connection error");
                    }
                    UiUtil.showError(BasePanel.this, cause.getMessage());
                    mainFrame.setStatusMessage("Error: " + cause.getMessage());
                } finally {
                    if (onFinally != null) {
                        onFinally.run();
                    }
                }
            }
        };
        worker.execute();
    }
}
