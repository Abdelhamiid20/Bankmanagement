package bank.service;

import bank.model.Account;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.awt.Desktop;

public class ReceiptService {

    /**
     * Génère un reçu textuel et l'ouvre automatiquement
     */
    public static void generateReceipt(Account from, Account to, double amount) {
        // Nom du fichier unique avec le timestamp
        String fileName = "Recu_Transfert_" + System.currentTimeMillis() + ".txt";
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        try {
            File file = new File(fileName);
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("==========================================");
                writer.println("              DIGITAL BANK          ");
                writer.println("          RECU DE VIREMENT SECURISE       ");
                writer.println("==========================================");
                writer.println("Date :             " + dtf.format(LocalDateTime.now()));
                writer.println("Référence TXN :    TXN-" + System.nanoTime());
                writer.println("------------------------------------------");
                writer.println("COMPTE SOURCE :    " + from.getAccountNumber());
                writer.println("COMPTE DESTINATAIRE : " + to.getAccountNumber());
                writer.println("------------------------------------------");
                writer.println("MONTANT :          " + String.format("%.2f", amount) + " DH");
                writer.println("DEVISE :           MAD (Dirham Marocain)");
                writer.println("------------------------------------------");
                writer.println("STATUT :           CONFIRME / REUSSI");
                writer.println("==========================================");
                writer.println("   Merci d'avoir utilisé nos services !   ");
                writer.println("==========================================");
            }

            // Ouvre le fichier automatiquement avec le bloc-notes ou l'éditeur par défaut
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }

        } catch (Exception e) {
            System.err.println("Erreur lors de la création du reçu : " + e.getMessage());
            e.printStackTrace();
        }
    }
}