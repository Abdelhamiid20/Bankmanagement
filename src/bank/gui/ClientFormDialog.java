package bank.gui;

import bank.dao.UserDAO;
import bank.model.Client;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ClientFormDialog extends JDialog {

    private JTextField txtFirstName, txtLastName, txtEmail, txtPhone;
    private final UserDAO clientDAO;
    private Client existingClient = null; 
    private boolean succeeded = false;
    private int mouseX, mouseY;

    // --- COULEURS FIXES (Opaques pour éviter le clignotement) ---
    private final Color FIELD_BG = new Color(50, 50, 58); // Gris foncé opaque
    private final Color BORDER_COLOR = new Color(80, 80, 90);
    private final Color TITLE_COLOR = new Color(255, 255, 255);

    public ClientFormDialog(Frame parent, UserDAO dao, Client client) {
        super(parent, client == null ? "New Client" : "Edit Client", true);
        this.clientDAO = dao;
        this.existingClient = client;
        initUI();
    }

    private void initUI() {
        setSize(450, 600);
        setLocationRelativeTo(getOwner());
        setUndecorated(true); 
        setBackground(new Color(0, 0, 0, 0)); 

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 30, 35)); // Fond principal opaque
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Bordure optionnelle pour le design
                g2.setColor(new Color(60, 60, 70));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        MouseAdapter dragListener = new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - mouseX, e.getYOnScreen() - mouseY);
            }
        };
        mainPanel.addMouseListener(dragListener);
        mainPanel.addMouseMotionListener(dragListener);

        JLabel titleLabel = new JLabel(existingClient == null ? "Add New Client" : "Update Client Info");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Ajustement du GridLayout pour plus d'espace
        JPanel fieldsPanel = new JPanel(new GridLayout(8, 1, 0, 5));
        fieldsPanel.setOpaque(false);

        txtFirstName = createStyledField();
        txtLastName = createStyledField();
        txtEmail = createStyledField();
        txtPhone = createStyledField();

        fieldsPanel.add(createLabel("First Name (Letters only)"));
        fieldsPanel.add(txtFirstName);
        fieldsPanel.add(createLabel("Last Name (Letters only)"));
        fieldsPanel.add(txtLastName);
        fieldsPanel.add(createLabel("Email Address (@ and .com)"));
        fieldsPanel.add(txtEmail);
        fieldsPanel.add(createLabel("Phone Number (10 digits)"));
        fieldsPanel.add(txtPhone);

        if (existingClient != null) {
            txtFirstName.setText(existingClient.getFirstName());
            txtLastName.setText(existingClient.getLastName());
            txtEmail.setText(existingClient.getEmail());
            txtPhone.setText(existingClient.getPhone());
        }

        mainPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        btnPanel.setOpaque(false);

        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        styleDialogButton(btnSave, new Color(46, 204, 113)); 
        styleDialogButton(btnCancel, new Color(231, 76, 60)); 

        btnSave.addActionListener(e -> handleSave());
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void handleSave() {
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (!firstName.matches("[a-zA-ZÀ-ÿ\\s-]+") || !lastName.matches("[a-zA-ZÀ-ÿ\\s-]+")) {
            JOptionPane.showMessageDialog(this, "First and Last Name must contain only letters.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.endsWith(".com")) {
            JOptionPane.showMessageDialog(this, "Email must contain '@' and end with '.com'.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (existingClient == null) {
            Client nc = new Client();
            nc.setFirstName(firstName);
            nc.setLastName(lastName);
            nc.setEmail(email);
            nc.setPhone(phone);
            
            String generatedUsername = firstName.toLowerCase().replace(" ", "") + 
                                       (lastName.isEmpty() ? "" : "." + lastName.toLowerCase().replace(" ", ""));
            nc.setUsername(generatedUsername);
            
            if(clientDAO.addClient(nc)) { 
                succeeded = true;
                JOptionPane.showMessageDialog(this, "Client created!\nUsername: " + generatedUsername + "\nPassword: 1234");
            }
        } else {
            existingClient.setFirstName(firstName);
            existingClient.setLastName(lastName);
            existingClient.setEmail(email);
            existingClient.setPhone(phone);
            
            if(clientDAO.updateClient(existingClient)) {
                succeeded = true;
            }
        }
        
        if (succeeded) dispose();
        else JOptionPane.showMessageDialog(this, "Database error occurred.", "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * CORRIGÉ : Utilise des couleurs opaques pour supprimer le blanchiment à la saisie.
     */
    private JTextField createStyledField() {
        JTextField f = new JTextField();
        f.setOpaque(true); // Force l'opacité
        f.setBackground(FIELD_BG); // Couleur de fond solide
        f.setForeground(Color.WHITE); 
        f.setCaretColor(Color.WHITE); 
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Bordure fixe sans transparence
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Optionnel : change la bordure au focus sans toucher au Background
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(155, 89, 182), 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
        });
        
        return f;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(200, 200, 210));
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return l;
    }

    private void styleDialogButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(120, 40));
    }

    public boolean isSucceeded() { return succeeded; }
}