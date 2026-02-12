package bank.gui;

import bank.dao.BillDAO;
import bank.dao.UserSession;
import bank.model.Account;
import bank.model.BillProvider;
import bank.service.AccountService;
import bank.service.TransactionService;
import bank.service.NotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class BillsPanel extends JPanel {
    private final UserSession session;
    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService();
    private final BillDAO billDAO = new BillDAO();

    private JPanel grid;
    private JTextField searchField;

    // --- DESIGN SYSTEM HMITTY BANK ---
    private final Color BG_DARK = new Color(24, 24, 28);
    private final Color ACCENT_GREEN = new Color(46, 204, 113);
    private final Color CARD_BG = new Color(40, 40, 50);
    private final Color TEXT_WHITE = Color.WHITE;
    private final Color TEXT_GRAY = new Color(150, 150, 160);

    public BillsPanel(UserSession session) {
        this.session = session;
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        initUI();
    }

    private void initUI() {
        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);

        JLabel title = new JLabel("HMITTY Payments Center");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_WHITE);

        // Barre de recherche
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 35));
        searchField.setBackground(new Color(35, 35, 45));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(ACCENT_GREEN);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 75)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterServices(); }
            public void removeUpdate(DocumentEvent e) { filterServices(); }
            public void changedUpdate(DocumentEvent e) { filterServices(); }
        });

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("🔍 "));
        searchBar.add(searchField);

        header.add(title, BorderLayout.WEST);
        header.add(searchBar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // --- SERVICE GRID ---
        grid = new JPanel(new GridLayout(0, 3, 20, 20)); 
        grid.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(grid);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        loadData(); // Utilisation de loadData pour initialiser
    }

    /**
     * Cette méthode remplace ton ancienne loadServices et loadData conflictuelle.
     * Elle est appelée par la MainFrame pour rafraîchir l'interface.
     */
    public void loadData() {
        String filter = (searchField != null) ? searchField.getText().trim() : "";
        grid.removeAll();
        
        List<BillProvider> providers;
        if (filter.isEmpty()) {
            providers = billDAO.getAllProviders();
        } else {
            providers = billDAO.searchProviders(filter);
        }

        for (BillProvider p : providers) {
            String emoji = getEmojiForIcon(p.getIconName());
            grid.add(createServiceCard(p.getName(), emoji, p.getCategory()));
        }

        grid.revalidate();
        grid.repaint();
    }

    private void filterServices() {
        loadData();
    }

    private String getEmojiForIcon(String iconName) {
        if (iconName == null) return "📄";
        return switch (iconName) {
            case "wifi_icon" -> "📡";
            case "water_icon" -> "💧";
            case "car_icon" -> "🚗";
            case "plane_icon" -> "✈️";
            case "highway_icon" -> "🛣️";
            case "study_icon" -> "🎓";
            default -> "📄";
        };
    }

    private JPanel createServiceCard(String name, String icon, String category) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(25, 20, 25, 20));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel nameLbl = new JLabel(name, SwingConstants.CENTER);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLbl.setForeground(TEXT_WHITE);

        JLabel catLbl = new JLabel(category, SwingConstants.CENTER);
        catLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        catLbl.setForeground(TEXT_GRAY);

        card.add(iconLbl, BorderLayout.NORTH);
        card.add(nameLbl, BorderLayout.CENTER);
        card.add(catLbl, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { showPaymentDialog(name, icon); }
            @Override
            public void mouseEntered(MouseEvent e) { card.setBackground(new Color(55, 55, 70)); }
            @Override
            public void mouseExited(MouseEvent e) { card.setBackground(CARD_BG); }
        });

        return card;
    }

    private void showPaymentDialog(String serviceName, String icon) {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CustomPaymentDialog dialog = new CustomPaymentDialog(parentFrame, serviceName, icon);
        dialog.setVisible(true);

        double amount = dialog.getAmount();
        if (amount > 0) {
            processPayment(serviceName, amount, icon);
        }
    }

    private void processPayment(String serviceName, double amount, String icon) {
        // ... (Ton code de SwingWorker reste identique, il est très bien)
        // Note: Assure-toi que refreshLinkedPanels() fonctionne bien pour mettre à jour le solde
        executePaymentTask(serviceName, amount, icon);
    }

    // Séparation pour la clarté
    private void executePaymentTask(String serviceName, double amount, String icon) {
        JDialog loader = createLoader();
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                Thread.sleep(1000);
                Account acc = accountService.getAccountByUserId(session.getId());
                if (acc != null && acc.getBalance() >= amount) {
                    return transactionService.processSimpleTransaction(
                        acc.getId(), "BILL_PAYMENT", amount, "HMITTY Pay: " + serviceName
                    );
                }
                return false;
            }
            @Override
            protected void done() {
                loader.dispose();
                try {
                    if (get()) {
                        NotificationService.showToast(BillsPanel.this, "✅ Payment Success", ACCENT_GREEN);
                        showReceipt(serviceName, amount, icon);
                        refreshLinkedPanels();
                    } else {
                        JOptionPane.showMessageDialog(BillsPanel.this, "Insufficient balance.", "HMITTY Denied", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        worker.execute();
        loader.setVisible(true);
    }

    private JDialog createLoader() {
        JDialog loader = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        loader.setUndecorated(true);
        loader.setSize(220, 80);
        loader.setLocationRelativeTo(this);
        loader.setShape(new RoundRectangle2D.Double(0, 0, 220, 80, 20, 20));
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD_BG);
        JLabel lbl = new JLabel("Processing...", SwingConstants.CENTER);
        lbl.setForeground(Color.WHITE);
        p.add(lbl);
        loader.add(p);
        return loader;
    }

    private void showReceipt(String serviceName, double amount, String icon) {
        // ... (Ton code showReceipt reste identique)
    }

    private void refreshLinkedPanels() {
        Container parent = getParent();
        if (parent != null) {
            for (Component c : parent.getComponents()) {
                if (c instanceof ClientPanel) ((ClientPanel) c).refreshData();
                if (c instanceof DashboardPanel) ((DashboardPanel) c).refreshStats();
            }
        }
    }

    // --- Inner Class Dialog ---
    private class CustomPaymentDialog extends JDialog {
        private double finalAmount = -1;
        private final JTextField amountField;

        public CustomPaymentDialog(Frame parent, String serviceName, String icon) {
            super(parent, true);
            setUndecorated(true);
            setSize(350, 260);
            setLocationRelativeTo(parent);
            setShape(new RoundRectangle2D.Double(0, 0, 350, 260, 25, 25));

            JPanel content = new JPanel(new BorderLayout(10, 10));
            content.setBackground(BG_DARK);
            content.setBorder(new EmptyBorder(20, 25, 20, 25));

            JLabel title = new JLabel(icon + " " + serviceName);
            title.setFont(new Font("Segoe UI", Font.BOLD, 18));
            title.setForeground(Color.WHITE);
            title.setHorizontalAlignment(SwingConstants.CENTER);

            amountField = new JTextField();
            amountField.setPreferredSize(new Dimension(200, 45));
            amountField.setBackground(new Color(35, 35, 45));
            amountField.setForeground(ACCENT_GREEN);
            amountField.setFont(new Font("Segoe UI", Font.BOLD, 20));
            amountField.setHorizontalAlignment(JTextField.CENTER);

            JButton payBtn = new JButton("Confirm Payment");
            payBtn.setBackground(ACCENT_GREEN);
            payBtn.setForeground(Color.WHITE);
            payBtn.addActionListener(e -> {
                try {
                    finalAmount = Double.parseDouble(amountField.getText());
                    dispose();
                } catch (Exception ex) { amountField.setBorder(BorderFactory.createLineBorder(Color.RED)); }
            });

            JButton cancelBtn = new JButton("Cancel");
            cancelBtn.addActionListener(e -> dispose());

            JPanel buttons = new JPanel(new GridLayout(2, 1, 5, 5));
            buttons.setOpaque(false);
            buttons.add(payBtn);
            buttons.add(cancelBtn);

            content.add(title, BorderLayout.NORTH);
            content.add(amountField, BorderLayout.CENTER);
            content.add(buttons, BorderLayout.SOUTH);
            add(content);
        }
        public double getAmount() { return finalAmount; }
    }
}