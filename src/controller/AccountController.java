package controller;

import dao.AccountDao;
import dao.CustomerDao;
import dao.TransactionDao;
import model.*;
import view.AccountView;

import java.util.List;
import java.util.Scanner;

public class AccountController {

    private final AccountDao accountDAO;
    private final CustomerDao customerDAO;
    private final TransactionDao transactionDAO;
    private final AccountView view;
    private final Scanner sc;

    public AccountController() {
        accountDAO = new AccountDao();
        customerDAO = new CustomerDao();
        transactionDAO = new TransactionDao();
        view = new AccountView();
        sc = new Scanner(System.in);
        setupEventHandlers();
    }

    private void setupEventHandlers() {
        // Setup event handlers for JavaFX view
        // These would be connected to buttons in the AccountView
    }

    public void run() {
        while(true) {
            System.out.println("\n=== Account Management ===");
            System.out.println("1. Create Account");
            System.out.println("2. View All Accounts");
            System.out.println("3. Search Account");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. View Transaction History");
            System.out.println("7. Calculate Interest");
            System.out.println("8. Process Cheque");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");

            int choice = getIntInput();

            try {
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> viewAllAccounts();
                    case 3 -> searchAccount();
                    case 4 -> deposit();
                    case 5 -> withdraw();
                    case 6 -> viewTransactionHistory();
                    case 7 -> calculateInterest();
                    case 8 -> processCheque();
                    case 0 -> {
                        System.out.println("Returning to main menu...");
                        return;
                    }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // JavaFX GUI Methods
    public void showAccountManagementGUI() {
        refreshAccountData();
    }

    public void createAccountGUI(String customerId, String accountNumber, double balance,
                                 String branch, String accountType, String... additionalParams) {
        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                view.showMessage("Customer not found!");
                return;
            }

            boolean success = false;
            switch (accountType) {
                case "SAVINGS" -> {
                    SavingsAccount account = new SavingsAccount(accountNumber, balance, branch, customer);
                    success = accountDAO.createAccount(account);
                }
                case "INVESTMENT" -> {
                    double minDeposit = Double.parseDouble(additionalParams[0]);
                    InvestmentAccount account = new InvestmentAccount(accountNumber, balance, branch, customer, minDeposit);
                    success = accountDAO.createAccount(account);
                }
                case "CHEQUE" -> {
                    String employerName = additionalParams[0];
                    String companyAddress = additionalParams[1];
                    ChequeAccount account = new ChequeAccount(accountNumber, balance, branch, customer, employerName, companyAddress);
                    success = accountDAO.createAccount(account);
                }
            }

            if (success) {
                view.showMessage("Account created successfully!");
                refreshAccountData();
            } else {
                view.showMessage("Failed to create account!");
            }
        } catch (Exception e) {
            view.showMessage("Error: " + e.getMessage());
        }
    }

    public void depositGUI(String accountNumber, double amount) {
        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                view.showMessage("Account not found!");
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
                view.showMessage("Deposit successful! New balance: $" + account.getBalance());
                refreshAccountData();
            } else {
                view.showMessage("Deposit failed!");
            }
        } catch (Exception e) {
            view.showMessage("Error: " + e.getMessage());
        }
    }

    public void withdrawGUI(String accountNumber, double amount) {
        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                view.showMessage("Account not found!");
                return;
            }

            if (account instanceof ChequeAccount) {
                view.showMessage("Withdrawals not allowed from cheque accounts!");
                return;
            }

            boolean withdrawalSuccess = account.withdraw(amount);
            if (!withdrawalSuccess) {
                view.showMessage("Withdrawal failed! Insufficient funds or invalid amount.");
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
                view.showMessage("Withdrawal successful! New balance: $" + account.getBalance());
                refreshAccountData();
            } else {
                view.showMessage("Withdrawal failed!");
            }
        } catch (Exception e) {
            view.showMessage("Error: " + e.getMessage());
        }
    }

    public void refreshAccountData() {
        try {
            List<Account> accounts = accountDAO.getAllAccounts();
            view.displayAccounts(accounts);

            // Also refresh transactions for the first account or selected account
            if (accounts != null && !accounts.isEmpty()) {
                List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accounts.get(0).getAccountNumber());
                view.displayTransactions(transactions);
            }
        } catch (Exception e) {
            view.showMessage("Error refreshing account data: " + e.getMessage());
        }
    }

    // Original console methods (keep these for compatibility)
    private void createAccount() {
        System.out.print("Enter customer ID: ");
        String customerId = sc.nextLine();

        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null) {
            System.out.println("Customer not found!");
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
        try {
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
                    System.out.println("Invalid account type!");
                    return;
                }
            }

            System.out.println(success ? "Account created successfully!" : "Failed to create account!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllAccounts() {
        try {
            List<Account> accounts = accountDAO.getAllAccounts();
            if (accounts == null || accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return;
            }
            System.out.println("\n=== Account List ===");
            for (Account account : accounts) {
                displayAccountConsole(account);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchAccount() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account != null) {
                displayAccountConsole(account);
            } else {
                System.out.println("Account not found!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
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
                System.out.println("Account not found!");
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
                System.out.println("Deposit successful! New balance: $" + account.getBalance());
            } else {
                System.out.println("Deposit failed!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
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
                System.out.println("Account not found!");
                return;
            }

            if (account instanceof ChequeAccount) {
                System.out.println("Withdrawals not allowed from cheque accounts!");
                return;
            }

            boolean withdrawalSuccess = account.withdraw(amount);
            if (!withdrawalSuccess) {
                System.out.println("Withdrawal failed! Insufficient funds or invalid amount.");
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
                System.out.println("Withdrawal successful! New balance: $" + account.getBalance());
            } else {
                System.out.println("Withdrawal failed!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewTransactionHistory() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        try {
            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountNumber);
            if (transactions == null || transactions.isEmpty()) {
                System.out.println("No transactions found.");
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
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void calculateInterest() {
        System.out.print("Enter account number: ");
        String accountNumber = sc.nextLine();

        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                System.out.println("Account not found!");
                return;
            }

            if (account instanceof ChequeAccount) {
                System.out.println("Interest not calculated for cheque accounts!");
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
                    System.out.println("Interest calculated: $" + interest + ". New balance: $" + account.getBalance());
                }
            } else {
                System.out.println("No interest calculated.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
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
                System.out.println("Account not found!");
                return;
            }

            if (!(account instanceof ChequeAccount)) {
                System.out.println("Cheque processing only available for cheque accounts!");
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
                System.out.println("Cheque processed successfully! New balance: $" + account.getBalance());
            } else {
                System.out.println("Cheque processing failed!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Helper method for console display
    private void displayAccountConsole(Account account) {
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }

        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Type: " + account.getClass().getSimpleName());
        System.out.println("Balance: $" + account.getBalance());
        System.out.println("Branch: " + account.getBranch());
        System.out.println("Owner: " + account.getOwner().getFullName());
        System.out.println("------------------------");
    }

    // Public methods for other controllers
    public Account getAccount(String accountNumber) {
        try {
            return accountDAO.getAccountByNumber(accountNumber);
        } catch (Exception e) {
            System.out.println("Error getting account: " + e.getMessage());
            return null;
        }
    }

    public List<Account> getCustomerAccounts(String customerId) {
        try {
            return accountDAO.getAccountsByCustomerId(customerId);
        } catch (Exception e) {
            System.out.println("Error getting customer accounts: " + e.getMessage());
            return null;
        }
    }

    public AccountView getView() {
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