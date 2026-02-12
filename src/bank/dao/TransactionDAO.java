package bank.dao;

import bank.model.Transaction;
import bank.util.DBHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    private static final String SQL_INSERT = "INSERT INTO transactions (account_id, type, amount, description, created_at) VALUES (?, ?, ?, ?, NOW())";

    public void addTransaction(Transaction t) throws SQLException {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, t.getAccountId());
            ps.setString(2, t.getType());
            ps.setDouble(3, t.getAmount());
            ps.setString(4, t.getDescription());
            ps.executeUpdate();
        }
    }

    /**
     * MIS À JOUR : Gère l'exception en interne pour éviter les erreurs de compilation dans la GUI
     */
    public List<Transaction> getTransactionsByAccountId(int accountId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getTransactionsByAccountId: " + e.getMessage());
        }
        return list;
    }

    public void deleteTransaction(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Transaction> getTransactionsByUserId(int userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.* FROM transactions t " +
                     "JOIN accounts a ON t.account_id = a.id " +
                     "WHERE a.user_id = ? " + 
                     "ORDER BY t.created_at DESC";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getTransactionsByUserId: " + e.getMessage());
        }
        return list;
    }

    public boolean transfer(int fromAccountId, int toAccountId, double amount, String description) {
        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false); 
            try {
                checkBalance(conn, fromAccountId, amount);
                updateBalance(conn, fromAccountId, -amount);
                insertLog(conn, fromAccountId, "TRANSFER_OUT", amount, "To Account #" + toAccountId + ": " + description);
                
                updateBalance(conn, toAccountId, amount);
                insertLog(conn, toAccountId, "TRANSFER_IN", amount, "From Account #" + fromAccountId + ": " + description);
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("❌ Transfert échoué (Rollback): " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void checkBalance(Connection conn, int accountId, double amount) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (rs.getDouble("balance") < amount) {
                        throw new SQLException("Solde insuffisant.");
                    }
                } else {
                    throw new SQLException("Compte introuvable.");
                }
            }
        }
    }

    private void updateBalance(Connection conn, int accountId, double amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, accountId);
            if (ps.executeUpdate() == 0) throw new SQLException("Erreur mise à jour solde.");
        }
    }

    private void insertLog(Connection conn, int accountId, String type, double amount, String desc) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, desc);
            ps.executeUpdate();
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setAccountId(rs.getInt("account_id"));
        t.setType(rs.getString("type"));
        t.setAmount(rs.getDouble("amount"));
        t.setDescription(rs.getString("description"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY created_at DESC";
        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addTransactionAndUpdateBalance(Transaction t, double balanceChange) {
        String updateSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false); 
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql);
                 PreparedStatement psInsert = conn.prepareStatement(SQL_INSERT)) {
                
                psUpdate.setDouble(1, balanceChange);
                psUpdate.setInt(2, t.getAccountId());
                if (psUpdate.executeUpdate() == 0) throw new SQLException("Compte introuvable.");

                psInsert.setInt(1, t.getAccountId());
                psInsert.setString(2, t.getType());
                psInsert.setDouble(3, t.getAmount());
                psInsert.setString(4, t.getDescription());
                psInsert.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("❌ Erreur transaction simple: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}