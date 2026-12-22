package transaction;

import db.DBConnection;
import java.sql.*;

// Program 4: Package transaction -> Account class
public class Account {
    private String accountNumber;
    private double balance;

    public Account(String accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public String createAccount() throws SQLException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return "Error: Account number cannot be empty.";
        }
        if (balance < 0) {
            return "Error: Initial balance cannot be negative.";
        }
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT OR REPLACE INTO bank_accounts (account_no, balance) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, accountNumber);
                ps.setDouble(2, balance);
                ps.executeUpdate();
            }
            logTransaction(con, "OPEN", balance, balance);
        }
        return "Account " + accountNumber + " initialized with balance Rs. " + balance;
    }

    public String deposit(double amount) throws SQLException {
        if (amount <= 0) return "Error: Deposit amount must be positive.";
        try (Connection con = DBConnection.getConnection()) {
            double current = fetchBalance(con);
            if (current < 0) return "Error: Account " + accountNumber + " not found. Create it first.";
            this.balance = current + amount;
            updateBalance(con, this.balance);
            logTransaction(con, "DEPOSIT", amount, this.balance);
            return "Deposited Rs. " + amount + " into " + accountNumber + ". New Balance: Rs. " + this.balance;
        }
    }

    public String withdraw(double amount) throws SQLException {
        if (amount <= 0) return "Error: Withdrawal amount must be positive.";
        try (Connection con = DBConnection.getConnection()) {
            double current = fetchBalance(con);
            if (current < 0) return "Error: Account " + accountNumber + " not found. Create it first.";
            if (amount > current) return "Error: Insufficient balance! Current Balance: Rs. " + current;
            this.balance = current - amount;
            updateBalance(con, this.balance);
            logTransaction(con, "WITHDRAW", amount, this.balance);
            return "Withdrew Rs. " + amount + " from " + accountNumber + ". New Balance: Rs. " + this.balance;
        }
    }

    private double fetchBalance(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT balance FROM bank_accounts WHERE account_no = ?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("balance") : -1;
            }
        }
    }

    private void updateBalance(Connection con, double newBal) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE bank_accounts SET balance = ? WHERE account_no = ?")) {
            ps.setDouble(1, newBal);
            ps.setString(2, accountNumber);
            ps.executeUpdate();
        }
    }

    private void logTransaction(Connection con, String type, double amt, double balAfter) throws SQLException {
        String sql = "INSERT INTO bank_transactions (account_no, tx_type, amount, balance_after) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, type);
            ps.setDouble(3, amt);
            ps.setDouble(4, balAfter);
            ps.executeUpdate();
        }
    }
}
