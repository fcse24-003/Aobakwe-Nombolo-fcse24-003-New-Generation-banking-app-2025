package dao;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AccountDao extends MainDao {

    // ✅ Create account with proper parameter mapping
    public boolean createAccount(Account account) {
        String sql = "INSERT INTO accounts (account_number, balance, branch, account_type, customer_id, " +
                "min_opening_deposit, employer_name, company_address) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, account.getAccountNumber());
            pstmt.setDouble(2, account.getBalance());
            pstmt.setString(3, account.getBranch());

            if (account instanceof SavingsAccount) {
                pstmt.setString(4, "SAVINGS");
                pstmt.setString(5, account.getOwner().getCustomerId());
                pstmt.setNull(6, Types.DOUBLE);
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
            } else if (account instanceof InvestmentAccount) {
                InvestmentAccount ia = (InvestmentAccount) account;
                pstmt.setString(4, "INVESTMENT");
                pstmt.setString(5, account.getOwner().getCustomerId());
                pstmt.setDouble(6, ia.getMinOpeningDeposit());
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
            } else if (account instanceof ChequeAccount) {
                ChequeAccount ca = (ChequeAccount) account;
                pstmt.setString(4, "CHEQUE");
                pstmt.setString(5, account.getOwner().getCustomerId());
                pstmt.setNull(6, Types.DOUBLE);
                pstmt.setString(7, ca.getEmployerName());
                pstmt.setString(8, ca.getCompanyAddress());
            }

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error creating account: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Get account by account number
    public Account getAccountByNumber(String accountNumber) {
        String sql = "SELECT a.*, c.customer_id, p.firstname, p.surname, p.contact, p.email, p.person_id " +
                "FROM accounts a " +
                "JOIN customers c ON a.customer_id = c.customer_id " +
                "JOIN persons p ON c.person_id = p.person_id " +
                "WHERE a.account_number = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Customer owner = new Customer(
                            rs.getString("customer_id"),
                            rs.getString("person_id"),
                            rs.getString("firstname"),
                            rs.getString("surname"),
                            rs.getString("contact"),
                            rs.getString("email"),
                            ""
                    );

                    return createAccountFromResultSet(rs, owner);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching account: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // ✅ Get all accounts
    public List<Account> getAllAccounts() {
        String sql = "SELECT a.*, c.customer_id, p.firstname, p.surname, p.contact, p.email, p.person_id " +
                "FROM accounts a " +
                "JOIN customers c ON a.customer_id = c.customer_id " +
                "JOIN persons p ON c.person_id = p.person_id";

        List<Account> accounts = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Customer owner = new Customer(
                        rs.getString("customer_id"),
                        rs.getString("person_id"),
                        rs.getString("firstname"),
                        rs.getString("surname"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        ""
                );

                Account account = createAccountFromResultSet(rs, owner);
                if (account != null) accounts.add(account);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching all accounts: " + e.getMessage());
            e.printStackTrace();
        }
        return accounts;
    }

    // ✅ Get accounts by customer ID
    public List<Account> getAccountsByCustomerId(String customerId) {
        String sql = "SELECT a.*, c.customer_id, p.firstname, p.surname, p.contact, p.email, p.person_id " +
                "FROM accounts a " +
                "JOIN customers c ON a.customer_id = c.customer_id " +
                "JOIN persons p ON c.person_id = p.person_id " +
                "WHERE a.customer_id = ?";

        List<Account> accounts = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Customer owner = new Customer(
                            customerId,
                            rs.getString("person_id"),
                            rs.getString("firstname"),
                            rs.getString("surname"),
                            rs.getString("contact"),
                            rs.getString("email"),
                            ""
                    );

                    Account account = createAccountFromResultSet(rs, owner);
                    if (account != null) accounts.add(account);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching customer accounts: " + e.getMessage());
            e.printStackTrace();
        }
        return accounts;
    }

    // ✅ Update account balance
    public boolean updateAccountBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating account balance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Deposit money
    public boolean deposit(String accountNumber, double amount, String description) {
        if (accountNumber == null || amount <= 0) return false;
        return updateBalanceWithTransaction(accountNumber, amount, "DEPOSIT", description);
    }

    // ✅ Withdraw money
    public boolean withdraw(String accountNumber, double amount, String description) {
        if (accountNumber == null || amount <= 0) return false;
        return updateBalanceWithTransaction(accountNumber, -amount, "WITHDRAWAL", description);
    }

    // ✅ Transfer money
    public boolean transferMoney(String fromAccountNumber, String toAccountNumber, double amount, String description) {
        if (fromAccountNumber == null || toAccountNumber == null ||
                fromAccountNumber.equals(toAccountNumber) || amount <= 0) return false;

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            Account fromAccount = getAccountByNumberForUpdate(conn, fromAccountNumber);
            Account toAccount = getAccountByNumberForUpdate(conn, toAccountNumber);

            if (fromAccount == null || toAccount == null) {
                conn.rollback();
                return false;
            }

            if (fromAccount.getBalance() < amount) {
                conn.rollback();
                return false;
            }

            boolean debit = updateBalanceWithTransaction(fromAccountNumber, -amount, "DEBIT",
                    "Transfer to " + toAccountNumber + ": " + description, conn);
            boolean credit = updateBalanceWithTransaction(toAccountNumber, amount, "CREDIT",
                    "Transfer from " + fromAccountNumber + ": " + description, conn);

            if (!debit || !credit) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, null, conn);
        }
    }

    // ✅ Helper method: deposit/withdraw with transaction recording
    private boolean updateBalanceWithTransaction(String accountNumber, double delta, String type, String description) {
        try (Connection conn = getConnection()) {
            return updateBalanceWithTransaction(accountNumber, delta, type, description, conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean updateBalanceWithTransaction(String accountNumber, double delta, String type, String description, Connection conn) throws SQLException {
        conn.setAutoCommit(false);

        Account account = getAccountByNumberForUpdate(conn, accountNumber);
        if (account == null) {
            conn.rollback();
            return false;
        }

        double newBalance = account.getBalance() + delta;
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                conn.rollback();
                return false;
            }
        }

        TransactionDao transactionDao = new TransactionDao();
        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                new java.util.Date(),
                type,
                description,
                Math.abs(delta),
                account,
                newBalance
        );

        boolean success = transactionDao.createTransactionWithConnection(transaction, conn);
        if (!success) {
            conn.rollback();
            return false;
        }

        conn.commit();
        return true;
    }

    // ✅ Helper: get account with FOR UPDATE
    private Account getAccountByNumberForUpdate(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT a.*, c.customer_id, p.firstname, p.surname, p.contact, p.email, p.person_id " +
                "FROM accounts a " +
                "JOIN customers c ON a.customer_id = c.customer_id " +
                "JOIN persons p ON c.person_id = p.person_id " +
                "WHERE a.account_number = ? FOR UPDATE";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Customer owner = new Customer(
                            rs.getString("customer_id"),
                            rs.getString("person_id"),
                            rs.getString("firstname"),
                            rs.getString("surname"),
                            rs.getString("contact"),
                            rs.getString("email"),
                            ""
                    );
                    return createAccountFromResultSet(rs, owner);
                }
            }
        }
        return null;
    }

    // ✅ Helper: map ResultSet to Account object
    private Account createAccountFromResultSet(ResultSet rs, Customer owner) throws SQLException {
        String accountType = rs.getString("account_type");
        switch (accountType) {
            case "SAVINGS":
                return new SavingsAccount(
                        rs.getString("account_number"),
                        rs.getDouble("balance"),
                        rs.getString("branch"),
                        owner
                );
            case "INVESTMENT":
                return new InvestmentAccount(
                        rs.getString("account_number"),
                        rs.getDouble("balance"),
                        rs.getString("branch"),
                        owner,
                        rs.getDouble("min_opening_deposit")
                );
            case "CHEQUE":
                return new ChequeAccount(
                        rs.getString("account_number"),
                        rs.getDouble("balance"),
                        rs.getString("branch"),
                        owner,
                        rs.getString("employer_name"),
                        rs.getString("company_address")
                );
            default:
                System.err.println("Unknown account type: " + accountType);
                return null;
        }
    }

    // ✅ Other helpers
    public double getAccountBalance(String accountNumber) {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0.0;
    }

    public boolean accountExists(String accountNumber) {
        String sql = "SELECT account_number FROM accounts WHERE account_number = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteAccount(String accountNumber) {
        String sql = "DELETE FROM accounts WHERE account_number = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean customerHasAccounts(String customerId) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE customer_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}