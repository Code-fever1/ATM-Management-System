package atm.controller;

import atm.db.DatabaseConnection;
import atm.model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Core logic for customer ATM operations.
 * Demonstrates: Classes & Objects, Encapsulation, Exception Handling
 */
public class ATMController {

    private final DatabaseConnection db;

    public ATMController() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean authenticate(String cardNumber, String pin) throws SQLException {
        String sql = "SELECT full_name, account_type, role FROM accounts WHERE card_number = ? AND pin = ? AND active = 1";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, cardNumber.trim());
            ps.setString(2, pin.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ATMSession.getInstance().startSession(
                        cardNumber.trim(),
                        rs.getString("full_name"),
                        rs.getString("account_type"),
                        rs.getString("role")
                );
                return true;
            }
        }
        return false;
    }

    public double checkBalance() throws SQLException {
        String card = ATMSession.getInstance().getCardNumber();
        String sql = "SELECT balance FROM accounts WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, card);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        }
        return 0.0;
    }

    public boolean withdraw(double amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive.");
        if (amount % 500 != 0) throw new IllegalArgumentException("Amount must be a multiple of 500.");

        String card = ATMSession.getInstance().getCardNumber();
        Connection conn = db.getConnection();

        String checkSql = "SELECT balance, account_type FROM accounts WHERE card_number = ?";
        try (PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, card);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) throw new SQLException("Account not found.");

            double balance = rs.getDouble("balance");
            String type = rs.getString("account_type");
            double effectiveLimit = "CURRENT".equals(type) ? balance + 10000.0 : balance;

            if (amount > effectiveLimit) throw new IllegalArgumentException("Insufficient balance.");
            if (amount > 50000) throw new IllegalArgumentException("Single withdrawal limit is PKR 50,000.");
        }

        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE card_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setDouble(1, amount);
            ps.setString(2, card);
            ps.executeUpdate();
        }
        logTransaction(card, "WITHDRAWAL", amount, "Cash withdrawal of PKR " + amount);
        return true;
    }

    public boolean deposit(double amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive.");
        if (amount > 1000000) throw new IllegalArgumentException("Maximum deposit per transaction is PKR 1,000,000.");

        String card = ATMSession.getInstance().getCardNumber();
        String sql = "UPDATE accounts SET balance = balance + ? WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setString(2, card);
            ps.executeUpdate();
        }
        logTransaction(card, "DEPOSIT", amount, "Cash deposit of PKR " + amount);
        return true;
    }

    public boolean transfer(String targetCard, double amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive.");
        String card = ATMSession.getInstance().getCardNumber();
        if (card.equals(targetCard)) throw new IllegalArgumentException("Cannot transfer to own account.");

        Connection conn = db.getConnection();

        String checkTarget = "SELECT card_number FROM accounts WHERE card_number = ? AND active = 1";
        try (PreparedStatement ps = conn.prepareStatement(checkTarget)) {
            ps.setString(1, targetCard);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new IllegalArgumentException("Target account not found or inactive.");
        }

        double balance = checkBalance();
        if (amount > balance) throw new IllegalArgumentException("Insufficient balance for transfer.");

        conn.setAutoCommit(false);
        try {
            String debit = "UPDATE accounts SET balance = balance - ? WHERE card_number = ?";
            try (PreparedStatement ps = conn.prepareStatement(debit)) {
                ps.setDouble(1, amount);
                ps.setString(2, card);
                ps.executeUpdate();
            }
            String credit = "UPDATE accounts SET balance = balance + ? WHERE card_number = ?";
            try (PreparedStatement ps = conn.prepareStatement(credit)) {
                ps.setDouble(1, amount);
                ps.setString(2, targetCard);
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

        logTransaction(card, "TRANSFER_OUT", amount, "Transfer to " + targetCard);
        logTransaction(targetCard, "TRANSFER_IN", amount, "Transfer from " + card);
        return true;
    }

    public boolean changePin(String oldPin, String newPin, String confirmPin) throws SQLException {
        if (!newPin.equals(confirmPin)) throw new IllegalArgumentException("New PINs do not match.");
        if (newPin.length() < 4 || newPin.length() > 6) throw new IllegalArgumentException("PIN must be 4-6 digits.");
        if (!newPin.matches("\\d+")) throw new IllegalArgumentException("PIN must contain only digits.");

        String card = ATMSession.getInstance().getCardNumber();
        String verify = "SELECT pin FROM accounts WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(verify)) {
            ps.setString(1, card);
            ResultSet rs = ps.executeQuery();
            if (!rs.next() || !rs.getString("pin").equals(oldPin)) {
                throw new IllegalArgumentException("Incorrect current PIN.");
            }
        }

        String update = "UPDATE accounts SET pin = ? WHERE card_number = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(update)) {
            ps.setString(1, newPin);
            ps.setString(2, card);
            ps.executeUpdate();
        }
        logTransaction(card, "PIN_CHANGE", 0, "PIN changed successfully");
        return true;
    }

    public List<Transaction> getTransactionHistory() throws SQLException {
        String card = ATMSession.getInstance().getCardNumber();
        return getTransactionHistory(card);
    }

    public List<Transaction> getTransactionHistory(String cardNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE card_number = ? ORDER BY id DESC LIMIT 10";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, cardNumber);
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

    private void logTransaction(String cardNumber, String type, double amount, String description)
            throws SQLException {
        String sql = "INSERT INTO transactions (card_number, type, amount, description) VALUES (?,?,?,?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }
}
