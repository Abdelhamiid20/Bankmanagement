package bank.gui;

import bank.model.Account;
import bank.service.AccountService;
import bank.dao.UserSession;
import bank.service.NotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AccountPanel extends JPanel {

    private final JTable table;
    private final DefaultTableModel tableModel;
    private final AccountService accountService;
    private final TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private final UserSession session;

    private final Color GLASS_BORDER = new Color(255, 255, 255, 40);
    private final Color TEXT_COLOR = Color.WHITE;

    public AccountPanel(boolean darkMode, UserSession session) {
        this.session = session;
        this.accountService = new AccountService();
        
        setOpaque(false);
        setLayout(new BorderLayout(0, 25));
        setBorder(new EmptyBorder(30, 40, 40, 40));

        tableModel = new DefaultTableModel(new String[]{"ID", "CLIENT ID", "ACCOUNT NUMBER", "BALANCE", "TYPE"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 3 ? Double.class : Object.class;
            }
        };
        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);

        initUI();
    }

    private void initUI() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(session.getRole().equalsIgnoreCase("ADMIN") ? "ACCOUNTS MANAGEMENT" : "MY PORTFOLIO");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);
        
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
        searchField.setForeground(TEXT_COLOR);
        searchField.setCaretColor(TEXT_COLOR);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(searchField, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        styleTable(table);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(GLASS_BORDER, 1));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setOpaque(false);

        JButton btnRefresh = createStyledButton("↻ Refresh", new Color(255, 255, 255, 40));
        JButton btnNewAccount = createStyledButton("+ New Account", new Color(46, 204, 113, 140));
        JButton btnTransfer = createStyledButton("⇄ Transfer", new Color(155, 89, 182, 140));
        JButton btnDelete = createStyledButton("🗑 Close Account", new Color(231, 76, 60, 140));
        
        btnRefresh.addActionListener(e -> refreshTable());
        btnNewAccount.addActionListener(e -> addAccount());
        btnTransfer.addActionListener(e -> transferMoney());
        btnDelete.addActionListener(e -> deleteAccount());

        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnNewAccount);
        buttonPanel.add(btnTransfer);
        if (session.getRole().equalsIgnoreCase("ADMIN")) buttonPanel.add(btnDelete);

        add(buttonPanel, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        refreshTable();
    }

    private void styleTable(JTable table) {
        table.setRowHeight(55);
        table.setShowGrid(false);
        table.setOpaque(false);
        table.setBackground(new Color(0,0,0,0));
        table.setForeground(TEXT_COLOR);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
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
            private int hoveredRow = -1;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setOpaque(true);
                c.setBorder(new EmptyBorder(0, 15, 0, 15));
                c.setHorizontalAlignment(column == 3 ? JLabel.RIGHT : JLabel.CENTER);

                if (isSelected) c.setBackground(new Color(255, 255, 255, 50));
                else if (row == hoveredRow) c.setBackground(new Color(255, 255, 255, 20));
                else c.setBackground(new Color(0, 0, 0, 0));

                if (column == 3 && value instanceof Double balance) {
                    c.setForeground(balance < 100 ? new Color(255, 110, 110) : new Color(110, 255, 160));
                    c.setText(String.format("%.2f DH ", balance));
                    c.setFont(new Font("Segoe UI", Font.BOLD, 15));
                } else {
                    c.setForeground(TEXT_COLOR);
                }
                return c;
            }
            {
                table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                    @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                        int row = table.rowAtPoint(e.getPoint());
                        if (row != hoveredRow) { hoveredRow = row; table.repaint(); }
                    }
                });
            }
        });
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        
        List<Account> accounts;
        if (session.getRole().equalsIgnoreCase("ADMIN")) {
            accounts = accountService.getAllAccounts();
        } else {
            // ✅ Utiliser une liste pour que le client voit tous ses comptes créés
            accounts = accountService.getAccountsByUserId(session.getId()); 
        }

        if (accounts != null) {
            for (Account a : accounts) addAccountToTable(a);
        }
    }

    private void addAccountToTable(Account a) {
        tableModel.addRow(new Object[]{
            a.getId(), a.getClientId(), a.getAccountNumber(), a.getBalance(), a.getAccountType()
        });
    }

    private void addAccount() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        // ✅ Passage de la session au dialogue pour gérer la restriction client
        AccountFormDialog dialog = new AccountFormDialog(parent, accountService, session);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            NotificationService.showToast(this, "✅ Account created!", new Color(46, 204, 113));
            refreshTable();
        }
    }

    private void transferMoney() {
        int row = table.getSelectedRow();
        if (row < 0) {
            NotificationService.showToast(this, "⚠️ Select a source account first", Color.ORANGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        int clientId = (int) tableModel.getValueAt(modelRow, 1);
        String accNum = (String) tableModel.getValueAt(modelRow, 2);
        double balance = (double) tableModel.getValueAt(modelRow, 3);
        String type = (String) tableModel.getValueAt(modelRow, 4);

        Account selectedAccount = new Account(clientId, accNum, balance, type);
        selectedAccount.setId(id);

        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        TransferDialog dialog = new TransferDialog(parent, selectedAccount, accountService);
        dialog.setVisible(true);

        if (dialog.isSucceeded()) {
            NotificationService.showToast(this, "⇄ Transfer completed!", new Color(155, 89, 182));
            refreshTable();
        }
    }

    private void deleteAccount() {
        int row = table.getSelectedRow();
        if (row < 0) {
            NotificationService.showToast(this, "🔎 Select an account", TEXT_COLOR);
            return;
        }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Close account #" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            accountService.deleteAccount(id);
            NotificationService.showToast(this, "🗑 Account closed.", new Color(231, 76, 60));
            refreshTable();
        }
    }

    private void filter() {
        String text = searchField.getText();
        sorter.setRowFilter(text.trim().isEmpty() ? null : RowFilter.regexFilter("(?i)" + text));
    }

    private JButton createStyledButton(String text, Color bg) {
        DashboardPanel.RoundedButton btn = new DashboardPanel.RoundedButton(text, bg);
        btn.setForeground(TEXT_COLOR);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13)); 
        btn.setPreferredSize(new Dimension(170, 40));
        return btn;
    }
}