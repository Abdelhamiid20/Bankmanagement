package bank.gui;

import bank.dao.UserSession;
import bank.model.Account;
import bank.model.Transaction;
import bank.service.AccountService;
import bank.service.TransactionService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ClientPanel extends JPanel {

    private final UserSession session;
    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService();
    
    private JLabel balanceLabel;
    private JLabel cardNumberLabel;
    private JTable transactionTable;
    private DefaultTableModel tableModel;

    // --- DESIGN SYSTEM HMITTY BANK ---
    private final Color BG_DARK = new Color(24, 24, 28);
    private final Color ACCENT_PURPLE = new Color(155, 89, 182);
    private final Color CARD_PURPLE = new Color(100, 50, 150);
    private final Color TEXT_WHITE = new Color(255, 255, 255);
    private final Color TEXT_GRAY = new Color(150, 150, 150);

    public ClientPanel(boolean isDark, UserSession session) {
        this.session = session;
        
        setLayout(new BorderLayout(25, 25));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(30, 35, 30, 35));

        initUI();
        refreshData(); 
    }

    private void initUI() {
        // 1. HEADER DYNAMIQUE
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel welcome = new JLabel("HMITTY • " + session.getUsername());
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 30));
        welcome.setForeground(TEXT_WHITE);
        
        // Date dynamique au format HMITTY
        String currentDate = new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date());
        JLabel dateLbl = new JLabel(currentDate);
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLbl.setForeground(TEXT_GRAY);
        
        header.add(welcome, BorderLayout.NORTH);
        header.add(dateLbl, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // 2. CORPS CENTRAL
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 40, 0));
        mainContent.setOpaque(false);

        mainContent.add(createBankCard("HMITTY PREMIUM", "**** **** **** ****", "0.00 DH"));
        mainContent.add(createQuickActions());

        add(mainContent, BorderLayout.CENTER);

        // 3. BAS DE PAGE (Tableau des dernières transactions)
        add(createTransactionsTable(), BorderLayout.SOUTH);
    }

    private JPanel createBankCard(String title, String number, String amount) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_PURPLE, getWidth(), getHeight(), CARD_PURPLE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Dessin du logo HMITTY discret sur la carte
                g2.setColor(new Color(255, 255, 255, 40));
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 40));
                g2.drawString("HB", getWidth() - 70, 60);

                g2.setColor(new Color(255, 215, 0, 180));
                g2.fillRoundRect(35, 70, 50, 35, 10, 10); // Puce dorée
                g2.dispose();
            }
        };
        card.setPreferredSize(new Dimension(380, 220));
        card.setLayout(null);

        JLabel t = new JLabel(title);
        t.setBounds(35, 25, 200, 25);
        t.setForeground(new Color(255, 255, 255, 180));
        t.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card.add(t);

        balanceLabel = new JLabel(amount);
        balanceLabel.setBounds(35, 120, 350, 45);
        balanceLabel.setForeground(TEXT_WHITE);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        card.add(balanceLabel);

        cardNumberLabel = new JLabel(number);
        cardNumberLabel.setBounds(35, 175, 300, 25);
        cardNumberLabel.setForeground(TEXT_WHITE);
        cardNumberLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        card.add(cardNumberLabel);

        return card;
    }

    private JPanel createQuickActions() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JLabel label = new JLabel("Quick Operations");
        label.setForeground(TEXT_WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(label, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 3, 15, 0));
        grid.setOpaque(false);

        grid.add(createActionButton("Transfer", "💸"));
        grid.add(createActionButton("Bills", "🧾"));
        grid.add(createActionButton("Support", "🎧"));

        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JButton createActionButton(String text, String icon) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout(0, 8));
        btn.setBackground(new Color(40, 40, 50));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(20, 5, 20, 5));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLbl.setForeground(Color.WHITE);

        JLabel textLbl = new JLabel(text, SwingConstants.CENTER);
        textLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        textLbl.setForeground(Color.WHITE);

        btn.add(iconLbl, BorderLayout.CENTER);
        btn.add(textLbl, BorderLayout.SOUTH);
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_PURPLE); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(40, 40, 50)); }
            @Override
            public void mouseClicked(MouseEvent e) {
                if(text.equals("Transfer")) { 
                    openTransferDialog(); 
                } else if(text.equals("Bills")) {
                    switchToPanel("BILLS");
                } else if(text.equals("Support")) {
                    JOptionPane.showMessageDialog(ClientPanel.this, "Contacting HMITTY Support...");
                }
            }
        });
        return btn;
    }

    private void switchToPanel(String cardName) {
        Container parent = getParent();
        while (parent != null && !(parent.getLayout() instanceof CardLayout)) {
            parent = parent.getParent();
        }
        if (parent != null) {
            CardLayout cl = (CardLayout) parent.getLayout();
            cl.show(parent, cardName);
        }
    }

 private void openTransferDialog() {
    // 1. On récupère le compte complet de l'utilisateur actuel
    Account currentAccount = accountService.getAccountByUserId(session.getId());
    
    if (currentAccount == null) {
        JOptionPane.showMessageDialog(this, "No active account found for HMITTY BANK.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // 2. On récupère la fenêtre parente (MainFrame)
    Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
    
    // 3. On appelle le constructeur avec les 3 arguments requis :
    // Frame parent, Account sourceAccount, AccountService accountService
    TransferDialog dialog = new TransferDialog(parentFrame, currentAccount, accountService);
    dialog.setVisible(true);

    // 4. Si le transfert a réussi, on rafraîchit l'interface
    if (dialog.isSucceeded()) {
        refreshData(); 
    }
}

  // ... (garder le début du code identique)

    public void refreshData() {
        Account acc = accountService.getAccountByUserId(session.getId());
        if (acc != null) {
            balanceLabel.setText(String.format("%.2f DH", acc.getBalance()));
            cardNumberLabel.setText(acc.getAccountNumber());

            tableModel.setRowCount(0);
            List<Transaction> transactions = transactionService.getTransactionsByAccountId(acc.getId());
            
            int limit = Math.min(transactions.size(), 8); // On peut en afficher un peu plus
            for (int i = 0; i < limit; i++) {
                Transaction t = transactions.get(i);
                String typeSign = (t.getType().contains("IN") || t.getType().equalsIgnoreCase("DEPOSIT")) ? "+" : "-";
                
                // Ici, on ajoute les données. Le jaune est géré par le Renderer plus bas.
                tableModel.addRow(new Object[]{
                    t.getDescription(),
                    "Recent", 
                    typeSign + String.format("%.2f DH", t.getAmount()),
                    "Completed"
                });
            }
        }
    }

    private JPanel createTransactionsTable() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 280));

        JLabel title = new JLabel("HMITTY BANK Activity");
        title.setForeground(TEXT_WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(10, 0, 15, 0));

        String[] cols = {"Transaction", "Date", "Amount", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        transactionTable = new JTable(tableModel);
        
        // --- APPLICATION DU JAUNE SUR LA COLONNE "AMOUNT" (Index 2) ---
        transactionTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setForeground(new Color(255, 215, 0)); // JAUNE HMITTY (Gold)
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setHorizontalAlignment(SwingConstants.RIGHT);
                return c;
            }
        });

        // Style général de la table
        transactionTable.setBackground(new Color(32, 32, 40));
        transactionTable.setForeground(TEXT_WHITE);
        transactionTable.setRowHeight(45);
        transactionTable.setShowGrid(false);
        transactionTable.setSelectionBackground(new Color(155, 89, 182, 100));
        
        transactionTable.getTableHeader().setBackground(new Color(45, 45, 55));
        transactionTable.getTableHeader().setForeground(TEXT_WHITE);
        transactionTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(transactionTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(32, 32, 40));

        p.add(title, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }
}