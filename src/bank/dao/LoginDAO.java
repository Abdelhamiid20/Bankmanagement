package bank.dao;

import bank.util.DBHelper;
import java.sql.*;

public class LoginDAO {
    public UserSession authenticate(String user, String pass) {
        // CORRECTION : "FROM clients" devient "FROM users"
        String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, user);
            ps.setString(2, pass);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserSession(
                        rs.getInt("id"), 
                        rs.getString("username"), 
                        rs.getString("role")
                    );
                }
            }
        } catch (SQLException e) { 
            System.err.println("❌ Erreur LoginDAO : " + e.getMessage());
            e.printStackTrace(); 
        }
        return null;
    }

    // Petite classe interne pour stocker les infos de celui qui se connecte
    public static class UserSession {
        public int id;
        public String username;
        public String role;
        
        public UserSession(int id, String username, String role) {
            this.id = id; 
            this.username = username; 
            this.role = role;
        }
    }
}