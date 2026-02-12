package bank.gui;

import bank.dao.TransactionDAO;
import bank.dao.UserSession;
import bank.model.Transaction;
import bank.service.NotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
public class TransactionPanel extends JPanel {

    private final UserSession session;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final TransactionDAO transactionDAO;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm");

    private final Color GLASS_BORDER = new Color(255, 255, 255, 40);
    private final Color TEXT_COLOR = Color.WHITE;
    private final Color ACCENT_COLOR = new Color(155, 89, 182);

    // ✅ CORRECTION 1 : Suppression du boolean darkMode pour matcher la MainFrame
    public TransactionPanel(UserSession session) {
        this.session = session;
        this.transactionDAO = new TransactionDAO();
        
        setOpaque(false);
        setLayout(new BorderLayout(0, 25));
        setBorder(new EmptyBorder(30, 40, 40, 40));

        tableModel = new DefaultTableModel(new String[]{"ID", "ACCOUNT", "TYPE", "AMOUNT", "DESCRIPTION", "DATE"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                return column == 3 ? Double.class : Object.class;
            }
        };

        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        searchField = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        searchField.setOpaque(false);
        searchField.setBorder(new EmptyBorder(0, 15, 0, 15));
        searchField.setPreferredSize(new Dimension(300, 40));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        initUI();
    }

    private void initUI() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(session.getRole().equalsIgnoreCase("ADMIN") ? "GLOBAL LEDGER" : "MY TRANSACTIONS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(ACCENT_COLOR);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(searchField, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(GLASS_BORDER, 1));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setOpaque(false);

        JButton btnRefresh = createStyledButton("↻ Refresh", new Color(255, 255, 255, 40));
        btnRefresh.addActionListener(e -> loadData()); // ✅ CORRECTION 2 : Appel de loadData()
        buttonPanel.add(btnRefresh);

        if (session.getRole().equalsIgnoreCase("ADMIN")) {
            JButton btnDelete = createStyledButton("🗑 Delete Entry", new Color(231, 76, 60, 140));
            btnDelete.addActionListener(e -> deleteTransaction());
            buttonPanel.add(btnDelete);
        }

        add(buttonPanel, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        loadData(); // ✅ Appel de loadData au démarrage
    }

    // ✅ CORRECTION 3 : Renommer refreshTable en loadData pour correspondre à la MainFrame
    public void loadData() {
        tableModel.setRowCount(0);
        List<Transaction> transactions = session.getRole().equalsIgnoreCase("ADMIN") ? 
                                         transactionDAO.getAllTransactions() : 
                                         transactionDAO.getTransactionsByUserId(session.getId());

        if (transactions != null) {
            for (Transaction t : transactions) {
                String dateStr = (t.getCreatedAt() != null) ? dateFormat.format(t.getCreatedAt()) : "N/A";
                tableModel.addRow(new Object[]{
                    t.getId(), t.getAccountId(), t.getType().toUpperCase(), t.getAmount(), t.getDescription(), dateStr
                });
            }
        }
    }

    // Le reste (styleTable, deleteTransaction, filter, createStyledButton) reste identique à ton code
    private void styleTable(JTable table) {
        table.setRowHeight(55);
        table.setShowGrid(false);
        table.setOpaque(false);
        table.setBackground(new Color(0,0,0,0));
        table.setForeground(TEXT_COLOR);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(255, 255, 255, 45));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 50));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value.toString().toUpperCase());
                lbl.setOpaque(true);
                lbl.setBackground(new Color(25, 25, 30));
                lbl.setForeground(new Color(180, 180, 180));
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setHorizontalAlignment(column == 3 ? JLabel.RIGHT : JLabel.CENTER);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(255, 255, 255, 30)));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setOpaque(true);
                c.setBorder(new EmptyBorder(0, 15, 0, 15));
                c.setHorizontalAlignment(column == 3 ? JLabel.RIGHT : JLabel.CENTER);

                if (isSelected) c.setBackground(new Color(255, 255, 255, 50));
                else c.setBackground(new Color(0, 0, 0, 0));

                Object typeVal = table.getModel().getValueAt(table.convertRowIndexToModel(row), 2);
                String type = (typeVal != null) ? typeVal.toString().toUpperCase() : "";
                boolean isNegative = type.contains("WITHDRAW") || type.contains("OUT") || type.contains("TRANSFER");

                if (column == 3) { 
                    c.setForeground(isNegative ? new Color(255, 110, 110) : new Color(110, 255, 160));
                    String symbol = isNegative ? "↑ -" : "↓ +";
                    c.setText(symbol + String.format(" %.2f DH", (Double)value));
                    c.setFont(new Font("Segoe UI", Font.BOLD, 15));
                } else if (column == 2) {
                    c.setForeground(isNegative ? new Color(255, 110, 110, 180) : new Color(110, 255, 160, 180));
                } else {
                    c.setForeground(TEXT_COLOR);
                }
                return c;
            }
        });
    }

    private JButton createStyledButton(String text, Color bg) {
        DashboardPanel.RoundedButton btn = new DashboardPanel.RoundedButton(text, bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(170, 40));
        return btn;
    }

    private void deleteTransaction() {
        int row = table.getSelectedRow();
        if (row < 0) {
            NotificationService.showToast(this, "🔎 Select a record", TEXT_COLOR);
            return;
        }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        if (JOptionPane.showConfirmDialog(this, "Delete log entry #" + id + "?", "Admin Panel", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                transactionDAO.deleteTransaction(id);
                NotificationService.showToast(this, "Record Deleted", new Color(231, 76, 60));
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void filter() {
        String text = searchField.getText();
        sorter.setRowFilter(text.trim().isEmpty() ? null : RowFilter.regexFilter("(?i)" + text));
    }
}