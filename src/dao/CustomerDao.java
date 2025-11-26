package dao;

import model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao extends MainDao {

    public boolean createCustomer(Customer customer) {
        String personSql = "INSERT INTO persons (person_id, firstname, surname, contact, email, password) VALUES (?, ?, ?, ?, ?, ?)";
        String customerSql = "INSERT INTO customers (customer_id, person_id) VALUES (?, ?)";

        Connection conn = null;
        PreparedStatement personStmt = null;
        PreparedStatement customerStmt = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // Generate person ID if not provided
            String personId = customer.getPersonId();
            if (personId == null || personId.trim().isEmpty()) {
                personId = generatePersonId();
                customer.setPersonId(personId);
            }

            System.out.println("DEBUG: Inserting into persons table with:");
            System.out.println("  person_id: " + personId);
            System.out.println("  firstname: " + customer.getFirstname());
            System.out.println("  surname: " + customer.getSurname());
            System.out.println("  contact: " + customer.getContact());
            System.out.println("  email: " + customer.getEmail());
            System.out.println("  password: " + (customer.getPassword() != null ? "SET" : "NULL"));

            // Insert into persons table
            personStmt = conn.prepareStatement(personSql);
            personStmt.setString(1, personId);
            personStmt.setString(2, customer.getFirstname());
            personStmt.setString(3, customer.getSurname());
            personStmt.setString(4, customer.getContact());
            personStmt.setString(5, customer.getEmail());

            // Handle potential null password
            if (customer.getPassword() != null) {
                personStmt.setString(6, customer.getPassword());
            } else {
                personStmt.setNull(6, Types.VARCHAR);
            }

            int personRows = personStmt.executeUpdate();
            System.out.println("DEBUG: Persons table insert - rows affected: " + personRows);

            if (personRows > 0) {
                // Insert into customers table
                System.out.println("DEBUG: Inserting into customers table with:");
                System.out.println("  customer_id: " + customer.getCustomerId());
                System.out.println("  person_id: " + personId);

                customerStmt = conn.prepareStatement(customerSql);
                customerStmt.setString(1, customer.getCustomerId());
                customerStmt.setString(2, personId);

                int customerRows = customerStmt.executeUpdate();
                System.out.println("DEBUG: Customers table insert - rows affected: " + customerRows);

                if (customerRows > 0) {
                    conn.commit();
                    System.out.println("DEBUG: Transaction committed successfully");
                    return true;
                } else {
                    System.out.println("DEBUG: Failed to insert into customers table");
                }
            } else {
                System.out.println("DEBUG: Failed to insert into persons table");
            }

            conn.rollback();
            return false;

        } catch (SQLException e) {
            System.err.println("SQL Error creating customer: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            rollbackTransaction(conn);
            return false;
        } catch (Exception e) {
            System.err.println("General Error creating customer: " + e.getMessage());
            rollbackTransaction(conn);
            return false;
        } finally {
            closeResources(personStmt, null);
            closeResources(customerStmt, null);
            closeConnection(conn);
        }
    }

    public boolean createCustomer(Customer customer, String personId) {
        customer.setPersonId(personId);
        return createCustomer(customer);
    }

    public Customer getCustomerById(String customerId) {
        String sql = "SELECT c.customer_id, c.person_id, p.firstname, p.surname, p.contact, p.email, p.password " +
                "FROM customers c JOIN persons p ON c.person_id = p.person_id " +
                "WHERE c.customer_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Customer customer = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                customer = new Customer(
                        rs.getString("customer_id"),
                        rs.getString("person_id"),
                        rs.getString("firstname"),
                        rs.getString("surname"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error fetching customer: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return customer;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.person_id, p.firstname, p.surname, p.contact, p.email, p.password " +
                "FROM customers c JOIN persons p ON c.person_id = p.person_id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getString("customer_id"),
                        rs.getString("person_id"),
                        rs.getString("firstname"),
                        rs.getString("surname"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        rs.getString("password")
                );
                customers.add(customer);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching all customers: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return customers;
    }

    public List<Customer> getCustomerByName(String name) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.person_id, p.firstname, p.surname, p.contact, p.email, p.password " +
                "FROM customers c " +
                "JOIN persons p ON c.person_id = p.person_id " +
                "WHERE p.firstname LIKE ? OR p.surname LIKE ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            // Use parameterized queries to prevent SQL injection
            String searchPattern = "%" + name + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getString("customer_id"),
                        rs.getString("person_id"),
                        rs.getString("firstname"),
                        rs.getString("surname"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        rs.getString("password")
                );
                customers.add(customer);
            }
        } catch (SQLException e) {
            System.err.println("Error searching customers by name: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return customers;
    }

    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE persons p JOIN customers c ON p.person_id = c.person_id " +
                "SET p.firstname = ?, p.surname = ?, p.contact = ?, p.email = ?, p.password = ? " +
                "WHERE c.customer_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customer.getFirstname());
            pstmt.setString(2, customer.getSurname());
            pstmt.setString(3, customer.getContact());
            pstmt.setString(4, customer.getEmail());
            pstmt.setString(5, customer.getPassword());
            pstmt.setString(6, customer.getCustomerId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        } finally {
            closeResources(pstmt, conn);
        }
    }

    public boolean deleteCustomer(String customerId) {
        // First get the person_id to delete both records properly
        String getPersonSql = "SELECT person_id FROM customers WHERE customer_id = ?";
        String deleteCustomerSql = "DELETE FROM customers WHERE customer_id = ?";
        String deletePersonSql = "DELETE FROM persons WHERE person_id = ?";

        Connection conn = null;
        PreparedStatement getPersonStmt = null;
        PreparedStatement deleteCustomerStmt = null;
        PreparedStatement deletePersonStmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // First get the person_id
            getPersonStmt = conn.prepareStatement(getPersonSql);
            getPersonStmt.setString(1, customerId);
            rs = getPersonStmt.executeQuery();

            String personId = null;
            if (rs.next()) {
                personId = rs.getString("person_id");
            }

            if (personId == null) {
                // Customer not found
                conn.rollback();
                return false;
            }

            // First delete from customers table
            deleteCustomerStmt = conn.prepareStatement(deleteCustomerSql);
            deleteCustomerStmt.setString(1, customerId);
            int customerRows = deleteCustomerStmt.executeUpdate();

            if (customerRows > 0) {
                // Then delete from persons table
                deletePersonStmt = conn.prepareStatement(deletePersonSql);
                deletePersonStmt.setString(1, personId);
                int personRows = deletePersonStmt.executeUpdate();

                if (personRows > 0) {
                    conn.commit();
                    return true;
                }
            }

            conn.rollback();
            return false;

        } catch (SQLException e) {
            rollbackTransaction(conn);
            System.err.println("Error deleting customer: " + e.getMessage());
            return false;
        } finally {
            closeResources(rs, getPersonStmt, null);
            closeResources(deleteCustomerStmt, null);
            closeResources(deletePersonStmt, null);
            closeConnection(conn);
        }
    }

    public Customer loginCustomer(String customerId, String password) {
        String sql = "SELECT c.customer_id, c.person_id, p.firstname, p.surname, p.contact, p.email, p.password " +
                "FROM customers c JOIN persons p ON c.person_id = p.person_id " +
                "WHERE c.customer_id = ? AND p.password = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Customer customer = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                customer = new Customer(
                        rs.getString("customer_id"),
                        rs.getString("person_id"),
                        rs.getString("firstname"),
                        rs.getString("surname"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error during customer login: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return customer;
    }

    public boolean verifyAccountOwnership(String customerId, String accountNumber) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE customer_id = ? AND account_number = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            pstmt.setString(2, accountNumber);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error verifying account ownership: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return false;
    }

    public boolean updateCustomerPassword(String customerId, String newPassword) {
        String sql = "UPDATE persons p JOIN customers c ON p.person_id = c.person_id " +
                "SET p.password = ? WHERE c.customer_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPassword);
            pstmt.setString(2, customerId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer password: " + e.getMessage());
            return false;
        } finally {
            closeResources(pstmt, conn);
        }
    }

    public boolean isValidPersonId(String personId) {
        return personId != null && personId.matches("^[0-9]{9}$");
    }

    // Generate a random 9-digit person ID
    private String generatePersonId() {
        return String.format("%09d", (int)(Math.random() * 1000000000));
    }

    private void rollbackTransaction(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                System.out.println("DEBUG: Transaction rolled back");
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
        }
    }

    // Add missing connection close method
    private void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}