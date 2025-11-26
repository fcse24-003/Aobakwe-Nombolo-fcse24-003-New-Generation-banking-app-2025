package controller;

import dao.*;
import service.LoginService;
import util.DBConnection;
import view.MainView;
import javafx.stage.Stage;

public class MainController {
    private MainView mainView;
    private CustomerDao customerDao;
    private AccountDao accountDao;
    private TransactionDao transactionDao;
    private BankDAO bankDao;
    private LoginService loginService;
    private CustomerController customerController;
    private AccountController accountController;
    private BankController bankController;

    public MainController() {
        // Initialize DAOs and controllers
        try {
            customerDao = new CustomerDao();
            accountDao = new AccountDao();
            transactionDao = new TransactionDao();
            bankDao = new BankDAO();
            loginService = new LoginService();

            customerController = new CustomerController();
            accountController = new AccountController();
            bankController = new BankController();

            // Test DB connection
            DBConnection.testConnection();
            System.out.println("DB Connection OK");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Initialization failed: " + e.getMessage());
        }
    }

    public void initializeComponents(Stage primaryStage) {
        try {
            // Initialize JavaFX View with Stage and Controller reference
            mainView = new MainView(primaryStage, this);

            // Show login first
            mainView.showLoginScreen();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Initialization failed: " + e.getMessage());
        }
    }

    // --- Getters for other controllers/views ---
    public CustomerDao getCustomerDao() { return customerDao; }
    public AccountDao getAccountDao() { return accountDao; }
    public TransactionDao getTransactionDao() { return transactionDao; }
    public BankDAO getBankDao() { return bankDao; }
    public LoginService getLoginService() { return loginService; }
    public MainView getMainView() { return mainView; }
    public CustomerController getCustomerController() { return customerController; }
    public AccountController getAccountController() { return accountController; }
    public BankController getBankController() { return bankController; }

    // UI navigation helpers
    public void showCustomerDashboard(String customerId) {
        mainView.showCustomerDashboard(customerId);
    }

    public void showBankDashboard() {
        mainView.showBankDashboard();
    }

    public void showLoginScreen() {
        mainView.showLoginScreen();
    }
}