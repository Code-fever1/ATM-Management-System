# 🏦 ATM Management System

> A complete desktop ATM simulation built with Java Swing + SQLite (JDBC)

---

## 👤 Student Info
| Field | Details |
|---|---|
| **Student Name** | Syed Ali Jah |
| **Roll Number** | L1F23BSSE0073 |
| **Course** | Software Construction & Development |

---

## 📋 Project Description

The **ATM Management System** is a full-featured desktop application that simulates a real-world ATM. It provides two access levels:

- **Customer** — authenticate with card number + PIN to perform all standard ATM operations
- **Admin** — manage all customer accounts (CRUD), view all transactions, and search records

Built with:
- **Frontend:** Java Swing (custom dark-theme UI)
- **Backend:** Core Java + OOP principles
- **Database:** SQLite via JDBC (no server required)

---

## ✨ Features

### Customer Features
| # | Feature | Description |
|---|---|---|
| 1 | **Login** | Card number + PIN authentication |
| 2 | **Balance Inquiry** | View current balance and annual interest |
| 3 | **Cash Withdrawal** | Quick-amount buttons + custom amount (multiples of 500, max PKR 50,000) |
| 4 | **Cash Deposit** | Deposit funds (max PKR 1,000,000) |
| 5 | **Fund Transfer** | Transfer to another account by card number |
| 6 | **Mini Statement** | Last 10 transactions with color-coded types |
| 7 | **Change PIN** | Verify old PIN, set new 4-6 digit PIN |
| 8 | **Logout** | Secure session termination |

### Admin Features
| # | Feature | Description |
|---|---|---|
| 1 | **Admin Login** | Separate secure admin access |
| 2 | **Add Account** | Create new customer account |
| 3 | **Update Account** | Edit account details |
| 4 | **Delete Account** | Soft-delete (deactivate) account |
| 5 | **Search Accounts** | Search by name, card number, or phone |
| 6 | **View All Transactions** | Full transaction log with filter by card |

---

## 🎓 OOP Concepts Demonstrated

| Concept | Implementation |
|---|---|
| **Classes & Objects** | `User`, `Transaction`, `BankAccount`, `ATMSession`, etc. |
| **Encapsulation** | All fields private with getters/setters in every model class |
| **Inheritance** | `SavingsAccount` and `CurrentAccount` extend abstract `BankAccount` |
| **Polymorphism** | `calculateInterest()` behaves differently per account type |
| **Abstraction** | `BankAccount` is abstract; enforces `calculateInterest()` in subclasses |
| **Constructors** | Parameterized constructors in `User`, `Transaction`, `BankAccount` |
| **Method Overloading** | `Transaction(double)` and `Transaction(String, String, double, String)` |
| **Method Overriding** | `calculateInterest()` and `toString()` overridden in subclasses |

---

## 🚀 Installation & Running

### Prerequisites
- Java JDK 17 or higher
- No additional installation needed (SQLite is embedded)

### Steps

```bash
# 1. Navigate to the project folder
cd ATM-Management-System

# 2. Run the build + launch script
./run.sh
```

> On Windows, compile manually:
> ```
> javac -cp lib/sqlite-jdbc-3.45.3.0.jar -d out $(find src -name "*.java")
> java -cp out;lib/sqlite-jdbc-3.45.3.0.jar atm.Main
> ```

### Default Credentials

| Role | Card Number | PIN |
|---|---|---|
| **Admin** | `ADMIN` | `admin123` |
| **Customer 1** | `1234567890` | `1234` |
| **Customer 2** | `9876543210` | `5678` |
| **Customer 3** | `1111222233` | `9999` |

---

## 📁 Project Structure

```
ATM-Management-System/
├── src/atm/
│   ├── Main.java                    # Entry point
│   ├── model/
│   │   ├── BankAccount.java         # Abstract base class
│   │   ├── SavingsAccount.java      # Extends BankAccount
│   │   ├── CurrentAccount.java      # Extends BankAccount (overdraft)
│   │   ├── User.java                # Customer info
│   │   └── Transaction.java         # Transaction record
│   ├── db/
│   │   └── DatabaseConnection.java  # SQLite singleton + schema
│   ├── controller/
│   │   ├── ATMSession.java          # Session state
│   │   ├── ATMController.java       # Customer operations
│   │   └── AdminController.java     # Admin operations
│   └── gui/
│       ├── MainFrame.java           # CardLayout navigation
│       ├── UIHelper.java            # Shared styles
│       ├── Refreshable.java         # Interface for live panels
│       ├── LoginPanel.java
│       ├── CustomerMenuPanel.java
│       ├── WithdrawPanel.java
│       ├── DepositPanel.java
│       ├── TransferPanel.java
│       ├── BalancePanel.java
│       ├── MiniStatementPanel.java
│       ├── ChangePinPanel.java
│       └── AdminPanel.java
├── lib/
│   └── sqlite-jdbc-3.45.3.0.jar
├── database/                        # Auto-created on first run
├── screenshots/
├── run.sh
└── README.md
```

---

## 📸 Screenshots

> *(Add screenshots here after running the application)*

---

## 🔮 Future Enhancements

- Receipt printing (PDF export)
- Email/SMS transaction alerts
- Account statement generation (monthly)
- Multiple currency support
- Biometric PIN (fingerprint simulation)
- Admin activity logs / audit trail
- Interest auto-calculation scheduler

---

## ⚙️ Technologies Used

| Component | Technology |
|---|---|
| GUI | Java Swing |
| Language | Java 17 |
| Database | SQLite (file-based) |
| DB Driver | sqlite-jdbc-3.45.3.0 |
| IDE | IntelliJ IDEA |

> **Note:** The proposal specified MySQL. SQLite was used instead for zero-configuration portability.  
> To switch to MySQL: update `DatabaseConnection.java` — change the JDBC URL to `jdbc:mysql://...`, swap the driver JAR, and adjust the SQL syntax for `AUTO_INCREMENT` vs `AUTOINCREMENT`.
