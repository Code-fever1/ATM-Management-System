package atm.controller;

import atm.db.DatabaseConnection;
import atm.model.Transaction;
import atm.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Logic for admin-level operations: account management and reporting.
 * Demonstrates: Classes & Objects, Encapsulation, Exception Handling
 */
public class AdminController {

    private final DatabaseConnection db;

    public AdminController() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean addAccount(User user, String pin) throws SQLException {
        if (user.getCardNumber() == null || user.getCardNumber().isBlank())
            throw new IllegalArgumentException("Card number is required.");
        if (!user.getCardNumber().matches("\\d{10}"))
            throw new IllegalArgumentException("Card number must be 10 digits.");
        if (pin == null || !pin.matches("\\d{4,6}"))
            throw new IllegalArgumentException("PIN must be 4-6 digits.");
        if (user.getFullName() == null || user.getFullName().isBlank())
            throw new IllegalArgumentException("Full name is required.");

        String check = "SELECT card_number FROM accounts WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(check)) {
            ps.setString(1, user.getCardNumber());
            if (ps.executeQuery().next()) throw new IllegalArgumentException("Card number already exists.");
        }

        String sql = "INSERT INTO accounts (card_number, pin, full_name, cnic, phone, email, account_type, balance, role) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, user.getCardNumber());
            ps.setString(2, pin);
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getCnic());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getEmail());
            ps.setString(7, user.getAccountType());
            ps.setDouble(8, user.getBalance());
            ps.setString(9, "CUSTOMER");
            ps.executeUpdate();
        }
        return true;
    }

    public boolean updateAccount(User user) throws SQLException {
        String sql = "UPDATE accounts SET full_name=?, cnic=?, phone=?, email=?, account_type=?, balance=? WHERE card_number=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getCnic());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getAccountType());
            ps.setDouble(6, user.getBalance());
            ps.setString(7, user.getCardNumber());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteAccount(String cardNumber) throws SQLException {
        if ("ADMIN".equals(cardNumber)) throw new IllegalArgumentException("Cannot delete the admin account.");
        String sql = "UPDATE accounts SET active = 0 WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean restoreAccount(String cardNumber) throws SQLException {
        String sql = "UPDATE accounts SET active = 1 WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            return ps.executeUpdate() > 0;
        }
    }

    public List<User> getAllAccounts() throws SQLException {
        return searchAccounts("");
    }

    public List<User> searchAccounts(String query) throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE role = 'CUSTOMER' AND (card_number LIKE ? OR full_name LIKE ? OR phone LIKE ?) ORDER BY id";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("cnic"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("card_number"),
                        rs.getString("account_type"),
                        rs.getDouble("balance")
                );
                u.setId(rs.getInt("id"));
                list.add(u);
            }
        }
        return list;
    }

    public User getAccountByCard(String cardNumber) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("cnic"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("card_number"),
                        rs.getString("account_type"),
                        rs.getDouble("balance")
                );
            }
        }
        return null;
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY id DESC";
        try (Statement stmt = db.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getString("card_number"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        rs.getString("timestamp")
                ));
            }
        }
        return list;
    }

    public List<Transaction> searchTransactions(String cardNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE card_number LIKE ? ORDER BY id DESC";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + cardNumber + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getString("card_number"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        rs.getString("timestamp")
                ));
            }
        }
        return list;
    }
}
