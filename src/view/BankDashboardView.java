package view;

import dao.*;
import model.*;
import service.LoginService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

public class BankDashboardView {
    private BorderPane view;
    private final MainView mainView;

    private final CustomerDao customerDao;
    private final AccountDao accountDao;
    private final TransactionDao transactionDao;
    @SuppressWarnings("unused") // Field is used in constructor
    private final LoginService loginService;

    private final ObservableList<Customer> customerData = FXCollections.observableArrayList();
    private ObservableList<Account> accountData = FXCollections.observableArrayList();
    private ObservableList<Transaction> transactionData = FXCollections.observableArrayList();

    private TableView<Customer> customerTable;
    private TableView<Account> accountTable;
    private TableView<Transaction> transactionTable;

    // Track current selections
    private Customer selectedCustomer;
    private Account selectedAccount;

    public BankDashboardView(MainView mainView) {
        this.mainView = mainView;
        this.customerDao = new CustomerDao();
        this.accountDao = new AccountDao();
        this.transactionDao = new TransactionDao();
        this.loginService = new LoginService();
        initializeView();
        loadCustomerData();
    }

    public BorderPane getView() {
        return view;
    }

    private void initializeView() {
        view = new BorderPane();
        view.setPadding(new Insets(10));

        // --- Title ---
        Label title = new Label("Bank Staff Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        view.setTop(title);
        BorderPane.setMargin(title, new Insets(0, 0, 10, 0));

        // --- Customer Table ---
        customerTable = createCustomerTable();

        // --- Account Table ---
        accountTable = createAccountTable();

        // --- Transaction Table ---
        transactionTable = createTransactionTable();

        // --- SplitPane for tables ---
        SplitPane splitPane1 = new SplitPane(customerTable, accountTable);
        splitPane1.setDividerPositions(0.5);

        SplitPane mainSplitPane = new SplitPane(splitPane1, transactionTable);
        mainSplitPane.setDividerPositions(0.7);

        view.setCenter(mainSplitPane);

        // --- Buttons ---
        Button refreshBtn = new Button("Refresh Data");
        Button addCustomerBtn = new Button("Add Customer");
        Button editCustomerBtn = new Button("Edit Customer");
        Button deleteCustomerBtn = new Button("Delete Customer");

        Button addAccountBtn = new Button("Add Account");
        Button depositBtn = new Button("Deposit");
        Button withdrawBtn = new Button("Withdraw");
        Button transferBtn = new Button("Transfer Funds");
        Button calculateInterestBtn = new Button("Calculate Monthly Interest");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> mainView.showLoginScreen());

        HBox buttons = new HBox(10, refreshBtn, addCustomerBtn, editCustomerBtn, deleteCustomerBtn,
                addAccountBtn, depositBtn, withdrawBtn, transferBtn, calculateInterestBtn, logoutBtn);
        buttons.setPadding(new Insets(10));
        view.setBottom(buttons);

        // --- Button Actions ---
        refreshBtn.setOnAction(e -> refreshData());
        addCustomerBtn.setOnAction(e -> addCustomer());
        editCustomerBtn.setOnAction(e -> editCustomer());
        deleteCustomerBtn.setOnAction(e -> deleteCustomer());

        addAccountBtn.setOnAction(e -> addAccount());
        depositBtn.setOnAction(e -> depositMoney());
        withdrawBtn.setOnAction(e -> withdrawMoney());
        transferBtn.setOnAction(e -> transferMoney());
        calculateInterestBtn.setOnAction(e -> calculateMonthlyInterest());

        // --- Customer selection updates accounts ---
        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedCustomer = newSel;
                loadCustomerAccounts(newSel.getCustomerId());
                transactionData.clear();
            } else {
                selectedCustomer = null;
                accountData.clear();
                transactionData.clear();
            }
        });

        // --- Account selection updates transactions ---
        accountTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedAccount = newSel;
                loadAccountTransactions(newSel.getAccountNumber());
            } else {
                selectedAccount = null;
                transactionData.clear();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private TableView<Customer> createCustomerTable() {
        TableView<Customer> table = new TableView<>();

        TableColumn<Customer, String> idCol = new TableColumn<>("Customer ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCustomerId()));

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));

        TableColumn<Customer, String> contactCol = new TableColumn<>("Contact");
        contactCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getContact()));

        TableColumn<Customer, String> personIdCol = new TableColumn<>("Person ID");
        personIdCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPersonId() != null ? data.getValue().getPersonId() : "N/A"));

        table.getColumns().addAll(idCol, nameCol, emailCol, contactCol, personIdCol);
        table.setItems(customerData);

        return table;
    }

    @SuppressWarnings("unchecked")
    private TableView<Account> createAccountTable() {
        TableView<Account> table = new TableView<>();

        TableColumn<Account, String> accNumCol = new TableColumn<>("Account Number");
        accNumCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAccountNumber()));

        TableColumn<Account, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClass().getSimpleName()));

        TableColumn<Account, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(data -> new SimpleStringProperty(String.format("P%,.2f", data.getValue().getBalance())));

        TableColumn<Account, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBranch()));

        TableColumn<Account, String> customerCol = new TableColumn<>("Customer ID");
        customerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOwner().getCustomerId()));

        table.getColumns().addAll(accNumCol, typeCol, balanceCol, branchCol, customerCol);
        table.setItems(accountData);

        return table;
    }

    @SuppressWarnings("unchecked")
    private TableView<Transaction> createTransactionTable() {
        TableView<Transaction> table = new TableView<>();

        TableColumn<Transaction, String> txnIdCol = new TableColumn<>("Transaction ID");
        txnIdCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTransactionId()));

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));

        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> new SimpleStringProperty(String.format("P%,.2f", data.getValue().getAmount())));

        TableColumn<Transaction, String> balanceAfterCol = new TableColumn<>("Balance After");
        balanceAfterCol.setCellValueFactory(data -> new SimpleStringProperty(String.format("P%,.2f", data.getValue().getResultingBalance())));

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(dateFormat.format(data.getValue().getDate())));

        TableColumn<Transaction, String> accountCol = new TableColumn<>("Account");
        accountCol.setCellValueFactory(data -> {
            Account account = data.getValue().getAccount();
            if (account != null) {
                return new SimpleStringProperty(account.getAccountNumber());
            } else {
                return new SimpleStringProperty("N/A");
            }
        });

        table.getColumns().addAll(txnIdCol, typeCol, descCol, amountCol, balanceAfterCol, dateCol, accountCol);
        table.setItems(transactionData);

        return table;
    }

    // ------------------- Data Loading Methods -------------------
    private void loadCustomerData() {
        try {
            customerData.clear();
            List<Customer> customers = customerDao.getAllCustomers();
            if (customers != null) {
                customerData.addAll(customers);
            }

            // Clear other tables when loading customers
            accountData.clear();
            transactionData.clear();
            selectedCustomer = null;
            selectedAccount = null;
        } catch (Exception e) {
            showAlert("Error", "Failed to load customer data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadCustomerAccounts(String customerId) {
        try {
            accountData.clear();
            List<Account> accounts = accountDao.getAccountsByCustomerId(customerId);
            if (accounts != null) {
                accountData.addAll(accounts);
            }
            transactionData.clear();
            selectedAccount = null;
        } catch (Exception e) {
            showAlert("Error", "Failed to load customer accounts: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadAccountTransactions(String accountNumber) {
        try {
            transactionData.clear();
            List<Transaction> transactions = transactionDao.getTransactionsByAccountNumber(accountNumber);
            if (transactions != null) {
                transactionData.addAll(transactions);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load account transactions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshData() {
        try {
            // Store current selections
            String previouslySelectedCustomerId = selectedCustomer != null ? selectedCustomer.getCustomerId() : null;
            String previouslySelectedAccountNumber = selectedAccount != null ? selectedAccount.getAccountNumber() : null;

            // Reload all data
            loadCustomerData();

            // Restore selections if they still exist
            if (previouslySelectedCustomerId != null) {
                for (Customer customer : customerData) {
                    if (customer.getCustomerId().equals(previouslySelectedCustomerId)) {
                        customerTable.getSelectionModel().select(customer);
                        selectedCustomer = customer;
                        loadCustomerAccounts(customer.getCustomerId());

                        // Restore account selection if possible
                        if (previouslySelectedAccountNumber != null) {
                            for (Account account : accountData) {
                                if (account.getAccountNumber().equals(previouslySelectedAccountNumber)) {
                                    accountTable.getSelectionModel().select(account);
                                    selectedAccount = account;
                                    loadAccountTransactions(account.getAccountNumber());
                                    break;
                                }
                            }
                        }
                        break;
                    }
                }
            }

            showAlert("Success", "Data refreshed successfully!");
        } catch (Exception e) {
            showAlert("Error", "Error refreshing data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ------------------- Monthly Interest Calculation -------------------
    private void calculateMonthlyInterest() {
        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Monthly Interest Calculation");
        confirm.setHeaderText("Calculate Monthly Interest");
        confirm.setContentText("This will calculate and apply monthly interest to all eligible accounts:\n\n" +
                "• Investment Accounts: 5% monthly interest\n" +
                "• Savings Accounts: 0.05% monthly interest\n" +
                "• Cheque Accounts: No interest\n\n" +
                "Do you want to proceed?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            performInterestCalculation();
        }
    }

    private void performInterestCalculation() {
        try {
            List<Account> allAccounts = accountDao.getAllAccounts();
            int processedAccounts = 0;
            int successfulCalculations = 0;
            double totalInterestPaid = 0.0;
            int investmentAccounts = 0;
            int savingsAccounts = 0;
            int chequeAccounts = 0;

            for (Account account : allAccounts) {
                processedAccounts++;
                double interest = 0.0;
                String description = "";

                if (account instanceof InvestmentAccount) {
                    interest = account.getBalance() * 0.05; // 5% monthly
                    description = "Monthly Interest (5%)";
                    investmentAccounts++;
                } else if (account instanceof SavingsAccount) {
                    interest = account.getBalance() * 0.0005; // 0.05% monthly
                    description = "Monthly Interest (0.05%)";
                    savingsAccounts++;
                } else if (account instanceof ChequeAccount) {
                    chequeAccounts++;
                    continue; // Skip cheque accounts - no interest
                }

                if (interest > 0) {
                    boolean success = accountDao.deposit(
                            account.getAccountNumber(),
                            interest,
                            description
                    );
                    if (success) {
                        successfulCalculations++;
                        totalInterestPaid += interest;
                    }
                }
            }

            String message = String.format(
                    "Monthly interest calculation completed!\n\n" +
                            "Accounts processed: %d\n" +
                            "Successful interest applications: %d\n" +
                            "Total interest paid: P%,.2f\n\n" +
                            "Account breakdown:\n" +
                            "• Investment accounts: %d (5%% monthly interest)\n" +
                            "• Savings accounts: %d (0.05%% monthly interest)\n" +
                            "• Cheque accounts: %d (no interest)",
                    processedAccounts, successfulCalculations, totalInterestPaid,
                    investmentAccounts, savingsAccounts, chequeAccounts
            );

            showAlert("Monthly Interest Calculation", message);
            refreshData();

        } catch (Exception e) {
            showAlert("Error", "Failed to calculate monthly interest: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ------------------- Customer Methods -------------------
    private void addCustomer() {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("Add New Customer");
        dialog.setHeaderText("Enter customer details");

        // Set the button types
        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Create the form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField customerIdField = new TextField();
        customerIdField.setPromptText("CUST001");
        TextField personIdField = new TextField();
        personIdField.setPromptText("123456789 (9 digits) - Optional");
        TextField firstnameField = new TextField();
        firstnameField.setPromptText("First Name");
        TextField surnameField = new TextField();
        surnameField.setPromptText("Surname");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField contactField = new TextField();
        contactField.setPromptText("Contact");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        grid.add(new Label("Customer ID:*"), 0, 0);
        grid.add(customerIdField, 1, 0);
        grid.add(new Label("Person ID:"), 0, 1);
        grid.add(personIdField, 1, 1);
        grid.add(new Label("First Name:*"), 0, 2);
        grid.add(firstnameField, 1, 2);
        grid.add(new Label("Surname:*"), 0, 3);
        grid.add(surnameField, 1, 3);
        grid.add(new Label("Email:*"), 0, 4);
        grid.add(emailField, 1, 4);
        grid.add(new Label("Contact:"), 0, 5);
        grid.add(contactField, 1, 5);
        grid.add(new Label("Password:*"), 0, 6);
        grid.add(passwordField, 1, 6);

        // Add validation label
        Label validationLabel = new Label();
        validationLabel.setStyle("-fx-text-fill: red;");
        grid.add(validationLabel, 1, 7);

        dialog.getDialogPane().setContent(grid);

        // Enable/disable add button based on input validation
        Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
        addButton.setDisable(true);

        // Input validation
        Runnable validateInputs = () -> {
            String customerId = customerIdField.getText().trim();
            String personId = personIdField.getText().trim();
            String firstname = firstnameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            boolean valid = true;
            StringBuilder errorMessage = new StringBuilder();

            // Required field validation
            if (customerId.isEmpty()) {
                errorMessage.append("• Customer ID is required\n");
                valid = false;
            }
            if (firstname.isEmpty()) {
                errorMessage.append("• First Name is required\n");
                valid = false;
            }
            if (surname.isEmpty()) {
                errorMessage.append("• Surname is required\n");
                valid = false;
            }
            if (email.isEmpty()) {
                errorMessage.append("• Email is required\n");
                valid = false;
            }
            if (password.isEmpty()) {
                errorMessage.append("• Password is required\n");
                valid = false;
            }

            // Person ID format validation (if provided)
            if (!personId.isEmpty() && !personId.matches("\\d{9}")) {
                errorMessage.append("• Person ID must be exactly 9 digits\n");
                valid = false;
            }

            // Email format validation
            if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                errorMessage.append("• Please enter a valid email address\n");
                valid = false;
            }

            // Password length validation
            if (password.length() < 4) {
                errorMessage.append("• Password must be at least 4 characters\n");
                valid = false;
            }

            validationLabel.setText(errorMessage.toString());
            addButton.setDisable(!valid);
        };

        // Add listeners
        customerIdField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        firstnameField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        surnameField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        emailField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        passwordField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        personIdField.textProperty().addListener((obs, old, val) -> validateInputs.run());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String customerId = customerIdField.getText().trim();
                    String personId = personIdField.getText().trim();
                    String firstname = firstnameField.getText().trim();
                    String surname = surnameField.getText().trim();
                    String email = emailField.getText().trim();
                    String contact = contactField.getText().trim();
                    String password = passwordField.getText();

                    // Final validation
                    if (customerId.isEmpty() || firstname.isEmpty() || surname.isEmpty() ||
                            email.isEmpty() || password.isEmpty()) {
                        showAlert("Error", "Please fill in all required fields");
                        return null;
                    }

                    // Check if customer already exists
                    if (customerDao.getCustomerById(customerId) != null) {
                        showAlert("Error", "Customer ID already exists!");
                        return null;
                    }

                    // Check if email already exists
                    if (isEmailExists(email)) {
                        showAlert("Error", "Email already registered!");
                        return null;
                    }

                    // Check if person ID already exists (if provided)
                    if (!personId.isEmpty() && isPersonIdExists(personId)) {
                        showAlert("Error", "Person ID already exists!");
                        return null;
                    }

                    // Create customer object
                    Customer customer;
                    if (!personId.isEmpty()) {
                        // Use the provided person ID
                        customer = new Customer(customerId, personId, firstname, surname, contact, email, password);
                    } else {
                        // Let DAO generate person ID
                        customer = new Customer(customerId, firstname, surname, contact, email, password);
                    }

                    // Create customer
                    boolean success = customerDao.createCustomer(customer);
                    if (success) {
                        // Get the newly created customer from database
                        Customer createdCustomer = customerDao.getCustomerById(customerId);
                        if (createdCustomer != null) {
                            return createdCustomer;
                        } else {
                            showAlert("Error", "Customer created but could not be retrieved");
                        }
                    } else {
                        showAlert("Error", "Failed to create customer account. Please check the database connection.");
                    }
                } catch (Exception e) {
                    showAlert("Error", "Error creating customer: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        result.ifPresent(customer -> {
            customerData.add(customer);
            String message = "Customer created successfully!";
            if (personIdField.getText().isEmpty()) {
                message += "\nAuto-generated Person ID: " + customer.getPersonId();
            } else {
                message += "\nUsing provided Person ID: " + customer.getPersonId();
            }
            showAlert("Success", message);
            refreshData(); // Refresh to show the new customer
        });
    }

    private void editCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "No customer selected!");
            return;
        }

        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("Edit Customer");
        dialog.setHeaderText("Edit customer details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField firstnameField = new TextField(selected.getFirstname());
        TextField surnameField = new TextField(selected.getSurname());
        TextField emailField = new TextField(selected.getEmail());
        TextField contactField = new TextField(selected.getContact());

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstnameField, 1, 0);
        grid.add(new Label("Surname:"), 0, 1);
        grid.add(surnameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Contact:"), 0, 3);
        grid.add(contactField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    selected.setFirstname(firstnameField.getText().trim());
                    selected.setSurname(surnameField.getText().trim());
                    selected.setEmail(emailField.getText().trim());
                    selected.setContact(contactField.getText().trim());

                    boolean success = customerDao.updateCustomer(selected);
                    if (success) {
                        return selected;
                    } else {
                        showAlert("Error", "Failed to update customer");
                    }
                } catch (Exception e) {
                    showAlert("Error", "Error updating customer: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        result.ifPresent(customer -> {
            loadCustomerData();
            showAlert("Success", "Customer updated successfully!");
        });
    }

    private void deleteCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "No customer selected!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Customer");
        confirm.setContentText("Are you sure you want to delete customer: " + selected.getFullName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean success = customerDao.deleteCustomer(selected.getCustomerId());
                if (success) {
                    refreshData();
                    showAlert("Success", "Customer deleted successfully!");
                } else {
                    showAlert("Error", "Failed to delete customer");
                }
            } catch (Exception e) {
                showAlert("Error", "Failed to delete customer: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // ------------------- Account Methods -------------------
    private void addAccount() {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            showAlert("Error", "Select a customer first!");
            return;
        }

        Dialog<Account> dialog = new Dialog<>();
        dialog.setTitle("Add New Account");
        dialog.setHeaderText("Enter account details for: " + selectedCustomer.getFullName());

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField accountNumberField = new TextField();
        accountNumberField.setPromptText("ACC0010001");
        TextField branchField = new TextField();
        branchField.setPromptText("Main Branch");
        TextField balanceField = new TextField();
        balanceField.setPromptText("1000.00");

        // Employment fields for cheque account
        TextField employerField = new TextField();
        employerField.setPromptText("Employer Name");
        TextField companyAddressField = new TextField();
        companyAddressField.setPromptText("Company Address");

        ComboBox<String> accountTypeCombo = new ComboBox<>();
        accountTypeCombo.getItems().addAll("SAVINGS", "INVESTMENT", "CHEQUE");
        accountTypeCombo.setValue("SAVINGS");

        // Basic fields
        grid.add(new Label("Customer:"), 0, 0);
        grid.add(new Label(selectedCustomer.getFullName() + " (" + selectedCustomer.getCustomerId() + ")"), 1, 0);
        grid.add(new Label("Account Number:*"), 0, 1);
        grid.add(accountNumberField, 1, 1);
        grid.add(new Label("Account Type:*"), 0, 2);
        grid.add(accountTypeCombo, 1, 2);
        grid.add(new Label("Branch:*"), 0, 3);
        grid.add(branchField, 1, 3);
        grid.add(new Label("Initial Balance:*"), 0, 4);
        grid.add(balanceField, 1, 4);

        // Employment fields (initially hidden)
        grid.add(new Label("Employer Name:*"), 0, 5);
        grid.add(employerField, 1, 5);
        grid.add(new Label("Company Address:*"), 0, 6);
        grid.add(companyAddressField, 1, 6);

        // Initially hide employment fields
        employerField.setVisible(false);
        companyAddressField.setVisible(false);
        grid.getChildren().get(grid.getChildren().size()-4).setVisible(false); // Employer label
        grid.getChildren().get(grid.getChildren().size()-3).setVisible(false); // Employer field
        grid.getChildren().get(grid.getChildren().size()-2).setVisible(false); // Address label
        grid.getChildren().get(grid.getChildren().size()-1).setVisible(false); // Address field

        // Show/hide employment fields based on account type
        accountTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isChequeAccount = "CHEQUE".equals(newVal);
            employerField.setVisible(isChequeAccount);
            companyAddressField.setVisible(isChequeAccount);
            grid.getChildren().get(grid.getChildren().size()-4).setVisible(isChequeAccount);
            grid.getChildren().get(grid.getChildren().size()-3).setVisible(isChequeAccount);
            grid.getChildren().get(grid.getChildren().size()-2).setVisible(isChequeAccount);
            grid.getChildren().get(grid.getChildren().size()-1).setVisible(isChequeAccount);
        });

        dialog.getDialogPane().setContent(grid);

        // Enable/disable add button based on input validation
        Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
        addButton.setDisable(true);

        // Add input validation
        Runnable validateInputs = () -> {
            boolean valid = !accountNumberField.getText().trim().isEmpty() &&
                    !branchField.getText().trim().isEmpty() &&
                    !balanceField.getText().trim().isEmpty();

            // For cheque accounts, also validate employment info
            if ("CHEQUE".equals(accountTypeCombo.getValue())) {
                valid = valid && !employerField.getText().trim().isEmpty() &&
                        !companyAddressField.getText().trim().isEmpty();
            }

            try {
                if (valid) {
                    double balance = Double.parseDouble(balanceField.getText().trim());
                    if (balance < 0) {
                        valid = false;
                    }
                }
            } catch (NumberFormatException e) {
                valid = false;
            }

            addButton.setDisable(!valid);
        };

        accountNumberField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        branchField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        balanceField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        employerField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        companyAddressField.textProperty().addListener((obs, old, val) -> validateInputs.run());
        accountTypeCombo.valueProperty().addListener((obs, old, val) -> validateInputs.run());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String accountNumber = accountNumberField.getText().trim();
                    String accountType = accountTypeCombo.getValue();
                    String branch = branchField.getText().trim();
                    double balance = Double.parseDouble(balanceField.getText().trim());

                    if (accountNumber.isEmpty() || branch.isEmpty()) {
                        showAlert("Error", "Please fill in all required fields");
                        return null;
                    }

                    if (balance < 0) {
                        showAlert("Error", "Balance cannot be negative");
                        return null;
                    }

                    // Check if account number already exists
                    if (accountDao.getAccountByNumber(accountNumber) != null) {
                        showAlert("Error", "Account number already exists!");
                        return null;
                    }

                    Account account;
                    switch (accountType) {
                        case "SAVINGS":
                            account = new SavingsAccount(accountNumber, balance, branch, selectedCustomer);
                            break;
                        case "INVESTMENT":
                            // For investment account, set minimum deposit - BWP 500.00 as required
                            double minDeposit = 500.0;
                            if (balance < minDeposit) {
                                showAlert("Error", "Investment account requires minimum P" + minDeposit + " deposit");
                                return null;
                            }
                            account = new InvestmentAccount(accountNumber, balance, branch, selectedCustomer, minDeposit);
                            break;
                        case "CHEQUE":
                            String employerName = employerField.getText().trim();
                            String companyAddress = companyAddressField.getText().trim();

                            if (employerName.isEmpty() || companyAddress.isEmpty()) {
                                showAlert("Error", "Cheque account requires employment information");
                                return null;
                            }

                            account = new ChequeAccount(accountNumber, balance, branch, selectedCustomer,
                                    employerName, companyAddress);
                            break;
                        default:
                            showAlert("Error", "Invalid account type");
                            return null;
                    }

                    boolean success = accountDao.createAccount(account);
                    if (success) {
                        return account;
                    } else {
                        showAlert("Error", "Failed to create account. Please try again.");
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid balance amount. Please enter a valid number.");
                } catch (Exception e) {
                    showAlert("Error", "Error creating account: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            return null;
        });

        Optional<Account> result = dialog.showAndWait();
        result.ifPresent(account -> {
            // Refresh the accounts for the current customer
            if (selectedCustomer != null) {
                loadCustomerAccounts(selectedCustomer.getCustomerId());
            }
            showAlert("Success", account.getClass().getSimpleName() + " created successfully!");
        });
    }

    private void depositMoney() {
        Account selectedAccount = accountTable.getSelectionModel().getSelectedItem();
        if (selectedAccount == null) {
            showAlert("Error", "Select an account first!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Deposit Money");
        dialog.setHeaderText("Enter deposit amount for account: " + selectedAccount.getAccountNumber());
        dialog.setContentText("Amount:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(amountStr -> {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showAlert("Error", "Amount must be positive");
                    return;
                }

                boolean success = accountDao.deposit(selectedAccount.getAccountNumber(), amount, "Bank deposit");
                if (success) {
                    refreshData();
                    showAlert("Success", "Deposit completed successfully!");
                } else {
                    showAlert("Error", "Deposit failed");
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Invalid amount format");
            } catch (Exception e) {
                showAlert("Error", "Error during deposit: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    private void withdrawMoney() {
        Account selectedAccount = accountTable.getSelectionModel().getSelectedItem();
        if (selectedAccount == null) {
            showAlert("Error", "Select an account first!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Withdraw Money");
        dialog.setHeaderText("Enter withdrawal amount for account: " + selectedAccount.getAccountNumber());
        dialog.setContentText("Amount:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(amountStr -> {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showAlert("Error", "Amount must be positive");
                    return;
                }

                // Check if it's a savings account (no withdrawals allowed)
                if (selectedAccount instanceof SavingsAccount) {
                    showAlert("Error", "Savings accounts do not allow withdrawals");
                    return;
                }

                boolean success = accountDao.withdraw(selectedAccount.getAccountNumber(), amount, "Bank withdrawal");
                if (success) {
                    refreshData();
                    showAlert("Success", "Withdrawal completed successfully!");
                } else {
                    showAlert("Error", "Withdrawal failed - insufficient funds or other error");
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Invalid amount format");
            } catch (Exception e) {
                showAlert("Error", "Error during withdrawal: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    private void transferMoney() {
        Account selectedAccount = accountTable.getSelectionModel().getSelectedItem();
        if (selectedAccount == null) {
            showAlert("Error", "Select a source account first!");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Transfer Money");
        dialog.setHeaderText("Transfer from: " + selectedAccount.getAccountNumber());

        ButtonType transferButtonType = new ButtonType("Transfer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(transferButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField toAccountField = new TextField();
        toAccountField.setPromptText("Destination account number");
        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Transfer description");
        descriptionArea.setPrefRowCount(3);

        grid.add(new Label("To Account:*"), 0, 0);
        grid.add(toAccountField, 1, 0);
        grid.add(new Label("Amount:*"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descriptionArea, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == transferButtonType) {
                try {
                    String toAccountNumber = toAccountField.getText().trim();
                    String amountStr = amountField.getText().trim();
                    String description = descriptionArea.getText().trim();

                    if (toAccountNumber.isEmpty() || amountStr.isEmpty()) {
                        showAlert("Error", "Please fill in all required fields");
                        return null;
                    }

                    double amount = Double.parseDouble(amountStr);
                    if (amount <= 0) {
                        showAlert("Error", "Amount must be positive");
                        return null;
                    }

                    if (selectedAccount.getAccountNumber().equals(toAccountNumber)) {
                        showAlert("Error", "Cannot transfer to the same account");
                        return null;
                    }

                    // Check if source is savings account (no withdrawals allowed)
                    if (selectedAccount instanceof SavingsAccount) {
                        showAlert("Error", "Cannot transfer from Savings account - no withdrawals allowed");
                        return null;
                    }

                    // Perform transfer using AccountDao
                    boolean success = accountDao.transferMoney(
                            selectedAccount.getAccountNumber(),
                            toAccountNumber,
                            amount,
                            description.isEmpty() ? "Fund transfer" : description
                    );

                    if (success) {
                        refreshData();
                        return "Transfer successful";
                    } else {
                        showAlert("Error", "Transfer failed - check account numbers and balance");
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid amount format");
                } catch (Exception e) {
                    showAlert("Error", "Transfer error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(success -> showAlert("Success", "Transfer completed successfully!"));
    }

    // ------------------- Utility Methods -------------------
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ------------------- Validation Methods -------------------
    private boolean isEmailExists(String email) {
        try {
            List<Customer> customers = customerDao.getAllCustomers();
            if (customers != null) {
                for (Customer customer : customers) {
                    if (email.equalsIgnoreCase(customer.getEmail())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isPersonIdExists(String personId) {
        try {
            List<Customer> customers = customerDao.getAllCustomers();
            if (customers != null) {
                for (Customer customer : customers) {
                    if (personId.equals(customer.getPersonId())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}