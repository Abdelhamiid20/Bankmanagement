package bank.service;

import bank.dao.AccountDAO;
import bank.dao.TransactionDAO;
import bank.model.Account;
import bank.model.Transaction;
import java.util.List;
import java.util.ArrayList;

public class TransactionService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public List<Transaction> getTransactionsByAccountId(int accountId) {
        try {
            return transactionDAO.getTransactionsByAccountId(accountId);
        } catch (Exception e) { // Utilisation de Exception si SQLException bloque
            System.err.println("Erreur récupération historique : " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Transaction> getAllTransactions() {
        return transactionDAO.getAllTransactions();
    }

   public boolean transferMoney(int fromAccountId, int toAccountId, double amount, String description) {
    if (amount <= 0 || fromAccountId == toAccountId) return false;

    try {
        Account fromAccount = accountDAO.getAccountById(fromAccountId);
        if (fromAccount == null || fromAccount.getBalance() < amount) {
            return false; 
        }

        boolean success = transactionDAO.transfer(fromAccountId, toAccountId, amount, description);

        if (success) {
            String transactionId = "TRX-" + System.currentTimeMillis(); 
            String fileName = "receipts/Receipt_" + transactionId + ".pdf"; // On stocke le nom
            
            // 1. GÉNÉRATION (Création physique sur le disque)
            PDFGenerator.generateTransferReceipt(
                String.valueOf(fromAccountId), 
                String.valueOf(toAccountId), 
                amount, 
                transactionId
            );
            
            // 2. AFFICHAGE (Ouverture automatique du PDF)
            // C'est cette ligne qu'il vous manquait !
            PDFGenerator.openFile(fileName); 
            
            System.out.println("Reçu généré et ouvert : " + fileName);
        }

        return success;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

    
    /**
     * CORRIGÉ : Utilise la nouvelle méthode atomique du DAO
     */
    public boolean processSimpleTransaction(int accountId, String type, double amount, String description) {
        if (amount <= 0 || accountId <= 0) return false;

        // Calcul du changement de solde (négatif pour retrait et factures)
        double balanceChange = amount;
        if (type.equalsIgnoreCase("WITHDRAWAL") || type.equalsIgnoreCase("BILL_PAYMENT")) {
            balanceChange = -amount;
            
            // Vérification du solde avant de lancer
            Account acc = accountDAO.getAccountById(accountId);
            if (acc == null || acc.getBalance() < amount) return false;
        }

        Transaction t = new Transaction();
        t.setAccountId(accountId);
        t.setType(type.toUpperCase());
        t.setAmount(amount);
        t.setDescription(description);
        
        // On utilise la méthode combinée (Update + Insert)
        return transactionDAO.addTransactionAndUpdateBalance(t, balanceChange);
    }

    public boolean deleteTransaction(int transactionId) {
        try {
            transactionDAO.deleteTransaction(transactionId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}