package bank.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class PaymentDialog extends JDialog {
    private double amount = -1;
    private final JTextField amountField;
    private final Color BG_DARK = new Color(24, 24, 28);
    private final Color CARD_BG = new Color(40, 40, 50);
    private final Color ACCENT_GREEN = new Color(46, 204, 113);

    public PaymentDialog(Frame parent, String serviceName) {
        super(parent, "Bill Payment", true);
        setUndecorated(true); // Enlever la barre de titre Windows
        setSize(350, 220);
        setLocationRelativeTo(parent);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BG_DARK);
        content.setBorder(BorderFactory.createLineBorder(ACCENT_GREEN, 1));
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel title = new JLabel("Pay " + serviceName);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        content.add(title, BorderLayout.NORTH);

        // Champ de saisie
        amountField = new JTextField();
        amountField.setBackground(CARD_BG);
        amountField.setForeground(Color.WHITE);
        amountField.setCaretColor(ACCENT_GREEN);
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        amountField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        centerPanel.setOpaque(false);
        JLabel hint = new JLabel("Enter amount (DH):");
        hint.setForeground(new Color(150, 150, 160));
        centerPanel.add(hint);
        centerPanel.add(amountField);
        content.add(centerPanel, BorderLayout.CENTER);

        // Boutons
        JPanel footer = new JPanel(new GridLayout(1, 2, 10, 0));
        footer.setOpaque(false);

        JButton cancelBtn = createStyledButton("Cancel", new Color(231, 76, 60));
        JButton confirmBtn = createStyledButton("Confirm", ACCENT_GREEN);

        cancelBtn.addActionListener(e -> dispose());
        confirmBtn.addActionListener(e -> {
            try {
                amount = Double.parseDouble(amountField.getText());
                dispose();
            } catch (NumberFormatException ex) {
                amountField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
            }
        });

        footer.add(cancelBtn);
        footer.add(confirmBtn);
        content.add(footer, BorderLayout.SOUTH);

        add(content);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public double getAmount() { return amount; }
}