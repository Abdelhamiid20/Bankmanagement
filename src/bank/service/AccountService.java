package bank.service;

import bank.dao.AccountDAO;
import bank.dao.TransactionDAO;
import bank.model.Account;
import bank.model.Transaction;
import bank.util.DBHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class AccountService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    /**
     * Récupère tous les comptes (Vue ADMIN)
     */
    public List<Account> getAllAccounts() {
        return accountDAO.getAllAccounts();
    }

    /**
     * Récupère le compte principal d'un utilisateur (via son ID unique)
     */
    public Account getAccountByUserId(int userId) {
        return accountDAO.findByUserId(userId);
    }

    /**
     * Récupère la liste de tous les comptes d'un utilisateur (Vue multi-comptes)
     */
    public List<Account> getAccountsByUserId(int userId) {
        return accountDAO.getAccountsByUserId(userId);
    }

    /**
     * Recherche un compte par son numéro (Utile pour valider un virement)
     */
    public Account getAccountByNumber(String accountNumber) {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    /**
     * Ajoute un nouveau compte avec validations de base
     */
    public boolean addAccount(Account acc) {
        if (acc == null || acc.getAccountNumber() == null || acc.getAccountNumber().length() < 5) {
            return false;
        }
        if (acc.getBalance() < 0) return false;

        try {
            accountDAO.addAccount(acc);
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'ajout du compte : " + e.getMessage());
            return false;
        }
    }

    /**
     * Logique de transfert : Débit -> Crédit -> Création de 2 logs d'historique
     */
    public boolean transferMoney(int fromId, int toId, double amount, String description) {
        if (amount <= 0 || fromId == toId) return false;

        try {
            // 1. Vérification du solde du compte émetteur
            Account source = accountDAO.getAccountById(fromId);
            if (source == null || source.getBalance() < amount) {
                return false;
            }

            // 2. Mise à jour atomique des soldes (DAO)
            accountDAO.updateBalance(fromId, -amount);
            accountDAO.updateBalance(toId, amount);

            // 3. Création des entrées dans l'historique (Transaction logs)
            String finalDesc = (description == null || description.trim().isEmpty()) ? "Virement Bancaire" : description;

            // Log Sortie (Débit)
            Transaction out = new Transaction();
            out.setAccountId(fromId);
            out.setType("TRANSFER_OUT");
            out.setAmount(amount);
            out.setDescription(finalDesc + " vers Compte #" + toId);
            transactionDAO.addTransaction(out);

            // Log Entrée (Crédit)
            Transaction in = new Transaction();
            in.setAccountId(toId);
            in.setType("TRANSFER_IN");
            in.setAmount(amount);
            in.setDescription(finalDesc + " depuis Compte #" + fromId);
            transactionDAO.addTransaction(in);

            return true;
        } catch (SQLException e) {
            System.err.println("❌ Échec du transfert : " + e.getMessage());
            return false;
        }
    }

    /**
     * Surcharge simplifiée pour virement sans description
     */
    public boolean transferMoney(int fromId, int toId, double amount) {
        return transferMoney(fromId, toId, amount, null);
    }

    /**
     * Supprime un compte (Retourne true si réussi)
     */
    public boolean deleteAccount(int id) {
        try {
            accountDAO.deleteAccount(id);
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Impossible de supprimer le compte #" + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Mise à jour du code PIN de la carte
     */
    public boolean updateCardPin(int userId, String newPin) {
        Account acc = getAccountByUserId(userId);
        if (acc == null) return false;

        String sql = "UPDATE accounts SET pin = ? WHERE id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, newPin);
            ps.setInt(2, acc.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur mise à jour PIN : " + e.getMessage());
            return false;
        }
    }
}