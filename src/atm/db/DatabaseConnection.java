package atm.db;

import java.sql.*;

/**
 * Singleton class that manages the SQLite JDBC connection.
 * Auto-creates schema and seeds default data on first run.
 */
public class DatabaseConnection {

    private static final String DB_PATH = "database/atm.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            initializeSchema();
            seedDefaultData();
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found: " + e.getMessage());
        }
    }

    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void initializeSchema() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS accounts (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                card_number  TEXT    NOT NULL UNIQUE,
                pin          TEXT    NOT NULL,
                full_name    TEXT    NOT NULL,
                cnic         TEXT,
                phone        TEXT,
                email        TEXT,
                account_type TEXT    NOT NULL DEFAULT 'SAVINGS',
                balance      REAL    NOT NULL DEFAULT 0.0,
                role         TEXT    NOT NULL DEFAULT 'CUSTOMER',
                active       INTEGER NOT NULL DEFAULT 1,
                created_at   TEXT    DEFAULT (datetime('now'))
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS transactions (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                card_number TEXT    NOT NULL,
                type        TEXT    NOT NULL,
                amount      REAL    NOT NULL,
                description TEXT,
                timestamp   TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (card_number) REFERENCES accounts(card_number)
            )
        """);

        stmt.close();
    }

    private void seedDefaultData() throws SQLException {
        String check = "SELECT COUNT(*) FROM accounts";
        ResultSet rs = connection.createStatement().executeQuery(check);
        rs.next();
        if (rs.getInt(1) > 0) { rs.close(); return; }
        rs.close();

        String insert = "INSERT INTO accounts (card_number, pin, full_name, cnic, phone, email, account_type, balance, role) VALUES (?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = connection.prepareStatement(insert);

        Object[][] seeds = {
            {"ADMIN",      "admin123", "System Administrator", "00000-0000000-0", "0300-0000000", "admin@atm.pk",      "CURRENT", 0.0,      "ADMIN"},
            {"1234567890", "1234",     "Ali Hassan",           "35202-1234567-1", "0321-1234567", "ali@email.pk",      "SAVINGS", 50000.0,  "CUSTOMER"},
            {"9876543210", "5678",     "Sara Khan",            "35202-9876543-2", "0333-9876543", "sara@email.pk",     "CURRENT", 120000.0, "CUSTOMER"},
            {"1111222233", "9999",     "Ahmed Raza",           "35202-1112223-3", "0345-1112223", "ahmed@email.pk",    "SAVINGS", 75000.0,  "CUSTOMER"}
        };

        for (Object[] row : seeds) {
            ps.setString(1, (String) row[0]);
            ps.setString(2, (String) row[1]);
            ps.setString(3, (String) row[2]);
            ps.setString(4, (String) row[3]);
            ps.setString(5, (String) row[4]);
            ps.setString(6, (String) row[5]);
            ps.setString(7, (String) row[6]);
            ps.setDouble(8, (Double) row[7]);
            ps.setString(9, (String) row[8]);
            ps.addBatch();
        }
        ps.executeBatch();
        ps.close();
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
