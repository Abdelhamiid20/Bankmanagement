package bank.dao;

public class UserSession {
    private int id;            // L'ID du client dans la base de données
    private String username;
    private String role;       // "ADMIN" ou "CLIENT"

    public UserSession(int id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}