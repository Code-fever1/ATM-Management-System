package atm.model;

/**
 * Stores customer personal information.
 * Demonstrates: Encapsulation, Constructors
 */
public class User {

    private int id;
    private String fullName;
    private String cnic;
    private String phone;
    private String email;
    private String cardNumber;
    private String accountType;
    private double balance;

    public User(String fullName, String cnic, String phone, String email,
                String cardNumber, String accountType, double balance) {
        this.fullName = fullName;
        this.cnic = cnic;
        this.phone = phone;
        this.email = email;
        this.cardNumber = cardNumber;
        this.accountType = accountType;
        this.balance = balance;
    }

    public User(int id, String fullName, String cnic, String phone, String email,
                String cardNumber, String accountType, double balance) {
        this(fullName, cnic, phone, email, cardNumber, accountType, balance);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + fullName + "', card='" + cardNumber
                + "', type='" + accountType + "', balance=" + balance + "}";
    }
}
