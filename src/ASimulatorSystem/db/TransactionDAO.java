package ASimulatorSystem.db;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransactionDAO {

    // ----------------------------------------------------------------
    // Security helpers
    // ----------------------------------------------------------------

    /** SHA-256 hex digest — used for PIN and password hashing. */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 unavailable", e);
        }
    }

    // ----------------------------------------------------------------
    // Balance
    // ----------------------------------------------------------------

    /** Returns current balance from accounts.balance column. */
    public static BigDecimal getBalance(String accountNumber) {
        Conn c = new Conn();
        try {
            PreparedStatement pst = c.c.prepareStatement(
                "SELECT balance FROM accounts WHERE account_number = ?");
            pst.setString(1, accountNumber);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getBigDecimal("balance");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /** Updates accounts.balance directly. */
    private static void updateBalance(Conn c, String accountNumber, BigDecimal newBalance) throws SQLException {
        PreparedStatement pst = c.c.prepareStatement(
            "UPDATE accounts SET balance = ? WHERE account_number = ?");
        pst.setBigDecimal(1, newBalance);
        pst.setString(2, accountNumber);
        pst.executeUpdate();
    }

    // ----------------------------------------------------------------
    // Log & Apply a transaction (atomic: update balance + insert row)
    // ----------------------------------------------------------------

    /**
     * @param accountNumber  The account to debit or credit.
     * @param isCredit       true = add to balance (Deposit, M-Pesa Deposit).
     * @param amount         Transaction amount (always positive).
     * @param txType         One of the ENUM values in transactions.transaction_type.
     * @param recipientRef   Recipient account / phone / member no. (nullable).
     * @param fee            Fee charged (deducted separately from balance for debits).
     * @param narration      Human-readable description.
     */
    public static boolean logTransaction(String accountNumber,
                                         boolean isCredit,
                                         BigDecimal amount,
                                         String txType,
                                         String recipientRef,
                                         BigDecimal fee,
                                         String narration) {
        Conn c = new Conn();
        try {
            c.c.setAutoCommit(false);  // begin transaction

            BigDecimal current = getBalance(accountNumber);
            BigDecimal totalDebit = isCredit ? BigDecimal.ZERO : amount.add(fee);
            BigDecimal newBalance = isCredit ? current.add(amount) : current.subtract(totalDebit);

            if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                c.c.rollback();
                return false;   // insufficient funds
            }

            updateBalance(c, accountNumber, newBalance);

            PreparedStatement ins = c.c.prepareStatement(
                "INSERT INTO transactions (account_number, transaction_type, amount, " +
                "recipient_account, narration, transaction_fee) VALUES (?,?,?,?,?,?)");
            ins.setString(1, accountNumber);
            ins.setString(2, txType);
            ins.setBigDecimal(3, amount);
            ins.setString(4, recipientRef);
            ins.setString(5, narration);
            ins.setBigDecimal(6, fee != null ? fee : BigDecimal.ZERO);
            ins.executeUpdate();

            c.c.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { c.c.rollback(); } catch (SQLException ignored) {}
            return false;
        } finally {
            try { c.c.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // ----------------------------------------------------------------
    // Authentication helpers
    // ----------------------------------------------------------------

    /**
     * Authenticates an ATM login via card_number + PIN.
     * @return account_number on success, or null on failure.
     */
    public static String authenticateByCard(String cardNumber, String pin) {
        Conn c = new Conn();
        try {
            String pinHash = sha256(pin);
            PreparedStatement pst = c.c.prepareStatement(
                "SELECT account_number FROM accounts WHERE card_number = ? AND pin = ? AND status = 'Active'");
            pst.setString(1, cardNumber);
            pst.setString(2, pinHash);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getString("account_number");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Verifies a PIN against the stored hash for a given account.
     */
    public static boolean verifyPin(String accountNumber, String enteredPin) {
        Conn c = new Conn();
        try {
            String hash = sha256(enteredPin);
            PreparedStatement pst = c.c.prepareStatement(
                "SELECT 1 FROM accounts WHERE account_number = ? AND pin = ?");
            pst.setString(1, accountNumber);
            pst.setString(2, hash);
            return pst.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Fetches the customer's full name for a given account number.
     */
    public static String getCustomerName(String accountNumber) {
        Conn c = new Conn();
        try {
            PreparedStatement pst = c.c.prepareStatement(
                "SELECT c.first_name, c.last_name FROM customers c " +
                "JOIN accounts a ON a.customer_id = c.customer_id " +
                "WHERE a.account_number = ?");
            pst.setString(1, accountNumber);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getString("first_name") + " " + rs.getString("last_name");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Customer";
    }
}
