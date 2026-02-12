package bank.dao;

import bank.model.Account;
import bank.util.DBHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    /**
     * Récupère TOUS les comptes de la banque (Vue Admin)
     */
    public List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts";
        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToAccount(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getAllAccounts: " + e.getMessage());
        }
        return list;
    }

    /**
     * Récupère un compte par son ID technique
     */
    public Account getAccountById(int id) {
        String sql = "SELECT * FROM accounts WHERE id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToAccount(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getAccountById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Récupère le premier compte trouvé pour un utilisateur
     */
    public Account findByUserId(int userId) {
        // Changement : client_id -> user_id
        String sql = "SELECT * FROM accounts WHERE user_id = ? LIMIT 1";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToAccount(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByUserId: " + e.getMessage());
        }
        return null;
    }

    public double getBalanceByUserId(int userId) {
        // Changement : client_id -> user_id
        String sql = "SELECT SUM(balance) FROM accounts WHERE user_id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getBalanceByUserId: " + e.getMessage());
        }
        return 0.0;
    }

    public List<Account> getAccountsByUserId(int userId) {
        List<Account> list = new ArrayList<>();
        // Changement : client_id -> user_id
        String sql = "SELECT * FROM accounts WHERE user_id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAccount(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getAccountsByUserId: " + e.getMessage());
        }
        return list;
    }

    public Account findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = DBHelper.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapResultSetToAccount(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByAccountNumber: " + e.getMessage());
        }
        return null; 
    }

    public boolean updateBalance(int accountId, double amount) {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, amount);
            stmt.setInt(2, accountId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur updateBalance: " + e.getMessage());
            return false;
        }
    }

    public boolean addAccount(Account acc) throws SQLException {
        // Changement : client_id -> user_id
        String sql = "INSERT INTO accounts (user_id, account_number, balance, account_type) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, acc.getClientId());
            stmt.setString(2, acc.getAccountNumber());
            stmt.setDouble(3, acc.getBalance());
            stmt.setString(4, acc.getAccountType());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteAccount(int id) throws SQLException {
        String sql = "DELETE FROM accounts WHERE id=?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public double getTotalBalance() {
        String sql = "SELECT SUM(balance) FROM accounts";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getAccountCount() {
        String sql = "SELECT COUNT(*) FROM accounts";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        // Changement crucial : on lit rs.getInt("user_id") au lieu de "client_id"
        Account acc = new Account(
                rs.getInt("user_id"),
                rs.getString("account_number"),
                rs.getDouble("balance"),
                rs.getString("account_type")
        );
        acc.setId(rs.getInt("id"));
        return acc;
    }
}