package atm.model;

/**
 * Savings account with 5% annual interest.
 * Demonstrates: Inheritance, Polymorphism, Method Overriding
 */
public class SavingsAccount extends BankAccount {

    private static final double INTEREST_RATE = 0.05;

    public SavingsAccount(String cardNumber, String pin, double balance) {
        super(cardNumber, pin, balance, "SAVINGS");
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public String toString() {
        return "SavingsAccount{cardNumber='" + getCardNumber() + "', balance=" + getBalance()
                + ", interest=" + calculateInterest() + "}";
    }
}
