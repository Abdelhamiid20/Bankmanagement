package bank.util;

public class AppConfig {
    public static String formatCurrency(double amount) {
        return String.format("%.2f DH", amount);
    }
}