package bank.gui;

import bank.dao.UserDAO;
import bank.dao.UserSession;
import bank.model.Account;
import bank.model.Client;
import bank.service.AccountService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class AccountFormDialog extends JDialog {

    private JComboBox<Object> comboClients; 
    private JComboBox<String> comboType;
    private JTextField txtBalance;
    private final AccountService accountService;
    private final UserDAO clientDAO;
    private final UserSession session;
    private final boolean isClientOnly;
    private boolean succeeded = false;

    // --- DESIGN SYSTEM (Opaque) ---
    private final Color FIELD_BG = new Color(50, 50, 58); // Gris foncé opaque
    private final Color BORDER_COLOR = new Color(80, 80, 90);

    public AccountFormDialog(Frame parent, AccountService accountService, UserSession session) {
        super(parent, "Open New Account", true);
        this.accountService = accountService;
        this.session = session;
        this.clientDAO = new UserDAO();
        this.isClientOnly = !session.getRole().equalsIgnoreCase("ADMIN");

        initUI();
    }

    private void initUI() {
        setSize(450, 520);
        setLocationRelativeTo(getOwner());
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 30, 35)); // Opaque pour la stabilité
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("New Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(6, 1, 0, 8));
        fieldsPanel.setOpaque(false);

        // 1. Sélection du Client
        fieldsPanel.add(createLabel("Account Owner"));
        comboClients = new JComboBox<>();
        styleComboBox(comboClients);
        
        if (isClientOnly) {
            String clientInfo = session.getUsername() + " (ID: " + session.getId() + ")";
            comboClients.addItem(clientInfo);
            comboClients.setEnabled(false); 
        } else {
            loadAllClients(); 
        }
        fieldsPanel.add(comboClients);

        // 2. Type de Compte
        fieldsPanel.add(createLabel("Account Type"));
        comboType = new JComboBox<>(new String[]{"Checking", "Savings", "Business"});
        styleComboBox(comboType);
        fieldsPanel.add(comboType);

        // 3. Solde Initial (Correction du blanchiment ici)
        fieldsPanel.add(createLabel("Initial Balance (DH)"));
        txtBalance = createStyledField();
        txtBalance.setText("0.0");
        fieldsPanel.add(txtBalance);

        mainPanel.add(fieldsPanel, BorderLayout.CENTER);

        // --- BOUTONS ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        btnPanel.setOpaque(false);

        JButton btnSave = new DashboardPanel.RoundedButton("Create Account", new Color(46, 204, 113));
        JButton btnCancel = new DashboardPanel.RoundedButton("Cancel", new Color(60, 60, 70));

        btnSave.setForeground(Color.WHITE);
        btnCancel.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(150, 40));
        btnCancel.setPreferredSize(new Dimension(100, 40));

        btnSave.addActionListener(e -> handleSave());
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadAllClients() {
        List<Client> clients = clientDAO.getAllClients();
        for (Client c : clients) {
            comboClients.addItem(c);
        }
        comboClients.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Client c) {
                    setText(c.getFirstName() + " " + c.getLastName() + " (ID: " + c.getId() + ")");
                }
                if (isSelected) {
                    setBackground(new Color(155, 89, 182)); // Violet HMITTY
                } else {
                    setBackground(FIELD_BG);
                }
                setForeground(Color.WHITE);
                return this;
            }
        });
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setOpaque(true);
        combo.setBackground(FIELD_BG);
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        UIManager.put("ComboBox.disabledForeground", Color.GRAY);
    }

    /**
     * CORRIGÉ : Utilise des couleurs opaques pour supprimer le blanchiment à la saisie.
     */
    private JTextField createStyledField() {
        JTextField field = new JTextField();
        field.setOpaque(true); // Fond solide indispensable
        field.setBackground(FIELD_BG);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Bordure active au clic
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(155, 89, 182), 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
        });
        
        return field;
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(200, 200, 200));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }

    private void handleSave() {
        int targetClientId;

        if (isClientOnly) {
            targetClientId = session.getId();
        } else {
            Object selected = comboClients.getSelectedItem();
            if (!(selected instanceof Client)) return;
            targetClientId = ((Client) selected).getId();
        }

        try {
            double balance = Double.parseDouble(txtBalance.getText());
            String type = (String) comboType.getSelectedItem();
            String accNum = "ACC" + (int)(Math.random() * 900000 + 100000);

            Account newAcc = new Account(targetClientId, accNum, balance, type);
            accountService.addAccount(newAcc);
            
            succeeded = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid balance.");
        }
    }

    public boolean isSucceeded() { return succeeded; }
}