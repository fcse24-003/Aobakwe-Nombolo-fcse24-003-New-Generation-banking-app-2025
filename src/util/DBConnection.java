package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:bankdb.sqlite";
    private static boolean databaseInitialized = false;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        
        // Enable foreign keys for SQLite
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        
        // Initialize database structure if not already done
        if (!databaseInitialized) {
            initializeDatabase(conn);
            databaseInitialized = true;
        }
        
        return conn;
    }

    private static void initializeDatabase(Connection conn) {
        // This will be handled by DatabaseInitializer
        // We just mark it as initialized to avoid multiple attempts
        System.out.println("✅ SQLite database connection established!");
    }

    public static void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ SQLite database connected successfully!");
            System.out.println("📁 Database file: bankdb.sqlite");
        } catch (Exception e) {
            System.out.println("❌ SQLite connection failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        testConnection();
    }
}