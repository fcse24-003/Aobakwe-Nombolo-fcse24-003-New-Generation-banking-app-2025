package dao;

import model.Transaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao extends MainDao {

    // === CREATE ===
    public boolean createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (transaction_id, type, description, amount, account_number, resulting_balance) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transaction.getTransactionId());
            pstmt.setString(2, transaction.getType());
            pstmt.setString(3, transaction.getDescription());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getAccount().getAccountNumber());
            pstmt.setDouble(6, transaction.getResultingBalance());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            return false;
        } finally {
            closeResources(pstmt, conn);
        }
    }

    // ✅ ADDED: Create transaction with existing connection (for transfers)
    public boolean createTransactionWithConnection(Transaction transaction, Connection conn) {
        String sql = "INSERT INTO transactions (transaction_id, type, description, amount, account_number, resulting_balance) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transaction.getTransactionId());
            pstmt.setString(2, transaction.getType());
            pstmt.setString(3, transaction.getDescription());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getAccount().getAccountNumber());
            pstmt.setDouble(6, transaction.getResultingBalance());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            return false;
        } finally {
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error closing prepared statement: " + e.getMessage());
                }
            }
        }
    }

    // === READ ===
    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
        String sql = "SELECT transaction_id, type, description, amount, resulting_balance, date " +
                "FROM transactions WHERE account_number = ? ORDER BY date DESC";

        List<Transaction> transactions = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accountNumber);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("transaction_id"),
                        rs.getDate("date"),
                        rs.getString("type"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        null, // account reference not loaded here
                        rs.getDouble("resulting_balance")
                );
                transactions.add(t);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching transactions: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return transactions;
    }

    // ✅ ADDED: Get all transactions
    public List<Transaction> getAllTransactions() {
        String sql = "SELECT transaction_id, type, description, amount, resulting_balance, date, account_number " +
                "FROM transactions ORDER BY date DESC";

        List<Transaction> transactions = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("transaction_id"),
                        rs.getDate("date"),
                        rs.getString("type"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        null, // account reference not loaded here
                        rs.getDouble("resulting_balance")
                );
                transactions.add(t);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching all transactions: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return transactions;
    }

    // === UPDATE ===
    public boolean updateTransaction(Transaction transaction) {
        String sql = "UPDATE transactions SET type = ?, description = ?, amount = ?, resulting_balance = ? " +
                "WHERE transaction_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transaction.getType());
            pstmt.setString(2, transaction.getDescription());
            pstmt.setDouble(3, transaction.getAmount());
            pstmt.setDouble(4, transaction.getResultingBalance());
            pstmt.setString(5, transaction.getTransactionId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating transaction: " + e.getMessage());
            return false;
        } finally {
            closeResources(pstmt, conn);
        }
    }

    // === DELETE ===
    public boolean deleteTransaction(String transactionId) {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting transaction: " + e.getMessage());
            return false;
        } finally {
            closeResources(pstmt, conn);
        }
    }

    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        return getTransactionsByAccountNumber(accountNumber); // Simple reuse
    }

    // ✅ ADDED: Get transactions by customer ID
    public List<Transaction> getTransactionsByCustomerId(String customerId) {
        String sql = "SELECT t.transaction_id, t.type, t.description, t.amount, t.resulting_balance, t.date, t.account_number " +
                "FROM transactions t " +
                "JOIN accounts a ON t.account_number = a.account_number " +
                "WHERE a.customer_id = ? ORDER BY t.date DESC";

        List<Transaction> transactions = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("transaction_id"),
                        rs.getDate("date"),
                        rs.getString("type"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        null, // account reference not loaded here
                        rs.getDouble("resulting_balance")
                );
                transactions.add(t);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching customer transactions: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return transactions;
    }
}