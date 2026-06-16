package atm.model;

/**
 * Current account with overdraft facility and 2% annual interest.
 * Demonstrates: Inheritance, Polymorphism, Method Overriding
 */
public class CurrentAccount extends BankAccount {

    private static final double INTEREST_RATE = 0.02;
    private double overdraftLimit;

    public CurrentAccount(String cardNumber, String pin, double balance, double overdraftLimit) {
        super(cardNumber, pin, balance, "CURRENT");
        this.overdraftLimit = overdraftLimit;
    }

    public CurrentAccount(String cardNumber, String pin, double balance) {
        this(cardNumber, pin, balance, 10000.0);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) return false;
        if ((getBalance() + overdraftLimit) >= amount) {
            setBalance(getBalance() - amount);
            return true;
        }
        return false;
    }

    public double getOverdraftLimit() { return overdraftLimit; }
    public void setOverdraftLimit(double overdraftLimit) { this.overdraftLimit = overdraftLimit; }

    @Override
    public String toString() {
        return "CurrentAccount{cardNumber='" + getCardNumber() + "', balance=" + getBalance()
                + ", overdraftLimit=" + overdraftLimit + ", interest=" + calculateInterest() + "}";
    }
}
