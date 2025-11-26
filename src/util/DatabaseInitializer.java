package util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initializeFromFile(String sqlFilePath) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             BufferedReader reader = new BufferedReader(new FileReader(sqlFilePath))) {

            StringBuilder sql = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) continue;
                sql.append(line);
                if (line.endsWith(";")) {
                    stmt.execute(sql.toString());
                    sql.setLength(0);
                }
            }

            System.out.println("✅ Database initialized from file: " + sqlFilePath);

        } catch (SQLException | java.io.IOException e) {
            System.err.println("❌ Failed to initialize database: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        initializeFromFile("resources/bankdb.sql");
    }
}
