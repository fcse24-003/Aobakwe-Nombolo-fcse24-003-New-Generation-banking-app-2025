package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Account;
import model.Transaction;
import java.util.List;

public class AccountView {
    private VBox view;
    private TableView<AccountTableModel> accountsTable;
    private TableView<TransactionTableModel> transactionsTable;

    public AccountView() {
        createView();
    }

    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.getStyleClass().add("account-view");

        Label titleLabel = new Label("Account Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.getStyleClass().add("section-title");

        // Accounts Section
        VBox accountsSection = createAccountsSection();
        
        // Transactions Section
        VBox transactionsSection = createTransactionsSection();

        view.getChildren().addAll(titleLabel, accountsSection, transactionsSection);
    }

    private VBox createAccountsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("section-container");

        Label sectionLabel = new Label("Accounts");
        sectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Accounts Table
        accountsTable = new TableView<>();
        setupAccountsTable();

        // Action Buttons
        HBox buttonBox = new HBox(10);
        Button createAccountBtn = new Button("Create Account");
        Button depositBtn = new Button("Deposit");
        Button withdrawBtn = new Button("Withdraw");
        Button calculateInterestBtn = new Button("Calculate Interest");
        Button processChequeBtn = new Button("Process Cheque");

        createAccountBtn.getStyleClass().add("primary-button");
        depositBtn.getStyleClass().add("action-button");
        withdrawBtn.getStyleClass().add("action-button");
        calculateInterestBtn.getStyleClass().add("secondary-button");
        processChequeBtn.getStyleClass().add("secondary-button");

        buttonBox.getChildren().addAll(createAccountBtn, depositBtn, withdrawBtn, calculateInterestBtn, processChequeBtn);

        section.getChildren().addAll(sectionLabel, accountsTable, buttonBox);
        return section;
    }

    private VBox createTransactionsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("section-container");

        Label sectionLabel = new Label("Transaction History");
        sectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Transactions Table
        transactionsTable = new TableView<>();
        setupTransactionsTable();

        // Search Box
        HBox searchBox = new HBox(10);
        TextField searchField = new TextField();
        searchField.setPromptText("Search by account number...");
        Button searchBtn = new Button("Search");
        Button refreshBtn = new Button("Refresh");

        searchField.getStyleClass().add("form-field");
        searchBtn.getStyleClass().add("action-button");
        refreshBtn.getStyleClass().add("secondary-button");

        searchBox.getChildren().addAll(searchField, searchBtn, refreshBtn);

        section.getChildren().addAll(sectionLabel, searchBox, transactionsTable);
        return section;
    }

    private void setupAccountsTable() {
        // Use UNCONSTRAINED_RESIZE_POLICY instead of deprecated CONSTRAINED_RESIZE_POLICY
        accountsTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<AccountTableModel, String> accountNumberCol = new TableColumn<>("Account Number");
        accountNumberCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAccountNumber()));

        TableColumn<AccountTableModel, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));

        TableColumn<AccountTableModel, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getBalance()));

        TableColumn<AccountTableModel, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getBranch()));

        TableColumn<AccountTableModel, String> ownerCol = new TableColumn<>("Owner");
        ownerCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getOwnerName()));

        accountsTable.getColumns().add(accountNumberCol);
        accountsTable.getColumns().add(typeCol);
        accountsTable.getColumns().add(balanceCol);
        accountsTable.getColumns().add(branchCol);
        accountsTable.getColumns().add(ownerCol);
    }

    private void setupTransactionsTable() {
        // Use UNCONSTRAINED_RESIZE_POLICY instead of deprecated CONSTRAINED_RESIZE_POLICY
        transactionsTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<TransactionTableModel, String> idCol = new TableColumn<>("Transaction ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTransactionId()));

        TableColumn<TransactionTableModel, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));

        TableColumn<TransactionTableModel, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));

        TableColumn<TransactionTableModel, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAmount()));

        TableColumn<TransactionTableModel, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDate()));

        TableColumn<TransactionTableModel, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getResultingBalance()));

        transactionsTable.getColumns().add(idCol);
        transactionsTable.getColumns().add(typeCol);
        transactionsTable.getColumns().add(descriptionCol);
        transactionsTable.getColumns().add(amountCol);
        transactionsTable.getColumns().add(dateCol);
        transactionsTable.getColumns().add(balanceCol);
    }

    public void displayAccounts(List<Account> accounts) {
        accountsTable.getItems().clear();
        if (accounts != null) {
            for (Account account : accounts) {
                accountsTable.getItems().add(new AccountTableModel(account));
            }
        }
    }

    public void displayTransactions(List<Transaction> transactions) {
        transactionsTable.getItems().clear();
        if (transactions != null) {
            for (Transaction transaction : transactions) {
                transactionsTable.getItems().add(new TransactionTableModel(transaction));
            }
        }
    }

    public void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public VBox getView() {
        return view;
    }

    // Data model classes for table binding
    public static class AccountTableModel {
        private final String accountNumber;
        private final String type;
        private final String balance;
        private final String branch;
        private final String ownerName;

        public AccountTableModel(Account account) {
            this.accountNumber = account.getAccountNumber();
            this.type = account.getClass().getSimpleName();
            this.balance = String.format("$%.2f", account.getBalance());
            this.branch = account.getBranch();
            this.ownerName = account.getOwner() != null ? account.getOwner().getFullName() : "N/A";
        }

        // Getters for property binding
        public String getAccountNumber() { return accountNumber; }
        public String getType() { return type; }
        public String getBalance() { return balance; }
        public String getBranch() { return branch; }
        public String getOwnerName() { return ownerName; }
    }

    public static class TransactionTableModel {
        private final String transactionId;
        private final String type;
        private final String description;
        private final String amount;
        private final String date;
        private final String resultingBalance;

        public TransactionTableModel(Transaction transaction) {
            this.transactionId = transaction.getTransactionId();
            this.type = transaction.getType();
            this.description = transaction.getDescription();
            this.amount = String.format("$%.2f", transaction.getAmount());
            this.date = transaction.getDate().toString();
            this.resultingBalance = String.format("$%.2f", transaction.getResultingBalance());
        }

        // Getters for property binding
        public String getTransactionId() { return transactionId; }
        public String getType() { return type; }
        public String getDescription() { return description; }
        public String getAmount() { return amount; }
        public String getDate() { return date; }
        public String getResultingBalance() { return resultingBalance; }
    }
}