package reports;

import db.DBConnection;
import java.sql.*;

// Program 4: Package reports -> TransactionReport class
public class TransactionReport {
    public String generateReport(String accountNumber) throws SQLException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return "Error: Please enter an Account Number.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== TRANSACTION REPORT (Package: reports) ===\n");
        try (Connection con = DBConnection.getConnection()) {
            String accSql = "SELECT account_no, balance FROM bank_accounts WHERE account_no = ?";
            try (PreparedStatement ps = con.prepareStatement(accSql)) {
                ps.setString(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return "No account found with Account Number: " + accountNumber;
                    }
                    sb.append("Account Number : ").append(rs.getString("account_no")).append("\n");
                    sb.append("Current Balance: Rs. ").append(rs.getDouble("balance")).append("\n");
                    sb.append("--------------------------------------------------------------\n");
                    sb.append(String.format("%-5s %-10s %-12s %-14s %-20s\n", "ID", "TYPE", "AMOUNT", "BAL AFTER", "TIMESTAMP"));
                    sb.append("--------------------------------------------------------------\n");
                }
            }

            String txSql = "SELECT id, tx_type, amount, balance_after, tx_time FROM bank_transactions WHERE account_no = ? ORDER BY id ASC";
            try (PreparedStatement ps = con.prepareStatement(txSql)) {
                ps.setString(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        sb.append(String.format("%-5d %-10s %-12.2f %-14.2f %-20s\n",
                                rs.getInt("id"),
                                rs.getString("tx_type"),
                                rs.getDouble("amount"),
                                rs.getDouble("balance_after"),
                                rs.getString("tx_time")));
                    }
                }
            }
        }
        return sb.toString();
    }
}
