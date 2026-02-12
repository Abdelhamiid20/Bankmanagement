package bank.gui;

import bank.model.Transaction;
import bank.dao.TransactionDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class LogPanel extends JPanel {
    
    private final TransactionDAO transactionDAO;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    // Design Tokens Glassmorphism
    private final Color GLASS_BORDER = new Color(255, 255, 255, 80);
    private final Color TEXT_MAIN = Color.WHITE;

    public LogPanel(boolean darkMode) {
        // darkMode est reçu pour la signature du constructeur mais non stocké
        this.transactionDAO = new TransactionDAO();
        
        setOpaque(false);
        setLayout(new BorderLayout(0, 25));
        setBorder(new EmptyBorder(30, 40, 40, 40));

        // Initialisation du modèle
        String[] columns = {"ID", "ACCOUNT", "OPERATION", "AMOUNT", "TIMESTAMP", "DESCRIPTION"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);

        initUI();
    }

    private void initUI() {
        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("System Audit Logs");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_MAIN);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Bouton Refresh Style Glass (Réutilise la classe du Dashboard)
        DashboardPanel.RoundedButton refreshBtn = new DashboardPanel.RoundedButton("⟳ Refresh Data", new Color(255, 255, 255, 60));
        refreshBtn.setForeground(TEXT_MAIN);
        refreshBtn.setPreferredSize(new Dimension(180, 40));
        refreshBtn.addActionListener(e -> refreshLogs());
        headerPanel.add(refreshBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- Table Section ---
        setupTableStyle();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(GLASS_BORDER, 1));
        
        // Scrollbar minimaliste
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0));
        scrollPane.getVerticalScrollBar().setOpaque(false);
        
        add(scrollPane, BorderLayout.CENTER);

        refreshLogs();
    }

    private void setupTableStyle() {
        table.setRowHeight(55);
        table.setShowGrid(false);
        table.setOpaque(false);
        table.setBackground(new Color(0,0,0,0));
        table.setForeground(TEXT_MAIN);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(255, 255, 255, 45));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setOpaque(false);
                c.setBorder(new EmptyBorder(0, 10, 0, 10));
                
                // Récupération sécurisée du type d'opération
                Object typeObj = tableModel.getValueAt(table.convertRowIndexToModel(row), 2);
                String type = (typeObj != null) ? typeObj.toString() : "";
                
                // Coloration Audit
                if (type.contains("DEPOSIT") || type.contains("IN")) {
                    if (column == 2 || column == 3) c.setForeground(new Color(140, 255, 170));
                    else c.setForeground(TEXT_MAIN);
                } else if (type.contains("WITHDRAWAL") || type.contains("OUT")) {
                    if (column == 2 || column == 3) c.setForeground(new Color(255, 130, 130));
                    else c.setForeground(TEXT_MAIN);
                } else {
                    c.setForeground(TEXT_MAIN);
                }

                // Alignements
                if (column == 0 || column == 4) c.setHorizontalAlignment(JLabel.CENTER);
                else if (column == 3) c.setHorizontalAlignment(JLabel.RIGHT);
                else c.setHorizontalAlignment(JLabel.LEFT);

                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setOpaque(false);
        header.setBackground(new Color(255, 255, 255, 30));
        header.setForeground(TEXT_MAIN);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 45));
        header.setBorder(BorderFactory.createEmptyBorder());
    }

    public void refreshLogs() {
        tableModel.setRowCount(0);
        List<Transaction> transactions = transactionDAO.getAllTransactions();
        if (transactions != null) {
            for (Transaction t : transactions) {
                tableModel.addRow(new Object[]{
                    "TX-" + t.getId(),
                    "#" + t.getAccountId(),
                    t.getType() != null ? t.getType().toUpperCase() : "UNKNOWN",
                    String.format("%.2f DH", t.getAmount()),
                    t.getCreatedAt() != null ? dateFormat.format(t.getCreatedAt()) : "---",
                    t.getDescription()
                });
            }
        }
    }

    public void setDarkMode(boolean darkMode) {
        // Rafraîchissement simple, le style Glass est déjà optimisé
        refreshLogs();
    }
}