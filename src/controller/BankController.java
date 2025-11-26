package controller;

import dao.CustomerDao;
import dao.AccountDao;
import dao.TransactionDao;
import model.Customer;
import model.Account;
import model.SavingsAccount;
import model.InvestmentAccount;
import model.ChequeAccount;
import model.Transaction;
import view.BankView;

import java.util.List;
import java.util.Scanner;

public class BankController {

    private CustomerDao customerDAO;
    private AccountDao accountDAO;
    private TransactionDao transactionDAO;
    private BankView view;
    private Scanner sc;

    public BankController() {
        customerDAO = new CustomerDao();
        accountDAO = new AccountDao();
        transactionDAO = new TransactionDao();
        view = new BankView();
        sc = new Scanner(System.in);
    }

    // JavaFX GUI Methods
    public void showBankManagementGUI() {
        refreshAllData();
    }

    public void refreshAllData() {
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            List<Account> accounts = accountDAO.getAllAccounts();
            
            // Log the loaded data
            System.out.println("Loaded " + (customers != null ? customers.size() : 0) + " customers");
            System.out.println("Loaded " + (accounts != null ? accounts.size() : 0) + " accounts");
            
        } catch (Exception e) {
            view.showMessage("Error refreshing data: " + e.getMessage());
        }
    }

    public void addCustomerGUI(String customerId, String firstname, String surname, String contact, String email, String password) {
        try {
            Customer customer = new Customer(customerId, firstname, surname, contact, email, password);
            boolean success = customerDAO.createCustomer(customer);
            if (success) {
                view.showMessage("Customer added successfully!");
                refreshAllData();
            } else {
                view.showMessage("Failed to add customer!");
            }
        } catch (Exception e) {
            view.showMessage("Error: " + e.getMessage());
        }
    }

    // Original console methods (maintained for compatibility)
    public void run() {
        while(true) {
            showMenu();
            int choice = getIntInput();
            try {
                switch (choice) {
                    case 1 -> addCustomer();
                    case 2 -> viewAllCustomers();
                    case 3 -> searchCustomerById();
                    case 4 -> searchCustomerByName();
                    case 5 -> updateCustomer();
                    case 6 -> deleteCustomer();
                    case 7 -> createAccount();
                    case 8 -> viewAllAccounts();
                    case 9 -> searchAccount();
                    case 10 -> deposit();
                    case 11 -> withdraw();
                    case 12 -> viewTransactionHistory();
                    case 13 -> calculateInterest();
                    case 14 -> processCheque();
                    case 0 -> {
                        showMessage("Thank you for using Bank Management System!");
                        return;
                    }
                    default -> showMessage("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                showMessage("Error: " + e.getMessage());
            }
        }
    }

    private void showMenu() {
        System.out.println("\n=== Bank Management System ===");
        System.out.println("1. Add Customer");
        System.out.println("2. View All Customers");
        System.out.println("3. Search Customer by ID");
        System.out.println("4. Search Customer by Name");
        System.out.println("5. Update Customer");
        System.out.println("6. Delete Customer");
        System.out.println("7. Create Account");
        System.out.println("8. View All Accounts");
        System.out.println("9. Search Account");
        System.out.println("10. Deposit");
        System.out.println("11. Withdraw");
        System.out.println("12. View Transaction History");
        System.out.println("13. Calculate Interest");
        System.out.println("14. Process Cheque");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private void addCustomer() {
        System.out.print("Enter customer ID: ");
        String customerId = sc.nextLine();

        System.out.print("Enter first name: ");
        String firstname = sc.nextLine();

        System.out.print("Enter surname: ");
        String surname = sc.nextLine();

        System.out.print("Enter contact: ");
        String contact = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try {
            Customer customer = new Customer(customerId, firstname, surname, contact, email, password);
            boolean success = customerDAO.createCustomer(customer);
            showMessage(success ? "Customer added successfully!" : "Failed to add customer!");
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void viewAllCustomers() {
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            displayCustomers(customers);
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void searchCustomerById() {
        System.out.print("Enter customer ID: ");
        String customerId = sc.nextLine();

        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            displayCustomer(customer);
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void searchCustomerByName() {
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();

        try {
            List<Customer> customers = customerDAO.getCustomerByName(name);
            displayCustomers(customers);
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void updateCustomer() {
        System.out.print("Enter customer ID to update: ");
        String customerId = sc.nextLine();

        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                showMessage("Customer not found!");
                return;
            }

            System.out.print("Enter new first name (current: " + customer.getFirstname() + "): ");
            String firstname = sc.nextLine();

            System.out.print("Enter new surname (current: " + customer.getSurname() + "): ");
            String surname = sc.nextLine();

            System.out.print("Enter new contact (current: " + customer.getContact() + "): ");
            String contact = sc.nextLine();

            System.out.print("Enter new email (current: " + customer.getEmail() + "): ");
            String email = sc.nextLine();

            System.out.print("Enter new password: ");
            String password = sc.nextLine();

            customer.setFirstname(firstname);
            customer.setSurname(surname);
            customer.setContact(contact);
            customer.setEmail(email);
            customer.setPassword(password);

            boolean success = customerDAO.updateCustomer(customer);
            showMessage(success ? "Customer updated successfully!" : "Failed to update customer!");
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void deleteCustomer() {
        System.out.print("Enter customer ID to delete: ");
        String customerId = sc.nextLine();

        try {
            boolean success = customerDAO.deleteCustomer(customerId);
            showMessage(success ? "Customer deleted successfully!" : "Failed to delete customer!");
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void createAccount() {
        System.out.print("Enter customer ID: ");
        String customerId = sc.nextLine();

        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                showMessage("Customer not found!");
                return;
            }

            System.out.print("Enter account number: ");
            String accountNumber = sc.nextLine();

            System.out.print("Enter initial balance: ");
            double balance = getDoubleInput();

            System.out.print("Enter branch: ");
            String branch = sc.nextLine();

            System.out.println("Select account type:");
            System.out.println("1. Savings Account");
            System.out.println("2. Investment Account");
            System.out.println("3. Cheque Account");
            System.out.print("Enter choice: ");
            int accountType = getIntInput();

            boolean success = false;
            switch (accountType) {
                case 1 -> {
                    SavingsAccount account = new SavingsAccount(accountNumber, balance, branch, customer);
                    success = accountDAO.createAccount(account);
                }
                case 2 -> {
                    System.out.print("Enter minimum opening deposit: ");
                    double minDeposit = getDoubleInput();
                    InvestmentAccount account = new InvestmentAccount(accountNumber, balance, branch, customer, minDeposit);
                    success = accountDAO.createAccount(account);
                }
                case 3 -> {
                    System.out.print("Enter employer name: ");
                    String employerName = sc.nextLine();
                    System.out.print("Enter company address: ");
                    String companyAddress = sc.nextLine();
                    ChequeAccount account = new ChequeAccount(accountNumber, balance, branch, customer, employerName, companyAddress);
                    success = accountDAO.createAccount(account);
                }
                default -> {
                    showMessage("Invalid account type!");
                    return;
                }
            }

            showMessage(success ? "Account created successfully!" : "Failed to create account!");
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void viewAllAccounts() {
        try {
            List<Account> accounts = accountDAO.getAllAccounts();
            displayAccounts(accounts);
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void searchAccount() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            displayAccount(account);
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void deposit() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        System.out.print("Enter amount to deposit: ");
        double amount = getDoubleInput();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                showMessage("Account not found!");
                return;
            }

            account.deposit(amount);
            boolean success = accountDAO.updateAccountBalance(accountNumber, account.getBalance());

            if (success) {
                Transaction transaction = new Transaction(
                        "DEPOSIT",
                        "Cash deposit",
                        amount,
                        account,
                        account.getBalance()
                );
                transactionDAO.createTransaction(transaction);
                showMessage("Deposit successful! New balance: $" + account.getBalance());
            } else {
                showMessage("Deposit failed!");
            }
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void withdraw() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        System.out.print("Enter amount to withdraw: ");
        double amount = getDoubleInput();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                showMessage("Account not found!");
                return;
            }

            if (account instanceof ChequeAccount) {
                showMessage("Withdrawals not allowed from cheque accounts!");
                return;
            }

            boolean withdrawalSuccess = account.withdraw(amount);
            if (!withdrawalSuccess) {
                showMessage("Withdrawal failed! Insufficient funds or invalid amount.");
                return;
            }

            boolean success = accountDAO.updateAccountBalance(accountNumber, account.getBalance());

            if (success) {
                Transaction transaction = new Transaction(
                        "WITHDRAWAL",
                        "Cash withdrawal",
                        amount,
                        account,
                        account.getBalance()
                );
                transactionDAO.createTransaction(transaction);
                showMessage("Withdrawal successful! New balance: $" + account.getBalance());
            } else {
                showMessage("Withdrawal failed!");
            }
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void viewTransactionHistory() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        try {
            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountNumber);
            displayTransactions(transactions);
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void calculateInterest() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                showMessage("Account not found!");
                return;
            }

            if (account instanceof ChequeAccount) {
                showMessage("Interest not calculated for cheque accounts!");
                return;
            }

            double oldBalance = account.getBalance();
            account.calculateInterest();

            if (account.getBalance() > oldBalance) {
                double interest = account.getBalance() - oldBalance;
                boolean success = accountDAO.updateAccountBalance(accountNumber, account.getBalance());

                if (success) {
                    Transaction transaction = new Transaction(
                            "INTEREST",
                            "Interest calculation",
                            interest,
                            account,
                            account.getBalance()
                    );
                    transactionDAO.createTransaction(transaction);
                    showMessage("Interest calculated: $" + interest + ". New balance: $" + account.getBalance());
                }
            } else {
                showMessage("No interest calculated.");
            }
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void processCheque() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        System.out.print("Enter cheque amount: ");
        double amount = getDoubleInput();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                showMessage("Account not found!");
                return;
            }

            if (!(account instanceof ChequeAccount)) {
                showMessage("Cheque processing only available for cheque accounts!");
                return;
            }

            ChequeAccount chequeAccount = (ChequeAccount) account;
            chequeAccount.processCheque(amount);

            boolean success = accountDAO.updateAccountBalance(accountNumber, account.getBalance());

            if (success) {
                Transaction transaction = new Transaction(
                        "CHEQUE",
                        "Cheque deposit",
                        amount,
                        account,
                        account.getBalance()
                );
                transactionDAO.createTransaction(transaction);
                showMessage("Cheque processed successfully! New balance: $" + account.getBalance());
            } else {
                showMessage("Cheque processing failed!");
            }
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    // Display methods
    private void displayCustomers(List<Customer> customers) {
        if (customers == null || customers.isEmpty()) {
            showMessage("No customers found.");
            return;
        }
        System.out.println("\n=== Customer List ===");
        for (Customer customer : customers) {
            displayCustomer(customer);
        }
    }

    private void displayCustomer(Customer customer) {
        if (customer == null) {
            showMessage("Customer not found!");
            return;
        }
        System.out.println("Customer ID: " + customer.getCustomerId());
        System.out.println("Name: " + customer.getFirstname() + " " + customer.getSurname());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("Contact: " + customer.getContact());
        System.out.println("Person ID: " + (customer.getPersonId() != null ? customer.getPersonId() : "N/A"));
        System.out.println("------------------------");
    }

    private void displayAccounts(List<Account> accounts) {
        if (accounts == null || accounts.isEmpty()) {
            showMessage("No accounts found.");
            return;
        }
        System.out.println("\n=== Account List ===");
        for (Account account : accounts) {
            displayAccount(account);
        }
    }

    private void displayAccount(Account account) {
        if (account == null) {
            showMessage("Account not found!");
            return;
        }
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Type: " + account.getClass().getSimpleName());
        System.out.println("Balance: $" + account.getBalance());
        System.out.println("Branch: " + account.getBranch());
        System.out.println("Owner: " + account.getOwner().getFullName());
        System.out.println("------------------------");
    }

    private void displayTransactions(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            showMessage("No transactions found.");
            return;
        }
        System.out.println("\n=== Transaction History ===");
        for (Transaction transaction : transactions) {
            System.out.println("ID: " + transaction.getTransactionId());
            System.out.println("Type: " + transaction.getType());
            System.out.println("Description: " + transaction.getDescription());
            System.out.println("Amount: $" + transaction.getAmount());
            System.out.println("Date: " + transaction.getDate());
            System.out.println("Balance: $" + transaction.getResultingBalance());
            System.out.println("------------------------");
        }
    }

    private void showMessage(String message) {
        System.out.println(message);
    }

    public BankView getView() {
        return view;
    }

    // Utility methods for input handling
    private int getIntInput() {
        try {
            int input = sc.nextInt();
            sc.nextLine(); // consume newline
            return input;
        } catch (Exception e) {
            sc.nextLine(); // clear invalid input
            return -1;
        }
    }

    private double getDoubleInput() {
        try {
            double input = sc.nextDouble();
            sc.nextLine(); // consume newline
            return input;
        } catch (Exception e) {
            sc.nextLine(); // clear invalid input
            return -1;
        }
    }
}