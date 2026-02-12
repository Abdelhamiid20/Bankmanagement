package bank.service;

import bank.dao.UserDAO;
import bank.dao.UserSession;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private UserSession currentSession; 

    /**
     * Tente de connecter l'utilisateur et initialise la session
     */
    public boolean login(String username, String password) {
        // Validation basique pour éviter des requêtes inutiles à la DB
        if (username == null || password == null || username.trim().isEmpty()) {
            return false;
        }

        // Le DAO s'occupe de la requête SQL et nous renvoie une session si OK
        UserSession session = userDAO.validateAndGetSession(username.trim(), password);
        
        if (session != null) {
            this.currentSession = session;
            return true;
        }
        
        return false;
    }

    public UserSession getCurrentSession() {
        return currentSession;
    }

    public String getCurrentUsername() {
        return (currentSession != null) ? currentSession.getUsername() : null;
    }

    public void logout() {
        this.currentSession = null;
    }
}