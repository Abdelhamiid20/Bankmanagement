package bank.gui;

import bank.model.Account;
import bank.service.AccountService;
import bank.service.TransactionService;
import bank.service.PDFGenerator; // Import du nouveau service
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class TransferDialog extends JDialog {
    private final Account sourceAccount;
    private JTextField txtTargetAccount;
    private JTextField txtAmount;
    private final AccountService accountService;
    private final TransactionService transactionService = new TransactionService();
    private boolean succeeded = false;

    // --- HMITTY DESIGN SYSTEM ---
    private final Color ACCENT_PURPLE = new Color(155, 89, 182);
    private final Color BG_DARK = new Color(24, 24, 28);
    private final Color GOLD = new Color(255, 215, 0);
    private final Color FIELD_BG = new Color(40, 40, 50);

    public TransferDialog(Frame parent, Account sourceAccount, AccountService accountService) {
        super(parent, "HMITTY Secure Transfer", true);
        this.sourceAccount = sourceAccount;
        this.accountService = accountService;
        initUI();
    }

    private void initUI() {
        setSize(420, 580);
        setLocationRelativeTo(getOwner());
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 420, 580, 30, 30));
        setBackground(new Color(0, 0, 0, 0));

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                g2.setColor(new Color(155, 89, 182, 60));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 30, 30);
                g2.dispose();
            }
        };
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(35, 40, 35, 40));

        JLabel title = new JLabel("HMITTY TRANSFER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT_PURPLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtTargetAccount = createStyledField("ACC-XXXX", false);
        txtAmount = createStyledField("0.00", true);

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(30));
        
        mainPanel.add(createLabel("FROM (YOUR BALANCE)"));
        JLabel lblFrom = new JLabel(String.format("%s [ %.2f DH ]", sourceAccount.getAccountNumber(), sourceAccount.getBalance()));
        lblFrom.setForeground(GOLD);
        lblFrom.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFrom.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(lblFrom);
        
        mainPanel.add(Box.createVerticalStrut(25));
        
        JPanel recipientHeader = new JPanel(new BorderLayout());
        recipientHeader.setOpaque(false);
        recipientHeader.setMaximumSize(new Dimension(Short.MAX_VALUE, 20));
        recipientHeader.add(createLabel("RECIPIENT ACCOUNT NUMBER"), BorderLayout.WEST);
        
        JButton btnMyAccounts = new JButton("My Accounts ▾");
        btnMyAccounts.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnMyAccounts.setForeground(ACCENT_PURPLE);
        btnMyAccounts.setContentAreaFilled(false);
        btnMyAccounts.setBorderPainted(false);
        btnMyAccounts.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMyAccounts.addActionListener(e -> showMyAccountsMenu(btnMyAccounts));
        recipientHeader.add(btnMyAccounts, BorderLayout.EAST);
        
        mainPanel.add(recipientHeader);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(txtTargetAccount);
        
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(createLabel("AMOUNT TO SEND (DH)"));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(txtAmount);

        mainPanel.add(Box.createVerticalStrut(40));
        JButton btnSend = new JButton("Authorize Transfer");
        styleButton(btnSend, ACCENT_PURPLE);
        btnSend.addActionListener(e -> handleTransfer());
        
        JButton btnCancel = new JButton("Cancel");
        styleButton(btnCancel, new Color(255, 255, 255, 15));
        btnCancel.addActionListener(e -> dispose());

        mainPanel.add(btnSend);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(btnCancel);

        add(mainPanel);
    }

    private void showMyAccountsMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(FIELD_BG);
        menu.setBorder(BorderFactory.createLineBorder(ACCENT_PURPLE));

        List<Account> myAccounts = accountService.getAccountsByUserId(sourceAccount.getClientId());
        for (Account acc : myAccounts) {
            if (!acc.getAccountNumber().equals(sourceAccount.getAccountNumber())) {
                JMenuItem item = new JMenuItem(acc.getAccountNumber() + " (" + acc.getAccountType() + ")");
                item.setForeground(Color.WHITE);
                item.setBackground(FIELD_BG);
                item.addActionListener(e -> txtTargetAccount.setText(acc.getAccountNumber()));
                menu.add(item);
            }
        }

        if (menu.getComponentCount() == 0) {
            JMenuItem none = new JMenuItem("No other accounts found");
            none.setEnabled(false);
            menu.add(none);
        }
        menu.show(invoker, 0, invoker.getHeight());
    }

    private void handleTransfer() {
        try {
            String amountStr = txtAmount.getText().trim();
            String targetAccNum = txtTargetAccount.getText().trim();

            if (targetAccNum.isEmpty() || amountStr.isEmpty()) {
                showError("Please fill in all fields.");
                return;
            }

            double amount = Double.parseDouble(amountStr);

            if (amount <= 0) {
                showError("Please enter a valid positive amount.");
                return;
            }

            if (sourceAccount.getBalance() < amount) {
                showError("Insufficient funds! \nAvailable: " + sourceAccount.getBalance() + " DH");
                return;
            }

            JPasswordField pf = new JPasswordField();
            pf.setFont(new Font("Arial", Font.BOLD, 22));
            pf.setHorizontalAlignment(JTextField.CENTER);
            pf.setBackground(FIELD_BG);
            pf.setForeground(Color.WHITE);
            pf.setCaretColor(ACCENT_PURPLE);
            
            int okCxl = JOptionPane.showConfirmDialog(this, pf, "Confirm with Secret PIN (1234)", 
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (okCxl == JOptionPane.OK_OPTION) {
                String enteredPin = new String(pf.getPassword());
                
                if (enteredPin.equals("1234")) { 
                    Account targetAcc = accountService.getAccountByNumber(targetAccNum);
                    
                    if (targetAcc == null) {
                        showError("Recipient account [" + targetAccNum + "] not found.");
                        return;
                    }

                    if (targetAcc.getAccountNumber().equals(sourceAccount.getAccountNumber())) {
                        showError("Source and target accounts must be different.");
                        return;
                    }

                    boolean success = transactionService.transferMoney(
                        sourceAccount.getId(), 
                        targetAcc.getId(), 
                        amount, 
                        "HMITTY Pay to " + targetAccNum
                    );

                    if (success) {
                        succeeded = true;
                        
                        // --- GÉNÉRATION DU REÇU PDF ---
                        String txId = "HMT-" + System.currentTimeMillis() / 1000;
                        PDFGenerator.generateTransferReceipt(
                            sourceAccount.getAccountNumber(), 
                            targetAccNum, 
                            amount, 
                            txId
                        );

                        dispose();
                    } else {
                        showError("System error during database update.");
                    }
                } else {
                    showError("Invalid PIN code.");
                }
            }
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric amount.");
        }
    }

    private JTextField createStyledField(String hint, boolean isAmount) {
        JTextField f = new JTextField();
        f.setOpaque(true); // Empêche le blanchiment
        f.setMaximumSize(new Dimension(Short.MAX_VALUE, 45));
        f.setBackground(FIELD_BG);
        f.setForeground(isAmount ? GOLD : Color.WHITE);
        f.setCaretColor(ACCENT_PURPLE);
        f.setFont(new Font("Segoe UI", Font.BOLD, isAmount ? 20 : 14));
        f.setHorizontalAlignment(JTextField.CENTER);
        f.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 20), 1));
        
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createLineBorder(ACCENT_PURPLE, 1));
            }
            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 20), 1));
            }
        });
        
        return f;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(150, 150, 150));
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setMaximumSize(new Dimension(Short.MAX_VALUE, 50));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "HMITTY Pay Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isSucceeded() { return succeeded; }
}