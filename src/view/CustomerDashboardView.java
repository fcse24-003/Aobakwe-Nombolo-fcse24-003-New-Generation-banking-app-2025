package view;

import dao.*;
import model.*;
import javafx.scene.control.Alert;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

public class CustomerDashboardView {
    private MainView mainView;
    private String customerId;
    private BorderPane view;
    private CustomerDao customerDao;
    private AccountDao accountDao;
    private TransactionDao transactionDao;

    private TabPane tabPane;
    private ObservableList<AccountTableModel> accountData;
    private ObservableList<TransactionTableModel> transactionData;

    public CustomerDashboardView(MainView mainView, String customerId) {
        this.mainView = mainView;
        this.customerId = customerId;
        this.customerDao = new CustomerDao();
        this.accountDao = new AccountDao();
        this.transactionDao = new TransactionDao();
        this.accountData = FXCollections.observableArrayList();
        this.transactionData = FXCollections.observableArrayList();
        createView();
        loadCustomerData();
    }

    private void createView() {
        view = new BorderPane();
        view.setTop(createHeader());
        view.setCenter(createContent());
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white;");

        Customer customer = customerDao.getCustomerById(customerId);
        String customerName = customer != null ? customer.getFullName() : "Customer";

        Label welcomeLabel = new Label("Welcome, " + customerName);
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        welcomeLabel.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> mainView.showLoginScreen());

        header.getChildren().addAll(welcomeLabel, spacer, logoutButton);

