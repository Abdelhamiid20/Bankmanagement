package bank.service;

import javax.swing.*;
import java.awt.*;

public class NotificationService {
    public static void showToast(JPanel parent, String message, Color bgColor) {
        JWindow window = new JWindow();
        window.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(label);
        
        window.add(panel);
        window.pack();
        
        // Positionnement en bas à droite du parent
        Point loc = parent.getLocationOnScreen();
        window.setLocation(loc.x + parent.getWidth() - window.getWidth() - 20, 
                          loc.y + parent.getHeight() - window.getHeight() - 20);
        
        window.setVisible(true);

        // Timer pour faire disparaître la notification après 3 secondes
        new Timer(3000, e -> {
            window.dispose();
        }).start();
    }
}