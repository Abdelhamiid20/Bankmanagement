package bank.model;

public class Account {
    private int id;
    private int clientId;
    private String accountNumber;
    private double balance;
    private String accountType; // "Courant", "Epargne", etc.

    public Account() {}

    public Account(int clientId, String accountNumber, double balance, String accountType) {
        this.clientId = clientId;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.accountType = accountType;
    }
    // Dans bank.model.Account.java


    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
}