package dao;

import model.Bank;
import java.sql.*;

public class BankDAO extends MainDao {

    public boolean createBank(Bank bank) {
        String sql = "INSERT INTO banks (bank_id, bank_name, username, password) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bank.getBankId());
            pstmt.setString(2, bank.getBankName());
            pstmt.setString(3, bank.getUsername());
            pstmt.setString(4, bank.getPassword());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error creating bank: " + e.getMessage());
            return false;
        } finally {
            closeResources(pstmt, conn);
        }
    }

    // Bank login method
    public Bank loginBank(String username, String password) {
        String sql = "SELECT bank_id, bank_name, username, password FROM banks WHERE username = ? AND password = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Bank bank = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                bank = new Bank();
                bank.setBankId(rs.getString("bank_id"));
                bank.setBankName(rs.getString("bank_name"));
                bank.setUsername(rs.getString("username"));
                bank.setPassword(rs.getString("password"));
                System.out.println("Bank login successful: " + bank.getBankName());
            } else {
                System.out.println("Invalid bank username or password");
            }

        } catch (SQLException e) {
            System.err.println("Error during bank login: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return bank;
    }

    public Bank getBankById(String bankId) {
        String sql = "SELECT bank_id, bank_name, username, password FROM banks WHERE bank_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Bank bank = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bankId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                bank = new Bank();
                bank.setBankId(rs.getString("bank_id"));
                bank.setBankName(rs.getString("bank_name"));
                bank.setUsername(rs.getString("username"));
                bank.setPassword(rs.getString("password"));
            }

        } catch (SQLException e) {
            System.err.println("Error fetching bank: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return bank;
    }
}