        return header;
    }

    private TabPane createContent() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab accountsTab = createAccountsTab();
        Tab transactionsTab = createTransactionsTab();
        Tab transferTab = createTransferTab();
        Tab profileTab = createProfileTab();

        tabPane.getTabs().addAll(accountsTab, transactionsTab, transferTab, profileTab);

        return tabPane;
    }

    private Tab createAccountsTab() {
        Tab tab = new Tab("My Accounts");
        tab.setClosable(false);

        VBox content = new VBox(15);
        content.setPadding(new Insets(15));

        Label titleLabel = new Label("My Accounts");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Accounts Table
        TableView<AccountTableModel> accountsTable = new TableView<>();
        accountsTable.setItems(accountData);
        accountsTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<AccountTableModel, String> accountNumberCol = new TableColumn<>("Account Number");
        accountNumberCol.setCellValueFactory(cellData -> cellData.getValue().accountNumberProperty());
        accountNumberCol.setMinWidth(150);

        TableColumn<AccountTableModel, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
        typeCol.setMinWidth(120);

        TableColumn<AccountTableModel, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(cellData -> cellData.getValue().balanceProperty());
        balanceCol.setMinWidth(120);

        TableColumn<AccountTableModel, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(cellData -> cellData.getValue().branchProperty());
        branchCol.setMinWidth(120);

        // FIXED: Add columns individually to avoid generic array creation warning
        accountsTable.getColumns().add(accountNumberCol);
        accountsTable.getColumns().add(typeCol);
        accountsTable.getColumns().add(balanceCol);
        accountsTable.getColumns().add(branchCol);

        VBox.setVgrow(accountsTable, Priority.ALWAYS);

        // Action buttons
        HBox buttonBox = new HBox(10);
        Button refreshButton = new Button("Refresh Accounts");
        Button viewDetailsButton = new Button("View Account Details");

        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        viewDetailsButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

        refreshButton.setOnAction(e -> refreshAccounts());
        viewDetailsButton.setOnAction(e -> {
            AccountTableModel selectedAccount = accountsTable.getSelectionModel().getSelectedItem();
            viewAccountDetails(selectedAccount);
        });

        buttonBox.getChildren().addAll(refreshButton, viewDetailsButton);

        content.getChildren().addAll(titleLabel, accountsTable, buttonBox);
        tab.setContent(content);

        return tab;
    }

    private Tab createTransactionsTab() {
        Tab tab = new Tab("Transactions");
        tab.setClosable(false);

        VBox content = new VBox(15);
        content.setPadding(new Insets(15));

        Label titleLabel = new Label("Transaction History");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Account selector
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        ComboBox<String> accountSelector = new ComboBox<>();
        accountSelector.setPromptText("Select Account");
        accountSelector.setMinWidth(200);

        // Populate account selector
        refreshAccountSelector(accountSelector);

        Button filterButton = new Button("Load Transactions");
        filterButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        filterButton.setOnAction(e -> {
            String selectedAccount = accountSelector.getValue();
            if (selectedAccount != null) {
                loadTransactions(selectedAccount);
            } else {
                showAlert(Alert.AlertType.WARNING, "Please select an account");
            }
        });

        filterBox.getChildren().addAll(
                new Label("Account:"), accountSelector,
                filterButton
        );

        // Transactions Table
        TableView<TransactionTableModel> transactionsTable = new TableView<>();
        transactionsTable.setItems(transactionData);
        transactionsTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<TransactionTableModel, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
        dateCol.setMinWidth(150);

        TableColumn<TransactionTableModel, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
        typeCol.setMinWidth(120);

        TableColumn<TransactionTableModel, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(cellData -> cellData.getValue().descriptionProperty());
        descriptionCol.setMinWidth(200);

        TableColumn<TransactionTableModel, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cellData -> cellData.getValue().amountProperty());
        amountCol.setMinWidth(120);

        TableColumn<TransactionTableModel, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(cellData -> cellData.getValue().balanceProperty());
        balanceCol.setMinWidth(120);

        // FIXED: Add columns individually to avoid generic array creation warning
        transactionsTable.getColumns().add(dateCol);
        transactionsTable.getColumns().add(typeCol);
        transactionsTable.getColumns().add(descriptionCol);
        transactionsTable.getColumns().add(amountCol);
        transactionsTable.getColumns().add(balanceCol);

        VBox.setVgrow(transactionsTable, Priority.ALWAYS);

        content.getChildren().addAll(titleLabel, filterBox, transactionsTable);
        tab.setContent(content);

        return tab;
    }

    private Tab createTransferTab() {
        Tab tab = new Tab("Transfer Funds");
        tab.setClosable(false);

        VBox content = new VBox(15);
        content.setPadding(new Insets(15));
        content.setMaxWidth(500);

        Label titleLabel = new Label("Transfer Funds Between Accounts");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane form = new GridPane();
        form.setVgap(15);
        form.setHgap(10);
        form.setPadding(new Insets(10));

        ComboBox<String> fromAccount = new ComboBox<>();
        fromAccount.setPromptText("Select Source Account");

        TextField toAccountField = new TextField();
        toAccountField.setPromptText("Enter Destination Account Number");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter Amount");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Transfer Description");
        descriptionArea.setPrefRowCount(3);

        // Populate from account selector
        refreshAccountSelector(fromAccount);

        form.add(new Label("From Account:"), 0, 0);
        form.add(fromAccount, 1, 0);
        form.add(new Label("To Account:"), 0, 1);
        form.add(toAccountField, 1, 1);
        form.add(new Label("Amount:"), 0, 2);
        form.add(amountField, 1, 2);
        form.add(new Label("Description:"), 0, 3);
        form.add(descriptionArea, 1, 3);

        Button transferButton = new Button("Transfer Funds");
        transferButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        transferButton.setMaxWidth(Double.MAX_VALUE);

        transferButton.setOnAction(e -> handleTransfer(
                fromAccount.getValue(),
                toAccountField.getText(),
                amountField.getText(),
                descriptionArea.getText()
        ));

        // Clear form button
        Button clearButton = new Button("Clear Form");
        clearButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setOnAction(e -> {
            fromAccount.setValue(null);
            toAccountField.clear();
            amountField.clear();
            descriptionArea.clear();
        });

        VBox buttonsBox = new VBox(10, transferButton, clearButton);

        content.getChildren().addAll(titleLabel, form, buttonsBox);
        tab.setContent(content);

        return tab;
    }

    private Tab createProfileTab() {
        Tab tab = new Tab("My Profile");
        tab.setClosable(false);

        VBox content = new VBox(15);
        content.setPadding(new Insets(15));
        content.setMaxWidth(500);

        Label titleLabel = new Label("My Profile Information");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Load customer data
        Customer customer = customerDao.getCustomerById(customerId);

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);
        form.setPadding(new Insets(10));

        TextField customerIdField = new TextField(customerId);
        customerIdField.setEditable(false);

        TextField firstNameField = new TextField();
        firstNameField.setText(customer != null ? customer.getFirstname() : "");
        firstNameField.setPromptText("First Name");

        TextField lastNameField = new TextField();
        lastNameField.setText(customer != null ? customer.getSurname() : "");
        lastNameField.setPromptText("Last Name");

        TextField emailField = new TextField();
        emailField.setText(customer != null ? customer.getEmail() : "");
        emailField.setPromptText("Email Address");

        TextField phoneField = new TextField();
        phoneField.setText(customer != null ? customer.getContact() : "");
        phoneField.setPromptText("Phone Number");

        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current Password");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm New Password");

        form.add(new Label("Customer ID:"), 0, 0);
        form.add(customerIdField, 1, 0);
        form.add(new Label("First Name:"), 0, 1);
        form.add(firstNameField, 1, 1);
        form.add(new Label("Last Name:"), 0, 2);
        form.add(lastNameField, 1, 2);
        form.add(new Label("Email:"), 0, 3);
        form.add(emailField, 1, 3);
        form.add(new Label("Phone:"), 0, 4);
        form.add(phoneField, 1, 4);
        form.add(new Label("Current Password:"), 0, 5);
        form.add(currentPasswordField, 1, 5);
        form.add(new Label("New Password:"), 0, 6);
        form.add(newPasswordField, 1, 6);
        form.add(new Label("Confirm Password:"), 0, 7);
        form.add(confirmPasswordField, 1, 7);

        HBox buttonBox = new HBox(10);
        Button updateButton = new Button("Update Profile");
        Button changePasswordButton = new Button("Change Password");
        Button refreshButton = new Button("Refresh");

        updateButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        changePasswordButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        refreshButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");

        updateButton.setOnAction(e -> updateProfile(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                phoneField.getText()
        ));

        changePasswordButton.setOnAction(e -> changePassword(
                currentPasswordField.getText(),
                newPasswordField.getText(),
                confirmPasswordField.getText()
        ));

        refreshButton.setOnAction(e -> {
            Customer refreshedCustomer = customerDao.getCustomerById(customerId);
            if (refreshedCustomer != null) {
                firstNameField.setText(refreshedCustomer.getFirstname());
                lastNameField.setText(refreshedCustomer.getSurname());
                emailField.setText(refreshedCustomer.getEmail());
                phoneField.setText(refreshedCustomer.getContact());
            }
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
        });

        buttonBox.getChildren().addAll(updateButton, changePasswordButton, refreshButton);

        content.getChildren().addAll(titleLabel, form, buttonBox);
        tab.setContent(content);

        return tab;
    }

    private void loadCustomerData() {
        refreshAccounts();
    }

    private void refreshAccounts() {
        accountData.clear();
        List<Account> accounts = accountDao.getAccountsByCustomerId(customerId);

        for (Account account : accounts) {
            String accountType = account.getClass().getSimpleName();
            String balance = String.format("P%,.2f", account.getBalance());
            accountData.add(new AccountTableModel(
                    account.getAccountNumber(),
                    accountType,
                    balance,
                    account.getBranch()
            ));
        }

        if (accounts.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No accounts found for this customer");
        }
    }

    private void refreshAccountSelector(ComboBox<String> accountSelector) {
        accountSelector.getItems().clear();
        List<Account> accounts = accountDao.getAccountsByCustomerId(customerId);
        for (Account account : accounts) {
            accountSelector.getItems().add(account.getAccountNumber());
        }
        
        if (!accounts.isEmpty() && accountSelector.getItems().size() == 1) {
            accountSelector.setValue(accountSelector.getItems().get(0));
        }
    }

    private void loadTransactions(String accountNumber) {
        transactionData.clear();
        List<Transaction> transactions = transactionDao.getTransactionsByAccountNumber(accountNumber);

        for (Transaction transaction : transactions) {
            String date = transaction.getDate().toString();
            String amount = String.format("P%,.2f", transaction.getAmount());
            String balance = String.format("P%,.2f", transaction.getResultingBalance());

            transactionData.add(new TransactionTableModel(
                    date,
                    transaction.getType(),
                    transaction.getDescription(),
                    amount,
                    balance
            ));
        }

        if (transactions.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No transactions found for this account");
        }
    }

    private void viewAccountDetails(AccountTableModel account) {
        if (account != null) {
            Account fullAccount = accountDao.getAccountByNumber(account.getAccountNumber());
            if (fullAccount != null) {
                StringBuilder details = new StringBuilder();
                details.append("Account Number: ").append(fullAccount.getAccountNumber()).append("\n");
                details.append("Type: ").append(fullAccount.getClass().getSimpleName()).append("\n");
                details.append("Balance: P").append(String.format("%,.2f", fullAccount.getBalance())).append("\n");
                details.append("Branch: ").append(fullAccount.getBranch()).append("\n");
                details.append("Owner: ").append(fullAccount.getOwner().getFullName());

                if (fullAccount instanceof InvestmentAccount) {
                    details.append("\nMinimum Deposit: P").append(String.format("%,.2f",
                            ((InvestmentAccount) fullAccount).getMinOpeningDeposit()));
                } else if (fullAccount instanceof ChequeAccount) {
                    details.append("\nEmployer: ").append(((ChequeAccount) fullAccount).getEmployerName());
                }

                showAlert(Alert.AlertType.INFORMATION, details.toString());
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Please select an account to view details");
        }
    }

    private void handleTransfer(String fromAccount, String toAccount, String amount, String description) {
        if (fromAccount == null || toAccount == null || toAccount.isEmpty() || amount.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all required fields");
            return;
        }

        try {
            double transferAmount = Double.parseDouble(amount);
            if (transferAmount <= 0) {
                showAlert(Alert.AlertType.ERROR, "Transfer amount must be greater than zero");
                return;
            }

            if (fromAccount.equals(toAccount)) {
                showAlert(Alert.AlertType.ERROR, "Cannot transfer to the same account");
                return;
            }

            // Verify account ownership
            if (!customerDao.verifyAccountOwnership(customerId, fromAccount)) {
                showAlert(Alert.AlertType.ERROR, "You don't own the source account");
                return;
            }

            // Check if destination account exists
            if (!accountDao.accountExists(toAccount)) {
                showAlert(Alert.AlertType.ERROR, "Destination account does not exist");
                return;
            }

            // Perform transfer
            boolean success = accountDao.transferMoney(fromAccount, toAccount, transferAmount, description);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Transfer successful!\n" +
                                "Amount: P" + String.format("%,.2f", transferAmount) + "\n" +
                                "From: " + fromAccount + "\n" +
                                "To: " + toAccount + "\n" +
                                "Description: " + description);

                // Refresh accounts to show updated balances
                refreshAccounts();
            } else {
                showAlert(Alert.AlertType.ERROR, "Transfer failed. Please check your balance and try again.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Please enter a valid numeric amount");
        }
    }

    private void updateProfile(String firstName, String lastName, String email, String phone) {
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all required fields");
            return;
        }

        Customer customer = customerDao.getCustomerById(customerId);
        if (customer != null) {
            customer.setFirstname(firstName);
            customer.setSurname(lastName);
            customer.setEmail(email);
            customer.setContact(phone);

            boolean success = customerDao.updateCustomer(customer);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Profile updated successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Failed to update profile");
            }
        }
    }

    private void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all password fields");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showAlert(Alert.AlertType.ERROR, "New passwords do not match");
            return;
        }

        if (newPassword.length() < 6) {
            showAlert(Alert.AlertType.ERROR, "New password must be at least 6 characters long");
            return;
        }

        // Verify current password
        Customer customer = customerDao.loginCustomer(customerId, currentPassword);
        if (customer == null) {
            showAlert(Alert.AlertType.ERROR, "Current password is incorrect");
            return;
        }

        boolean success = customerDao.updateCustomerPassword(customerId, newPassword);
        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Password changed successfully!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to change password");
        }
    }

    private void showAlert(Alert.AlertType alertType, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(alertType.toString());
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() {
        return view;
    }

    // Data model classes with JavaFX properties
    public static class AccountTableModel {
        private final SimpleStringProperty accountNumber;
        private final SimpleStringProperty type;
        private final SimpleStringProperty balance;
        private final SimpleStringProperty branch;

        public AccountTableModel(String accountNumber, String type, String balance, String branch) {
            this.accountNumber = new SimpleStringProperty(accountNumber);
            this.type = new SimpleStringProperty(type);
            this.balance = new SimpleStringProperty(balance);
            this.branch = new SimpleStringProperty(branch);
        }

        public String getAccountNumber() { return accountNumber.get(); }
        public SimpleStringProperty accountNumberProperty() { return accountNumber; }

        public String getType() { return type.get(); }
        public SimpleStringProperty typeProperty() { return type; }

        public String getBalance() { return balance.get(); }
        public SimpleStringProperty balanceProperty() { return balance; }

        public String getBranch() { return branch.get(); }
        public SimpleStringProperty branchProperty() { return branch; }
    }

    public static class TransactionTableModel {
        private final SimpleStringProperty date;
        private final SimpleStringProperty type;
        private final SimpleStringProperty description;
        private final SimpleStringProperty amount;
        private final SimpleStringProperty balance;

        public TransactionTableModel(String date, String type, String description, String amount, String balance) {
            this.date = new SimpleStringProperty(date);
            this.type = new SimpleStringProperty(type);
            this.description = new SimpleStringProperty(description);
            this.amount = new SimpleStringProperty(amount);
            this.balance = new SimpleStringProperty(balance);
        }

        public String getDate() { return date.get(); }
        public SimpleStringProperty dateProperty() { return date; }

        public String getType() { return type.get(); }
        public SimpleStringProperty typeProperty() { return type; }

        public String getDescription() { return description.get(); }
        public SimpleStringProperty descriptionProperty() { return description; }

        public String getAmount() { return amount.get(); }
        public SimpleStringProperty amountProperty() { return amount; }

        public String getBalance() { return balance.get(); }
        public SimpleStringProperty balanceProperty() { return balance; }
    }
}