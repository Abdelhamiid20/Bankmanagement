package bank;

import bank.gui.LoginFrame;
import bank.util.DBHelper; // Importation corrigée
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // 1. On vérifie d'abord si la connexion à la base de données fonctionne via DBHelper
        // Cela évite que l'application reste bloquée sans rien dire à l'utilisateur
        if (DBHelper.checkConnection()) {
            
            // 2. Si la connexion est établie, on lance l'interface de connexion
            SwingUtilities.invokeLater(() -> {
                new LoginFrame();
            });
            
        } else {
            // 3. Si la connexion échoue, le message d'erreur est géré par DBHelper.checkConnection()
            // On ferme proprement l'application
            System.err.println("Database inaccessible. Application closing...");
            System.exit(1); 
        }
    }
}