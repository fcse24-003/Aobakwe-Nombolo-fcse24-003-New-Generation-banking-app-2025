package service;

import dao.CustomerDao;
import dao.BankDAO;
import model.Customer;
import model.Bank;

public class LoginService {
    private CustomerDao customerDao;
    private BankDAO bankDAO;

    public LoginService() {
        this.customerDao = new CustomerDao();
        this.bankDAO = new BankDAO();
    }

    public Customer loginCustomer(String customerId, String password) {
        return customerDao.loginCustomer(customerId, password);
    }

    public Bank loginBank(String username, String password) {
        return bankDAO.loginBank(username, password);
    }

    public boolean registerCustomer(String customerId, String firstname, String surname,
                                    String contact, String email, String password) {
        try {
            // Create customer with all required fields
            Customer customer = new Customer();
            customer.setCustomerId(customerId);
            customer.setFirstname(firstname);
            customer.setSurname(surname);
            customer.setContact(contact);
            customer.setEmail(email);
            customer.setPassword(password);

            return customerDao.createCustomer(customer);
        } catch (Exception e) {
            System.err.println("Error during customer registration: " + e.getMessage());
            return false;
        }
    }

    // Additional helper methods
    public boolean validateCustomerCredentials(String customerId, String password) {
        Customer customer = loginCustomer(customerId, password);
        return customer != null;
    }

    public boolean validateBankCredentials(String username, String password) {
        Bank bank = loginBank(username, password);
        return bank != null;
    }
}