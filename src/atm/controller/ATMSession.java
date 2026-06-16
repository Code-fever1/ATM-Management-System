package atm.controller;

/**
 * Holds the state of the currently authenticated session.
 * Demonstrates: Encapsulation, Classes & Objects
 */
public class ATMSession {

    private static ATMSession instance;

    private String cardNumber;
    private String fullName;
    private String accountType;
    private String role;
    private boolean loggedIn;

    private ATMSession() {
        loggedIn = false;
    }

    public static ATMSession getInstance() {
        if (instance == null) instance = new ATMSession();
        return instance;
    }

    public void startSession(String cardNumber, String fullName, String accountType, String role) {
        this.cardNumber = cardNumber;
        this.fullName = fullName;
        this.accountType = accountType;
        this.role = role;
        this.loggedIn = true;
    }

    public void endSession() {
        this.cardNumber = null;
        this.fullName = null;
        this.accountType = null;
        this.role = null;
        this.loggedIn = false;
    }

    public boolean isLoggedIn() { return loggedIn; }
    public String getCardNumber() { return cardNumber; }
    public String getFullName() { return fullName; }
    public String getAccountType() { return accountType; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
}
