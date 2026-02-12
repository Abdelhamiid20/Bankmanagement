package bank.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class BankCard extends JPanel {
    private String balance;
    private String accountNumber;
    private String ownerName;
    private Color startColor;
    private Color endColor;

    public BankCard(String balance, String accountNumber, String ownerName, Color start, Color end) {
        this.balance = balance;
        this.accountNumber = accountNumber;
        this.ownerName = ownerName.toUpperCase();
        this.startColor = start;
        this.endColor = end;
        
        setPreferredSize(new Dimension(320, 190));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- DESSIN DU CORPS DE LA CARTE (DÉGRADÉ) ---
        GradientPaint gp = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
        g2.setPaint(gp);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 25, 25));

        // --- AJOUT D'UN MOTIF SUBTIL (CERCOLES) ---
        g2.setColor(new Color(255, 255, 255, 20));
        g2.fillOval(getWidth() - 100, -20, 150, 150);

        // --- PUCE DORÉE ---
        g2.setColor(new Color(241, 196, 15, 180));
        g2.fillRoundRect(30, 40, 45, 35, 8, 8);
        g2.setColor(new Color(0, 0, 0, 40));
        g2.drawRoundRect(30, 40, 45, 35, 8, 8);

        // --- LOGO TYPE (CONTACTLESS) ---
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 18));
        g2.drawString(" \u2211 ", getWidth() - 40, 50); // Symbole simple

        // --- TEXTES ---
        // Numéro de compte (masqué)
        g2.setFont(new Font("Monospaced", Font.BOLD, 18));
        String maskedAcc = "**** **** **** " + (accountNumber.length() > 4 ? accountNumber.substring(accountNumber.length() - 4) : accountNumber);
        g2.drawString(maskedAcc, 30, 110);

        // Solde
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.drawString(balance + " DH", 30, 145);

        // Nom du propriétaire
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(new Color(255, 255, 255, 180));
        g2.drawString("CARD HOLDER", 30, 165);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString(ownerName, 30, 180);

        g2.dispose();
    }
}