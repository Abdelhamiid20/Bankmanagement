package bank.dao;

import bank.model.BillProvider;
import bank.util.DBHelper; 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    /**
     * Récupère la liste de tous les fournisseurs de services
     */
    public List<BillProvider> getAllProviders() {
        List<BillProvider> providers = new ArrayList<>();
        String query = "SELECT * FROM bill_providers ORDER BY id DESC";

        try (Connection conn = DBHelper.getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                providers.add(mapResultSetToProvider(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur (getAllProviders) : " + e.getMessage());
            e.printStackTrace();
        }
        return providers;
    }

    /**
     * Recherche des fournisseurs par nom (pour la barre de recherche client)
     */
    public List<BillProvider> searchProviders(String keyword) {
        List<BillProvider> providers = new ArrayList<>();
        String query = "SELECT * FROM bill_providers WHERE name LIKE ? OR category LIKE ?";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                providers.add(mapResultSetToProvider(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur (searchProviders) : " + e.getMessage());
        }
        return providers;
    }

    /**
     * AJOUT (ADMIN) : Insère un nouveau fournisseur de factures
     */
    public boolean addProvider(BillProvider p) {
        String query = "INSERT INTO bill_providers (name, category, icon_name, description) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, p.getName());
            pstmt.setString(2, p.getCategory());
            pstmt.setString(3, p.getIconName());
            pstmt.setString(4, p.getDescription());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * MISE À JOUR (ADMIN) : Modifie un fournisseur existant
     */
    public boolean updateProvider(BillProvider p) {
        String query = "UPDATE bill_providers SET name = ?, category = ?, icon_name = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, p.getName());
            pstmt.setString(2, p.getCategory());
            pstmt.setString(3, p.getIconName());
            pstmt.setString(4, p.getDescription());
            pstmt.setInt(5, p.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur (updateProvider) : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * SUPPRESSION (ADMIN) : Supprime un fournisseur par son ID
     */
    public boolean deleteProvider(int id) {
        String query = "DELETE FROM bill_providers WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper interne pour éviter la répétition de code (DRY)
     */
    private BillProvider mapResultSetToProvider(ResultSet rs) throws SQLException {
        return new BillProvider(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("icon_name"),
            rs.getString("description")
        );
    }
    /**
     * RÉCUPÉRATION (ADMIN) : Utilisée par AdminBillsManager.loadData()
     * Récupère toutes les factures du système avec le nom de l'utilisateur
     */
    public List<Object[]> getAllBillsWithUserNames() {
        List<Object[]> data = new ArrayList<>();
        String query = "SELECT b.id, u.username, b.amount, b.status, b.due_date " +
                       "FROM bills b JOIN users u ON b.user_id = u.id ORDER BY b.due_date DESC";

        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                data.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getDouble("amount"),
                    rs.getString("status"),
                    rs.getDate("due_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    /**
     * RÉCUPÉRATION (CLIENT) : Utilisée par BillsPanel.loadData()
     * Récupère les factures impayées d'un utilisateur spécifique
     */
    public List<Object[]> getBillsByUserId(int userId) {
        List<Object[]> data = new ArrayList<>();
        String query = "SELECT service_name, amount, due_date, status FROM bills WHERE user_id = ?";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                data.add(new Object[]{
                    rs.getString("service_name"),
                    rs.getDouble("amount"),
                    rs.getDate("due_date"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }
}