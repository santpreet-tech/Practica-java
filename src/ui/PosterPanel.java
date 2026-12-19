package ui;

import model.Author;
import model.Poster;
import service.PosterService;
import util.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Provides poster registration with up to 3 authors and live searchable poster listing.
 */
public class PosterPanel extends BasePanel {
    private static final String[] COMMON_CATEGORIES = {
            "Artificial Intelligence",
            "Machine Learning",
            "Cybersecurity",
            "IoT & Embedded Systems",
            "Data Science",
            "Robotics",
            "Web & Cloud Computing"
    };

    private final PosterService posterService = new PosterService();

    private final JTextField idField = new JTextField(16);
    private final JTextField titleField = new JTextField(16);
    private final JComboBox<String> categoryCombo = new JComboBox<>(COMMON_CATEGORIES);
    private final JTextField[] authorNameFields = {new JTextField(12), new JTextField(12), new JTextField(12)};
    private final JTextField[] authorRollFields = {new JTextField(10), new JTextField(10), new JTextField(10)};

    private final JButton registerButton = new JButton("Register");
    private final JButton clearButton = new JButton("Clear");

    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable posterTable;
    private final TableRowSorter<DefaultTableModel> sorter;

    public PosterPanel(MainFrame mainFrame) {
        super(mainFrame);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        categoryCombo.setEditable(true);

        JPanel formPanel = buildFormPanel();
        formPanel.setPreferredSize(new Dimension(410, 0));

        tableModel = UiUtil.createReadOnlyModel("Submission ID", "Title", "Category", "Authors");
        posterTable = new JTable(tableModel);
        UiUtil.styleTable(posterTable);
        sorter = new TableRowSorter<>(tableModel);
        posterTable.setRowSorter(sorter);

        JPanel tableContainer = buildTablePanel();

        add(formPanel, BorderLayout.WEST);
        add(tableContainer, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(UiUtil.createTitledBorder("Register Research Poster"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int row = 0;
        addFieldRow(panel, gbc, row++, "Submission ID:", idField);
        addFieldRow(panel, gbc, row++, "Project Title:", titleField);
        addFieldRow(panel, gbc, row++, "Category:", categoryCombo);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        JLabel authorsHeader = new JLabel("Authors (1 required, up to 3):");
        authorsHeader.setFont(UiUtil.BOLD_FONT);
        authorsHeader.setForeground(UiUtil.HEADER_DARK_BLUE);
        panel.add(authorsHeader, gbc);
        gbc.gridwidth = 1;

        for (int i = 0; i < 3; i++) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            panel.add(new JLabel("Author " + (i + 1) + ":"), gbc);

            JPanel authorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            authorRow.setOpaque(false);
            authorNameFields[i].setToolTipText("Author " + (i + 1) + " Name");
            authorRollFields[i].setToolTipText("Roll Number");
            authorRow.add(authorNameFields[i]);
            authorRow.add(new JLabel("Roll:"));
            authorRow.add(authorRollFields[i]);

            gbc.gridx = 1;
            gbc.weightx = 1;
            panel.add(authorRow, gbc);
            row++;
        }

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttonRow.setOpaque(false);
        registerButton.setBackground(UiUtil.ACCENT_BLUE);
        registerButton.setForeground(java.awt.Color.WHITE);
        buttonRow.add(clearButton);
        buttonRow.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        panel.add(buttonRow, gbc);

        gbc.gridy = row;
        gbc.weighty = 1.0;
        panel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        registerButton.addActionListener(e -> handleRegister());
        clearButton.addActionListener(e -> clearForm());

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UiUtil.CARD_BG);
        panel.setBorder(UiUtil.createTitledBorder("Registered Posters"));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(posterTable), BorderLayout.CENTER);
        return panel;
    }

    private void addFieldRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void applyFilter() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        }
    }

    private void handleRegister() {
        String id = idField.getText().trim();
        String title = titleField.getText().trim();
        Object categoryObj = categoryCombo.getEditor().getItem();
        String category = categoryObj == null ? "" : categoryObj.toString().trim();

        if (id.isEmpty() || title.isEmpty() || category.isEmpty()) {
            UiUtil.showWarning(this, "Submission ID, Project Title, and Category cannot be blank.");
            return;
        }

        List<Author> authors = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            String name = authorNameFields[i].getText().trim();
            String roll = authorRollFields[i].getText().trim();
            if (!name.isEmpty() || !roll.isEmpty()) {
                if (name.isEmpty() || roll.isEmpty()) {
                    UiUtil.showWarning(this, "Author " + (i + 1) + " must have both Name and Roll No.");
                    return;
                }
                authors.add(new Author(name, roll));
            }
        }
        if (authors.isEmpty()) {
            UiUtil.showWarning(this, "Please enter at least one author (name and roll number).");
            return;
        }

        Poster poster = new Poster(id, title, category, authors);
        registerButton.setEnabled(false);

        runAsync("Registering poster " + id + "...", () -> {
            posterService.registerPoster(poster);
            return posterService.getAllPosters();
        }, posters -> {
            populateTable(posters);
            clearForm();
            UiUtil.showInfo(this, "Poster " + id + " registered successfully.");
            mainFrame.setStatusMessage("Registered poster " + id + ".");
        }, () -> registerButton.setEnabled(true));
    }

    private void clearForm() {
        idField.setText("");
        titleField.setText("");
        categoryCombo.setSelectedIndex(0);
        for (int i = 0; i < 3; i++) {
            authorNameFields[i].setText("");
            authorRollFields[i].setText("");
        }
    }

    @Override
    public void refreshData() {
        runAsync("Loading posters...", posterService::getAllPosters, posters -> {
            populateTable(posters);
            mainFrame.setStatusMessage("Loaded " + posters.size() + " poster(s).");
        }, null);
    }

    private void populateTable(List<Poster> posters) {
        tableModel.setRowCount(0);
        for (Poster p : posters) {
            tableModel.addRow(new Object[]{
                    p.getSubmissionId(),
                    p.getTitle(),
                    p.getCategory(),
                    p.getAuthorsDisplay()
            });
        }
        UiUtil.autoSizeTable(posterTable);
    }
}
