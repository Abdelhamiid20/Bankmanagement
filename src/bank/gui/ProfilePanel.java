package bank.gui;

import bank.dao.UserDAO;
import bank.dao.UserSession;
import bank.service.AccountService;
import bank.service.NotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ProfilePanel extends JPanel {

    private final UserSession session;
    private final AccountService accountService = new AccountService();
    private final UserDAO userDAO = new UserDAO(); // Ajouté pour le mot de passe

    private final Color GLASS_BG = new Color(255, 255, 255, 15);
    private final Color ACCENT_PURPLE = new Color(155, 89, 182);
    private final Color TEXT_WHITE = Color.WHITE;

    public ProfilePanel(UserSession session) {
        this.session = session;
        setOpaque(false);
        setLayout(new BorderLayout(0, 30));
        setBorder(new EmptyBorder(40, 50, 40, 50));

        initUI();
    }

    private void initUI() {
        JLabel titleLabel = new JLabel("MY HMITTY PROFILE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(ACCENT_PURPLE);
        add(titleLabel, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new GridLayout(1, 2, 40, 0));
        mainContent.setOpaque(false);

        mainContent.add(createPersonalInfoCard());
        mainContent.add(createSecurityCard());

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createPersonalInfoCard() {
        JPanel card = createGlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel sectionTitle = new JLabel("Personal Information");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_WHITE);

        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        card.add(createInfoRow("Username:", session.getUsername()));
        card.add(createInfoRow("Role:", session.getRole()));
        
        String accountType = "HMITTY Standard";
        try {
            if (accountService.getAccountByUserId(session.getId()) != null) {
                accountType = accountService.getAccountByUserId(session.getId()).getAccountType();
            }
        } catch (Exception e) { /* Fallback */ }

        card.add(createInfoRow("Plan Type:", accountType));
        card.add(createInfoRow("Account Status:", "ACTIVE"));

        return card;
    }

    private JPanel createSecurityCard() {
        JPanel card = createGlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel sectionTitle = new JLabel("Security & PIN");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_WHITE);
        
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // --- ACTION UPDATE PIN ---
        JButton btnChangePin = createActionButton("Update Card PIN", "🔐");
        btnChangePin.addActionListener(e -> {
            String newPin = JOptionPane.showInputDialog(this, "Enter new 4-digit PIN:");
            if (newPin != null && newPin.matches("\\d{4}")) {
                if (accountService.updateCardPin(session.getId(), newPin)) {
                    NotificationService.showToast(this, "PIN Updated Successfully!", new Color(46, 204, 113));
                } else {
                    JOptionPane.showMessageDialog(this, "Error: Could not update PIN.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if (newPin != null) {
                JOptionPane.showMessageDialog(this, "PIN must be exactly 4 digits.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        });

        // --- ACTION CHANGE PASSWORD ---
        JButton btnChangePass = createActionButton("Change Password", "🔑");
        btnChangePass.addActionListener(e -> {
            JPasswordField pf = new JPasswordField();
            int okCxl = JOptionPane.showConfirmDialog(this, pf, "Enter New Password:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (okCxl == JOptionPane.OK_OPTION) {
                String newPass = new String(pf.getPassword());
                if (newPass.length() >= 4) {
                    if (userDAO.updatePassword(session.getId(), newPass)) {
                        NotificationService.showToast(this, "Password Changed Successfully!", new Color(46, 204, 113));
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.", "Security", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        card.add(btnChangePin);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(btnChangePass);

        return card;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
        JLabel lblLabel = new JLabel(label);
        lblLabel.setForeground(new Color(200, 200, 200));
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(TEXT_WHITE);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        row.add(lblLabel, BorderLayout.WEST);
        row.add(lblValue, BorderLayout.EAST);
        return row;
    }

    private JButton createActionButton(String text, String icon) {
        JButton btn = new JButton(icon + "  " + text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setBackground(new Color(255, 255, 255, 30));
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 50)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return btn;
    }

    private JPanel createGlassCard() {
        return new JPanel() {
            { setOpaque(false); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(GLASS_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
                g2.dispose();
            }
        };
    }
}