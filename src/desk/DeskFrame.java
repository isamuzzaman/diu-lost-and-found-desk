package desk;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;

@SuppressWarnings("serial")
final class DeskFrame extends JFrame {
    private static final Color INK = new Color(29, 39, 62);
    private static final Color ACCENT = new Color(51, 70, 153);
    private static final String[] CATEGORIES = {"Accessories", "Bags", "Electronics", "Stationery", "Other"};

    private final ItemStore store;
    private final JTextField search = new JTextField(19);
    private final JComboBox<String> filter = new JComboBox<>(new String[] {"All items", "At desk", "Returned"});
    private final InventoryModel inventory = new InventoryModel();
    private final JTable table = new JTable(inventory);
    private final JLabel summary = new JLabel();
    private final JButton returned = new JButton("Mark returned");
    private final JTextField name = new JTextField(20);
    private final JComboBox<String> category = new JComboBox<>(CATEGORIES);
    private final JTextField location = new JTextField(20);
    private final JTextField date = new JTextField(LocalDate.now().toString(), 20);

    DeskFrame(ItemStore store) {
        super("DIU Lost & Found Desk");
        this.store = store;

        var root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(new Color(244, 246, 252));
        root.setBorder(new EmptyBorder(22, 26, 20, 26));
        setContentPane(root);

        var title = new JLabel("DIU Lost & Found Desk");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 29f));
        title.setForeground(INK);
        var heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        heading.add(title, BorderLayout.NORTH);
        heading.add(new JLabel("Found-item inventory and returns"), BorderLayout.SOUTH);
        root.add(heading, BorderLayout.NORTH);

        var body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(inventoryPanel(), BorderLayout.CENTER);
        body.add(entryPanel(), BorderLayout.EAST);
        root.add(body, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { refresh(); }
            public void removeUpdate(DocumentEvent event) { refresh(); }
            public void changedUpdate(DocumentEvent event) { refresh(); }
        });
        filter.addActionListener(event -> refresh());
        table.getSelectionModel().addListSelectionListener(event -> updateReturnButton());
        returned.addActionListener(event -> returnItem());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 425));
        setSize(1060, 560);
        setLocationRelativeTo(null);
        refresh();
    }

    private JPanel inventoryPanel() {
        var panel = new JPanel(new BorderLayout(0, 11));
        panel.setBorder(new EmptyBorder(14, 14, 12, 14));
        panel.setBackground(Color.WHITE);

        var filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        var searchLabel = new JLabel("Search");
        searchLabel.setLabelFor(search);
        filters.add(searchLabel);
        filters.add(search);
        var statusLabel = new JLabel("Status");
        statusLabel.setLabelFor(filter);
        filters.add(statusLabel);
        filters.add(filter);
        panel.add(filters, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        table.setRowHeight(29);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {34, 150, 85, 120, 85, 90};
        for (int index = 0; index < widths.length; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        var footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(summary, BorderLayout.WEST);
        footer.add(returned, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel entryPanel() {
        var panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(14, 15, 12, 15));
        var constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(0, 0, 6, 0);

        var title = new JLabel("Log a found item");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        title.setForeground(INK);
        panel.add(title, constraints);
        addField(panel, constraints, "Item name", name);
        addField(panel, constraints, "Category", category);
        addField(panel, constraints, "Found location", location);
        addField(panel, constraints, "Found date (YYYY-MM-DD)", date);

        var button = new JButton("Add to inventory");
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.addActionListener(event -> addItem());
        panel.add(button, constraints);
        constraints.weighty = 1;
        panel.add(Box.createGlue(), constraints);
        return panel;
    }

    private static void addField(JPanel panel, GridBagConstraints constraints, String text, JComponent field) {
        var label = new JLabel(text);
        label.setLabelFor(field);
        constraints.insets = new Insets(6, 0, 3, 0);
        panel.add(label, constraints);
        constraints.insets = new Insets(0, 0, 7, 0);
        panel.add(field, constraints);
    }

    private void addItem() {
        try {
            Item item = store.add(name.getText(), (String) category.getSelectedItem(),
                    location.getText(), LocalDate.parse(date.getText().strip()));
            name.setText("");
            location.setText("");
            date.setText(LocalDate.now().toString());
            filter.setSelectedIndex(0);
            search.setText("");
            refresh();
            int row = inventory.rows.indexOf(item);
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(table.getCellRect(row, 0, true));
            name.requestFocusInWindow();
        } catch (DateTimeParseException error) {
            showError("Enter a valid date in YYYY-MM-DD format.");
        } catch (IOException | IllegalArgumentException error) {
            showError(error.getMessage());
        }
    }

    private void returnItem() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        Item item = inventory.rows.get(table.convertRowIndexToModel(row));
        int answer = JOptionPane.showConfirmDialog(this, "Mark " + item.name() + " as returned?",
                "Confirm return", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                store.markReturned(item.id());
                refresh();
            } catch (IOException | IllegalArgumentException error) {
                showError(error.getMessage());
            }
        }
    }

    private void refresh() {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        int status = filter.getSelectedIndex();
        List<Item> items = store.items();
        List<Item> visible = new ArrayList<>();
        for (int index = items.size() - 1; index >= 0; index--) {
            Item item = items.get(index);
            if ((status == 1 && item.isReturned()) || (status == 2 && !item.isReturned())) {
                continue;
            }
            if (String.valueOf(item.id()).equals(query)
                    || item.name().toLowerCase(Locale.ROOT).contains(query)
                    || item.category().toLowerCase(Locale.ROOT).contains(query)
                    || item.location().toLowerCase(Locale.ROOT).contains(query)) {
                visible.add(item);
            }
        }
        inventory.rows = visible;
        table.clearSelection();
        inventory.fireTableDataChanged();
        summary.setText(visible.size() + " shown / " + items.size() + " total");
        updateReturnButton();
    }

    private void updateReturnButton() {
        int row = table.getSelectedRow();
        returned.setEnabled(row >= 0 && !inventory.rows.get(table.convertRowIndexToModel(row)).isReturned());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Inventory error", JOptionPane.ERROR_MESSAGE);
    }

    private static final class InventoryModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"ID", "Item", "Category", "Found location", "Found date", "Status"};
        private List<Item> rows = List.of();

        public int getRowCount() { return rows.size(); }
        public int getColumnCount() { return COLUMNS.length; }
        public String getColumnName(int column) { return COLUMNS[column]; }

        public Object getValueAt(int row, int column) {
            Item item = rows.get(row);
            return switch (column) {
                case 0 -> item.id();
                case 1 -> item.name();
                case 2 -> item.category();
                case 3 -> item.location();
                case 4 -> item.foundOn();
                case 5 -> item.isReturned() ? "Returned" : "At desk";
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }
}
