package atm.model;

/**
 * Abstract base class for all bank account types.
 * Demonstrates: Abstraction, Encapsulation, Inheritance
 */
public abstract class BankAccount {

    private String cardNumber;
    private String pin;
    private double balance;
    private String accountType;
    private boolean active;

    public BankAccount(String cardNumber, String pin, double balance, String accountType) {
        this.cardNumber = cardNumber;
        this.pin = pin;
        this.balance = balance;
        this.accountType = accountType;
        this.active = true;
    }

    public abstract double calculateInterest();

    public boolean validatePin(String inputPin) {
        return this.pin != null && this.pin.equals(inputPin);
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        return true;
    }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "BankAccount{cardNumber='" + cardNumber + "', accountType='" + accountType + "', balance=" + balance + "}";
    }
}
