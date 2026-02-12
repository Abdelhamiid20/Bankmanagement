package bank.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBHelper {

    // Configuration MySQL - Centralisée ici
    private static final String URL = "jdbc:mysql://localhost:3306/bank_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = ""; 

    /**
     * Retourne une connexion à la base de données.
     * Utilisée par tous tes DAO.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * Teste la connexion et affiche une alerte graphique en cas d'échec.
     * Utile au lancement de l'application (dans Main.java).
     */
    public static boolean checkConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Erreur de connexion à MySQL.\n" +
                "1. Vérifiez que XAMPP/WAMP est lancé.\n" +
                "2. Vérifiez que la base 'bank_db' existe.\n\n" +
                "Détail : " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}