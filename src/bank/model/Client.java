package bank.model;

public class Client {
    private int id;
    private String username; 
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    // Constructeur vide (obligatoire pour le DAO)
    public Client() {}

    // Constructeur pour la création/ajout
    public Client(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }
    
    // Constructeur complet (utile pour les tests ou imports)
    public Client(int id, String username, String firstName, String lastName, String email, String phone) {
        this.id = id;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }

    // Méthode pratique pour l'affichage dans les tableaux de la GUI
   public String getFullName() {
    String f = (firstName != null) ? firstName.trim() : "";
    String l = (lastName != null) ? lastName.trim() : "";
    return (f + " " + l).trim();
}

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}