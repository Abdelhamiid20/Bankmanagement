package bank.dao;

import bank.util.DBHelper;
import bank.model.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public UserSession authenticate(String username, String password) {
        String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserSession(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Login Error: " + e.getMessage());
        }
        return null;
    }

    public UserSession validateAndGetSession(String username, String password) {
        String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserSession(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la validation de session : " + e.getMessage());
        }
        return null;
    }

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        // On sélectionne les noms séparés ET le full_name au cas où
        String sql = "SELECT id, username, email, phone, first_name, last_name FROM users WHERE role = 'CLIENT'";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getAllClients: " + e.getMessage());
        }
        return clients;
    }

    public Client getClientById(int id) {
        String sql = "SELECT id, username, email, phone, first_name, last_name FROM users WHERE id = ? AND role = 'CLIENT'";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getClientById: " + e.getMessage());
        }
        return null;
    }

    public boolean addClient(Client c) {
    // 1. Ajout de "phone" dans la requête SQL (6 colonnes maintenant)
    String sqlUser = "INSERT INTO users (username, password, first_name, last_name, email, phone, role) VALUES (?, ?, ?, ?, ?, ?, 'CLIENT')";
    
    try (Connection conn = DBHelper.getConnection()) {
        conn.setAutoCommit(false);
        try (PreparedStatement pstmt = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, c.getUsername());
            pstmt.setString(2, "1234");
            pstmt.setString(3, c.getFirstName());
            pstmt.setString(4, c.getLastName());
            pstmt.setString(5, c.getEmail());
            // 2. AJOUT CRUCIAL : On envoie le numéro de téléphone ici (index 6)
            pstmt.setString(6, c.getPhone()); 
            
            if (pstmt.executeUpdate() > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        createDefaultAccount(conn, generatedKeys.getInt(1));
                        conn.commit();
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            conn.rollback();
            e.printStackTrace();
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void createDefaultAccount(Connection conn, int userId) throws SQLException {
        String sqlAccount = "INSERT INTO accounts (user_id, balance, account_number) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sqlAccount)) {
            pstmt.setInt(1, userId);
            pstmt.setDouble(2, 0.0);
            pstmt.setString(3, "RIB-" + System.currentTimeMillis());
            pstmt.executeUpdate();
        }
    }
    public boolean updateClient(Client client) {
    String sql = "UPDATE users SET first_name = ?, last_name = ?, email = ?, phone = ? WHERE id = ? AND role = 'CLIENT'";
    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, client.getFirstName());
        ps.setString(2, client.getLastName());
        ps.setString(3, client.getEmail());
        ps.setString(4, client.getPhone());
        ps.setInt(5, client.getId());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("❌ Erreur updateClient : " + e.getMessage());
        return false;
    }
}

    public boolean deleteClient(int userId) {
        String sql = "DELETE FROM users WHERE id = ? AND role = 'CLIENT'";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression : " + e.getMessage());
            return false;
        }
    }

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setUsername(rs.getString("username"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        
        // On essaie d'abord de lire first_name/last_name (Nouvelle structure)
        String fname = rs.getString("first_name");
        String lname = rs.getString("last_name");
        
        if (fname != null) {
            c.setFirstName(fname);
            c.setLastName(lname != null ? lname : "");
        } else {
            // Sinon on garde ta logique de secours (Ancienne structure)
            c.setFirstName("User");
            c.setLastName(String.valueOf(c.getId()));
        }
        return c;
    }
}