package atm.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single transaction record.
 * Demonstrates: Encapsulation, Constructors, Method Overloading, Method Overriding
 */
public class Transaction {

    private int id;
    private String cardNumber;
    private String type;
    private double amount;
    private String description;
    private String timestamp;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(double amount) {
        this.amount = amount;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    public Transaction(String cardNumber, String type, double amount, String description) {
        this.cardNumber = cardNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    public Transaction(int id, String cardNumber, String type, double amount,
                       String description, String timestamp) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | PKR %.2f | %s",
                timestamp, cardNumber, type, amount, description);
    }
}
