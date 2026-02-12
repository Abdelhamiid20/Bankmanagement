package bank.model;

/**
 * Modèle représentant un fournisseur de services (IAM, Lydec, etc.)
 * stocké en base de données.
 */
public class BillProvider {
    private int id;
    private String name;
    private String category;
    private String iconName;
    private String description;

    // Constructeur vide (nécessaire pour certaines manipulations)
    public BillProvider() {}

    // Constructeur complet
    public BillProvider(int id, String name, String category, String iconName, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.iconName = iconName;
        this.description = description;
    }

    // --- GETTERS ET SETTERS ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}