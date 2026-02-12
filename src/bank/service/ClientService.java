package bank.service;

import bank.dao.UserDAO;
import bank.model.Client;
import java.util.List;
import javax.swing.JOptionPane;

public class ClientService {
    private final UserDAO userDAO;

    public ClientService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Récupère la liste de tous les clients
     */
    public List<Client> listAllClients() {
        return userDAO.getAllClients();
    }

    /**
     * Enregistre un nouveau client avec vérifications d'unicité
     */
    public boolean registerClient(Client client) {
        // 1. Validations de base
        if (client == null || client.getUsername() == null) return false;

        // 2. Vérification si le Username existe déjà pour éviter les doublons
        if (isUsernameTaken(client.getUsername())) {
            JOptionPane.showMessageDialog(null, "Error: Username '" + client.getUsername() + "' is already taken!", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // 3. Appel au DAO (Un seul paramètre, erreur ligne 30 corrigée)
        return userDAO.addClient(client); 
    }

    /**
     * Vérifie si un username existe déjà dans la liste des clients
     */
    private boolean isUsernameTaken(String username) {
        List<Client> existingClients = userDAO.getAllClients();
        for (Client c : existingClients) {
            if (c.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Met à jour les informations d'un client
     */
    public boolean updateClient(Client client) {
        if (client == null || client.getEmail() == null || !client.getEmail().contains("@")) {
            return false;
        }
        return userDAO.updateClient(client);
    }

    /**
     * Supprime un client par son ID
     */
    public boolean removeClient(int id) {
        return userDAO.deleteClient(id);
    }

    /**
     * Supprime plusieurs clients d'un coup (Multi-sélection)
     */
    public int removeMultipleClients(int[] ids) {
        int deletedCount = 0;
        for (int id : ids) {
            if (userDAO.deleteClient(id)) {
                deletedCount++;
            }
        }
        return deletedCount;
    }

    /**
     * Récupère un client spécifique par son ID
     */
    public Client getClient(int id) {
        return userDAO.getClientById(id);
    }
}