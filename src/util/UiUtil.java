package util;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Centralizes Nimbus styling, fonts, read-only table helpers, and user dialogs.
 */
public final class UiUtil {
    public static final Color HEADER_DARK_BLUE = new Color(24, 54, 94);
    public static final Color ACCENT_BLUE = new Color(37, 99, 173);
    public static final Color LIGHT_BG = new Color(245, 247, 251);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_GRAY = new Color(210, 218, 228);
    public static final Color PENDING_BG = new Color(255, 243, 224);
    public static final Color PENDING_FG = new Color(180, 90, 0);
    public static final Color DONE_BG = new Color(232, 245, 233);
    public static final Color DONE_FG = new Color(27, 94, 32);

    public static final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font STAT_FONT = new Font("Segoe UI", Font.BOLD, 26);

    private UiUtil() {
    }

    /**
     * Installs the Nimbus look and feel and sets readable 14pt UI defaults.
     */
    public static void installNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Keep default look and feel if Nimbus is unavailable.
        }
        UIManager.put("defaultFont", BASE_FONT);
        UIManager.put("Label.font", BASE_FONT);
        UIManager.put("Button.font", BOLD_FONT);
        UIManager.put("TextField.font", BASE_FONT);
        UIManager.put("ComboBox.font", BASE_FONT);
        UIManager.put("Spinner.font", BASE_FONT);
        UIManager.put("Table.font", BASE_FONT);
        UIManager.put("TableHeader.font", BOLD_FONT);
        UIManager.put("TabbedPane.font", BOLD_FONT);
        UIManager.put("TitledBorder.font", BOLD_FONT);
    }

    /**
     * Creates a standard titled panel border used across forms and tables.
     */
    public static Border createTitledBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_GRAY), title),
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    /**
     * Builds a non-editable DefaultTableModel so cells cannot be modified directly.
     */
    public static DefaultTableModel createReadOnlyModel(String... columnNames) {
        return new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * Applies consistent row height, fonts, and selection styling to a JTable.
     */
    public static void styleTable(JTable table) {
        table.setFont(BASE_FONT);
        table.setRowHeight(28);
        table.getTableHeader().setFont(BOLD_FONT);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 234, 240));
    }

    /**
     * Adjusts table row heights and column widths to fit current content cleanly.
     */
    public static void autoSizeTable(JTable table) {
        int colCount = table.getColumnCount();
        for (int col = 0; col < colCount; col++) {
            TableColumn column = table.getColumnModel().getColumn(col);
            TableCellRenderer headerRenderer = table.getTableHeader().getDefaultRenderer();
            Component headerComp = headerRenderer.getTableCellRendererComponent(
                    table, column.getHeaderValue(), false, false, 0, col);
            int maxWidth = headerComp.getPreferredSize().width + 20;

            for (int row = 0; row < table.getRowCount(); row++) {
                TableCellRenderer renderer = table.getCellRenderer(row, col);
                Component comp = table.prepareRenderer(renderer, row, col);
                maxWidth = Math.max(maxWidth, comp.getPreferredSize().width + 20);
                int rowHeight = Math.max(28, comp.getPreferredSize().height + 8);
                if (table.getRowHeight(row) < rowHeight) {
                    table.setRowHeight(row, rowHeight);
                }
            }
            column.setPreferredWidth(Math.min(maxWidth, 380));
        }
    }

    public static JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(HEADER_DARK_BLUE);
        return label;
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }
}
