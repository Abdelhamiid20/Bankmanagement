package bank.gui;

import bank.dao.AccountDAO;
import bank.dao.UserDAO;
import bank.dao.TransactionDAO;
import bank.dao.UserSession;
import bank.model.Account; // Ajouté
import bank.model.Transaction;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardPanel extends JPanel {

    private final UserDAO clientDAO = new UserDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final UserSession session;
    private final JPanel contentWrapper;
    
    // Nouveaux composants pour la gestion multi-comptes
    private JComboBox<Account> accountSelector;
    private Account selectedAccount; 

    private final Color GLASS_BG = new Color(255, 255, 255, 25);
    private final Color GLASS_BORDER = new Color(255, 255, 255, 60);
    private final Color TEXT_COLOR = Color.WHITE;

    public DashboardPanel(boolean darkMode, UserSession session) {
        this.session = session;
        setOpaque(false);
        setLayout(new BorderLayout());
        
        contentWrapper = new JPanel(new BorderLayout(25, 25));
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(30, 35, 30, 35));
        
        // Initialisation du premier compte par défaut pour un client
        if (!"ADMIN".equals(session.getRole())) {
            List<Account> accounts = accountDAO.getAccountsByUserId(session.getId());
            if (!accounts.isEmpty()) {
                this.selectedAccount = accounts.get(0);
            }
        }

        initUI();
        add(contentWrapper, BorderLayout.CENTER);
    }

    private void initUI() {
        contentWrapper.removeAll();

        // ---------------- HEADER ----------------
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JPanel leftHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        leftHeader.setOpaque(false);

        String welcomeMsg = "ADMIN".equals(session.getRole()) ? "Financial Analytics" : "Welcome back, " + session.getUsername();
        JLabel title = new JLabel(welcomeMsg);
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(TEXT_COLOR);
        leftHeader.add(title);

        // Ajout du sélecteur si c'est un client
        if (!"ADMIN".equals(session.getRole())) {
            setupAccountSelector();
            JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            selectorPanel.setOpaque(false);
            JLabel selLabel = new JLabel("Active Account: ");
            selLabel.setForeground(new Color(200, 200, 200));
            selectorPanel.add(selLabel);
            selectorPanel.add(accountSelector);
            leftHeader.add(selectorPanel);
        }
        
        RoundedButton refreshBtn = new RoundedButton("↻ Refresh Data", new Color(155, 89, 182, 180));
        refreshBtn.setForeground(TEXT_COLOR);
        refreshBtn.setPreferredSize(new Dimension(160, 42));
        refreshBtn.addActionListener(e -> refreshDashboard());

        header.add(leftHeader, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        contentWrapper.add(header, BorderLayout.NORTH);

        // ---------------- BODY ----------------
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        gbc.gridy = 0; gbc.weighty = 0.3;
        gbc.insets = new Insets(0, 0, 30, 0);
        body.add(createTopSection(), gbc);

        gbc.gridy = 1; gbc.weighty = 0.4;
        gbc.insets = new Insets(0, 0, 30, 0);
        JPanel chartsContainer = new JPanel(new GridLayout(1, 2, 30, 0));
        chartsContainer.setOpaque(false);
        chartsContainer.add(createStyledChartPanel(createTransactionPieChart()));
        chartsContainer.add(createStyledChartPanel(createMonthlyTransactionsChart()));
        body.add(chartsContainer, gbc);

        gbc.gridy = 2; gbc.weighty = 0.3;
        body.add(createTableSection(), gbc);

        contentWrapper.add(body, BorderLayout.CENTER);
    }

    private void setupAccountSelector() {
        List<Account> accounts = accountDAO.getAccountsByUserId(session.getId());
        accountSelector = new JComboBox<>(accounts.toArray(new Account[0]));
        
        // Design du ComboBox
        accountSelector.setBackground(new Color(45, 45, 50));
        accountSelector.setForeground(Color.WHITE);
        accountSelector.setPreferredSize(new Dimension(200, 30));
        accountSelector.setBorder(BorderFactory.createLineBorder(GLASS_BORDER));
        
        // Renderer pour afficher le numéro de compte
        accountSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Account acc) l.setText(acc.getAccountNumber() + " (" + acc.getAccountType() + ")");
                return l;
            }
        });

        // Event: Update dashboard on change
        accountSelector.addActionListener(e -> {
            this.selectedAccount = (Account) accountSelector.getSelectedItem();
            refreshDashboard(); // Refresh UI with new account data
        });
        
        if (selectedAccount != null) accountSelector.setSelectedItem(selectedAccount);
    }

    private JPanel createTopSection() {
        JPanel section = new JPanel(new BorderLayout(30, 0));
        section.setOpaque(false);

        double displayBalance;
        String accNumber;

        if ("ADMIN".equals(session.getRole())) {
            displayBalance = accountDAO.getTotalBalance();
            accNumber = "**** **** **** 1001";
        } else {
            // Utilise le compte sélectionné ou le premier par défaut
            displayBalance = (selectedAccount != null) ? selectedAccount.getBalance() : 0.0;
            accNumber = (selectedAccount != null) ? selectedAccount.getAccountNumber() : "NO ACCOUNT";
        }

        Color startCard = "ADMIN".equals(session.getRole()) ? new Color(212, 175, 55) : new Color(155, 89, 182);
        Color endCard = "ADMIN".equals(session.getRole()) ? new Color(184, 134, 11) : new Color(41, 128, 185);

        BankCard mainCard = new BankCard(
            String.format("%.2f", displayBalance),
            accNumber,
            session.getUsername().toUpperCase(), 
            startCard, 
            endCard
        );

        List<Transaction> userTrans = getFilteredTransactions();
        double totalIn = userTrans.stream()
                .filter(t -> t.getType().contains("IN") || t.getType().equals("DEPOSIT"))
                .mapToDouble(Transaction::getAmount).sum();
        double totalOut = userTrans.stream()
                .filter(t -> t.getType().contains("OUT") || t.getType().equals("WITHDRAW") || t.getType().equals("BILL_PAYMENT"))
                .mapToDouble(Transaction::getAmount).sum();

        JPanel sideStats = new JPanel(new GridLayout(2, 2, 20, 20));
        sideStats.setOpaque(false);
        
        if ("ADMIN".equals(session.getRole())) {
            sideStats.add(createMiniStat("TOTAL CLIENTS", String.valueOf(clientDAO.getAllClients().size()), new Color(46, 204, 113)));
            sideStats.add(createMiniStat("SYSTEM VOLUMES", String.format("%.0f $", totalIn + totalOut), new Color(231, 76, 60)));
            sideStats.add(createMiniStat("ACTIVE ACCOUNTS", String.valueOf(accountDAO.getAccountCount()), new Color(241, 196, 15)));
            sideStats.add(createMiniStat("SYSTEM STATUS", "HEALTHY", new Color(52, 152, 219)));
        } else {
            sideStats.add(createMiniStat("TOTAL INCOME", String.format("+ %.2f DH", totalIn), new Color(46, 204, 113)));
            sideStats.add(createMiniStat("TOTAL EXPENSES", String.format("- %.2f DH", totalOut), new Color(231, 76, 60)));
            sideStats.add(createMiniStat("CURRENT BALANCE", String.format("%.2f DH", displayBalance), new Color(241, 196, 15)));
            sideStats.add(createMiniStat("ACCOUNT TYPE", (selectedAccount != null ? selectedAccount.getAccountType() : "N/A"), new Color(52, 152, 219)));
        }

        section.add(mainCard, BorderLayout.WEST);
        section.add(sideStats, BorderLayout.CENTER);
        return section;
    }

    private List<Transaction> getFilteredTransactions() {
        if ("ADMIN".equals(session.getRole())) {
            return transactionDAO.getAllTransactions();
        } else {
            // Filtrage par compte sélectionné pour le client
            if (selectedAccount != null) {
                return transactionDAO.getTransactionsByAccountId(selectedAccount.getId());
            }
            return transactionDAO.getTransactionsByUserId(session.getId());
        }
    }

    private JPanel createMiniStat(String title, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255,255,255,30), 1),
            new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.setForeground(new Color(180, 180, 180));
        
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 22));
        v.setForeground(Color.WHITE);

        JPanel bar = new JPanel();
        bar.setPreferredSize(new Dimension(4, 0));
        bar.setBackground(accent);
        
        JPanel textContainer = new JPanel(new GridLayout(2, 1));
        textContainer.setOpaque(false);
        textContainer.add(t);
        textContainer.add(v);

        p.add(bar, BorderLayout.WEST);
        p.add(textContainer, BorderLayout.CENTER);
        textContainer.setBorder(new EmptyBorder(0, 10, 0, 0));
        
        return p;
    }

    private JPanel createTableSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        JLabel label = new JLabel("Recent Activity" + (selectedAccount != null ? " (" + selectedAccount.getAccountNumber() + ")" : ""));
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(TEXT_COLOR);
        label.setBorder(new EmptyBorder(0, 0, 15, 0));
        section.add(label, BorderLayout.NORTH);
        section.add(createRecentTransactionsTable(), BorderLayout.CENTER);
        return section;
    }

    private JScrollPane createRecentTransactionsTable() {
        Object[] columns = {"ACCOUNT", "TYPE", "DESCRIPTION", "AMOUNT", "DATE"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        getFilteredTransactions().stream()
                .limit(6)
                .forEach(t -> model.addRow(new Object[]{
                        "ACC-" + t.getAccountId(), 
                        t.getType().toUpperCase(),
                        t.getDescription(),
                        String.format("%.2f DH", t.getAmount()),
                        t.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                }));

        JTable table = new JTable(model);
        table.setRowHeight(45);
        table.setShowGrid(false);
        table.setOpaque(false);
        table.setBackground(new Color(0,0,0,0));
        table.setForeground(TEXT_COLOR);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(255, 255, 255, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setOpaque(false);
                c.setHorizontalAlignment(column == 3 ? JLabel.RIGHT : JLabel.LEFT);
                if (column == 3) {
                    String type = table.getValueAt(row, 1).toString();
                    if(type.contains("IN") || type.equals("DEPOSIT")) c.setForeground(new Color(110, 255, 160));
                    else c.setForeground(new Color(255, 110, 110));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, centerRenderer);
        table.getTableHeader().setBackground(new Color(255,255,255,30));
        table.getTableHeader().setForeground(TEXT_COLOR);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(GLASS_BORDER, 1));
        return scroll;
    }

    private JPanel createStyledChartPanel(JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setOpaque(false);
        panel.setBackground(new Color(0,0,0,0));
        JPanel container = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(GLASS_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.dispose();
            }
        };
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(15, 15, 15, 15));
        container.add(panel);
        return container;
    }

    private JFreeChart createTransactionPieChart() {
        List<Transaction> trans = getFilteredTransactions();
        long deposits = trans.stream().filter(t -> t.getType().contains("IN") || t.getType().equals("DEPOSIT")).count();
        long withdrawals = trans.size() - deposits;

        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Incomes", deposits);
        dataset.setValue("Expenses", withdrawals);
        
        JFreeChart chart = ChartFactory.createPieChart("Flow Distribution", dataset, true, true, false);
        styleChart(chart);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setSectionPaint("Incomes", new Color(46, 204, 113, 160));
        plot.setSectionPaint("Expenses", new Color(231, 76, 60, 160));
        plot.setLabelGenerator(null); 
        return chart;
    }

    private JFreeChart createMonthlyTransactionsChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
        
        Map<String, Long> monthlyCounts = getFilteredTransactions().stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(formatter),
                        Collectors.counting()
                ));
        
        monthlyCounts.forEach((month, count) -> dataset.addValue(count, "Transactions", month));
        
        JFreeChart chart = ChartFactory.createBarChart("Activity Pulse", null, null, dataset, PlotOrientation.VERTICAL, false, true, false);
        styleChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(155, 89, 182));
        renderer.setBarPainter(new StandardBarPainter());
        plot.getDomainAxis().setTickLabelPaint(TEXT_COLOR);
        plot.getRangeAxis().setTickLabelPaint(TEXT_COLOR);
        return chart;
    }

    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(new Color(0,0,0,0));
        chart.getTitle().setPaint(TEXT_COLOR);
        chart.getPlot().setBackgroundPaint(new Color(0,0,0,0));
        chart.getPlot().setOutlineVisible(false);
        if(chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(new Color(0,0,0,0));
            chart.getLegend().setItemPaint(TEXT_COLOR);
            chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        }
    }

    private void refreshDashboard() {
        SwingUtilities.invokeLater(() -> {
            initUI();
            revalidate();
            repaint();
        });
    }

    public void refreshStats() {
        refreshDashboard();
    }

    public static class RoundedButton extends JButton {
        private final Color bgColor;
        public RoundedButton(String text, Color bg) { 
            super(text); 
            this.bgColor = bg;
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); 
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? bgColor.darker() : (getModel().isRollover() ? bgColor.brighter() : bgColor));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            super.paintComponent(g2);
            g2.dispose();
        }
    }
}