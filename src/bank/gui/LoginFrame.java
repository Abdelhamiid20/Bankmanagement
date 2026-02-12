package bank.gui;

import bank.dao.UserDAO;
import bank.dao.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private String selectedRole = "CLIENT"; // Par défaut
    private JButton clientToggle, adminToggle;
    private JButton loginBtn;
    private UserDAO userDAO = new UserDAO();
    private Point mouseClickPoint;

    // --- PALETTE DE COULEURS ---
    private final Color BG_DARK = new Color(24, 24, 28);
    private final Color ACCENT_PURPLE = new Color(155, 89, 182);
    private final Color TEXT_COLOR = Color.WHITE;
    private final Color SUBTITLE_COLOR = new Color(180, 180, 180);

    public LoginFrame() {
        setUndecorated(true);
        setSize(450, 680); // Légèrement plus grand pour les boutons
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 450, 680, 40, 40));
        setBackground(new Color(0, 0, 0, 0));

        initUI();
        makeDraggable();
        
        userField.requestFocusInWindow();
    }

    private void initUI() {
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_DARK, 0, getHeight(), new Color(35, 35, 45));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2d.dispose();
            }
        };
        backgroundPanel.setLayout(null);
        backgroundPanel.setOpaque(false);

        // Bouton Quitter
        JLabel exitBtn = new JLabel("✕", SwingConstants.CENTER);
        exitBtn.setBounds(400, 20, 30, 30);
        exitBtn.setFont(new Font("Arial", Font.BOLD, 18));
        exitBtn.setForeground(new Color(255, 255, 255, 120));
        exitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { System.exit(0); }
        });
        backgroundPanel.add(exitBtn);

        // Titres
        JLabel title = new JLabel("HMITTY BANK");
        title.setBounds(0, 50, 450, 40);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(TEXT_COLOR);
        backgroundPanel.add(title);

        // Avatar
        JLabel avatar = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(155, 89, 182, 30));
                g2.fill(new Ellipse2D.Double(0, 0, 90, 90));
                g2.setColor(ACCENT_PURPLE);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(32, 20, 26, 26); 
                g2.drawArc(15, 50, 60, 40, 0, 180); 
                g2.dispose();
            }
        };
        avatar.setBounds(180, 120, 90, 90);
        backgroundPanel.add(avatar);

        int fieldWidth = 320;
        int xCenter = (450 - fieldWidth) / 2;

        // --- CHAMPS DE TEXTE (CORRIGÉS) ---
        addLabel(backgroundPanel, "👤 USERNAME", xCenter, 230);
        userField = createField(xCenter, 255, fieldWidth, false);
        backgroundPanel.add(userField);

        addLabel(backgroundPanel, "🔒 PASSWORD", xCenter, 315);
        passField = (JPasswordField) createField(xCenter, 340, fieldWidth, true);
        backgroundPanel.add(passField);

        // --- SÉLECTEUR DE RÔLE (BOUTONS CÔTE À CÔTE) ---
        addLabel(backgroundPanel, "🛡️ LOGIN AS", xCenter, 410);
        
        clientToggle = createToggleButton("CLIENT", xCenter, 435, fieldWidth/2 - 5, true);
        adminToggle = createToggleButton("ADMIN", xCenter + fieldWidth/2 + 5, 435, fieldWidth/2 - 5, false);
        
        clientToggle.addActionListener(e -> updateRoleSelector(true));
        adminToggle.addActionListener(e -> updateRoleSelector(false));

        backgroundPanel.add(clientToggle);
        backgroundPanel.add(adminToggle);

        // --- BOUTON LOGIN ---
        loginBtn = new JButton("ACCESS SYSTEM") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_PURPLE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(TEXT_COLOR);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent())/2 - 2);
                g2.dispose();
            }
        };
        loginBtn.setBounds(xCenter, 550, fieldWidth, 50);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> handleLogin());
        backgroundPanel.add(loginBtn);

        setContentPane(backgroundPanel);
        this.getRootPane().setDefaultButton(loginBtn);
    }

    private JTextField createField(int x, int y, int w, boolean isPass) {
        JTextField f = isPass ? new JPasswordField() : new JTextField();
        f.setBounds(x, y, w, 40);
        f.setOpaque(false); // Indispensable pour éviter le bug des lettres
        f.setForeground(TEXT_COLOR);
        f.setCaretColor(ACCENT_PURPLE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 80)),
            new EmptyBorder(0, 5, 0, 5)
        ));
        return f;
    }

    private JButton createToggleButton(String text, int x, int y, int w, boolean isActive) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = selectedRole.equals(getText());
                g2.setColor(active ? ACCENT_PURPLE : new Color(255, 255, 255, 15));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(TEXT_COLOR);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent())/2 - 2);
                g2.dispose();
            }
        };
        btn.setBounds(x, y, w, 35);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void updateRoleSelector(boolean isClient) {
        selectedRole = isClient ? "CLIENT" : "ADMIN";
        clientToggle.repaint();
        adminToggle.repaint();
    }

    private void addLabel(JPanel panel, String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(SUBTITLE_COLOR);
        lbl.setFont(new Font("Segoe UI Symbol", Font.BOLD, 11));
        lbl.setBounds(x, y, 200, 20);
        panel.add(lbl);
    }

    private void handleLogin() {
        String user = userField.getText();
        String pass = new String(passField.getPassword());
        UserSession session = userDAO.authenticate(user, pass);
        
        if (session != null && session.getRole().equalsIgnoreCase(selectedRole)) {
            new MainFrame(session).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Accès refusé pour le rôle " + selectedRole);
        }
    }

    private void makeDraggable() {
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseClickPoint = e.getPoint(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point curr = e.getLocationOnScreen();
                setLocation(curr.x - mouseClickPoint.x, curr.y - mouseClickPoint.y);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}