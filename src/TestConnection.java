import util.DBConnection;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("🧪 Testing MariaDB Database Connection...");
        
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("✅ MariaDB connection successful!");
            
            // Test a simple query
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT bank_name FROM banks LIMIT 1");
            
            if (rs.next()) {
                System.out.println("✅ Bank found: " + rs.getString("bank_name"));
            }
            
            // Count customers
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM customers");
            if (rs.next()) {
                System.out.println("✅ Customers in database: " + rs.getInt("count"));
            }
            
            // Count accounts
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM accounts");
            if (rs.next()) {
                System.out.println("✅ Accounts in database: " + rs.getInt("count"));
            }
            
            System.out.println("🎉 All MariaDB database tests passed! Your app is ready.");
            
        } catch (Exception e) {
            System.out.println("❌ MariaDB connection failed: " + e.getMessage());
            e.printStackTrace();
            System.out.println("�� Make sure you ran: ./setup-local-mysql.sh");
        }
    }
}
