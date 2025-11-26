package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class BankView {
    private BorderPane view;
    private TabPane mainTabPane;

    public BankView() {
        createView();
    }

    private void createView() {
        view = new BorderPane();
        view.getStyleClass().add("bank-view");

        // Header
        view.setTop(createHeader());
        
        // Main Content
        view.setCenter(createMainContent());
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setPadding(new Insets(15));
        header.getStyleClass().add("dashboard-header");

        Label titleLabel = new Label("Bank Management System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.getStyleClass().add("welcome-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("Bank Staff");
        userLabel.getStyleClass().add("user-info");

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("logout-button");

        header.getChildren().addAll(titleLabel, spacer, userLabel, logoutButton);
        return header;
    }

    private TabPane createMainContent() {
        mainTabPane = new TabPane();
        mainTabPane.getStyleClass().add("main-tab-pane");

        // Create tabs for different functionalities
        Tab dashboardTab = createDashboardTab();
        Tab customersTab = createCustomersTab();
        Tab accountsTab = createAccountsTab();
        Tab transactionsTab = createTransactionsTab();
        Tab reportsTab = createReportsTab();

        mainTabPane.getTabs().addAll(dashboardTab, customersTab, accountsTab, transactionsTab, reportsTab);
        return mainTabPane;
    }

    private Tab createDashboardTab() {
        Tab tab = new Tab("Dashboard");
        tab.setClosable(false);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.getStyleClass().add("dashboard-content");

        Label welcomeLabel = new Label("Bank Management Dashboard");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // Statistics Grid
        GridPane statsGrid = createStatisticsGrid();

        // Quick Actions
        VBox quickActions = createQuickActions();

        content.getChildren().addAll(welcomeLabel, statsGrid, quickActions);
        tab.setContent(content);

        return tab;
    }

    private GridPane createStatisticsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.getStyleClass().add("stats-grid");

        // Total Customers
        VBox totalCustomers = createStatBox("Total Customers", "1,247", "#3498db");
        
        // Total Accounts
        VBox totalAccounts = createStatBox("Total Accounts", "2,589", "#2ecc71");
        
        // Total Balance
        VBox totalBalance = createStatBox("Total Balance", "$15,847,326", "#9b59b6");
        
        // Pending Transactions
        VBox pendingTransactions = createStatBox("Pending Transactions", "23", "#e74c3c");

        grid.add(totalCustomers, 0, 0);
        grid.add(totalAccounts, 1, 0);
        grid.add(totalBalance, 0, 1);
        grid.add(pendingTransactions, 1, 1);

        return grid;
    }

    private VBox createStatBox(String title, String value, String color) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(15));
        box.getStyleClass().add("stat-box");
        box.setStyle("-fx-border-color: " + color + "; -fx-border-width: 2;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");

        box.getChildren().addAll(titleLabel, valueLabel);
        return box;
    }

    private VBox createQuickActions() {
        VBox actions = new VBox(10);
        actions.setPadding(new Insets(20));
        actions.getStyleClass().add("quick-actions");

        Label titleLabel = new Label("Quick Actions");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        HBox actionButtons = new HBox(10);
        
        Button addCustomerBtn = new Button("Add New Customer");
        Button createAccountBtn = new Button("Create Account");
        Button processTransactionBtn = new Button("Process Transaction");
        Button generateReportBtn = new Button("Generate Report");

        addCustomerBtn.getStyleClass().add("primary-button");
        createAccountBtn.getStyleClass().add("primary-button");
        processTransactionBtn.getStyleClass().add("primary-button");
        generateReportBtn.getStyleClass().add("primary-button");

        actionButtons.getChildren().addAll(addCustomerBtn, createAccountBtn, processTransactionBtn, generateReportBtn);
        actions.getChildren().addAll(titleLabel, actionButtons);

        return actions;
    }

    private Tab createCustomersTab() {
        Tab tab = new Tab("Customers");
        tab.setClosable(false);
        
        CustomerView customerView = new CustomerView();
        tab.setContent(customerView.getView());
        
        return tab;
    }

    private Tab createAccountsTab() {
        Tab tab = new Tab("Accounts");
        tab.setClosable(false);
        
        AccountView accountView = new AccountView();
        tab.setContent(accountView.getView());
        
        return tab;
    }

    private Tab createTransactionsTab() {
        Tab tab = new Tab("Transactions");
        tab.setClosable(false);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label titleLabel = new Label("Transaction Monitoring");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Add transaction monitoring components here
        content.getChildren().add(titleLabel);
        tab.setContent(content);

        return tab;
    }

    private Tab createReportsTab() {
        Tab tab = new Tab("Reports");
        tab.setClosable(false);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label titleLabel = new Label("Bank Reports");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        VBox reportButtons = new VBox(10);
        reportButtons.setMaxWidth(300);

        Button customerReportBtn = new Button("Customer List Report");
        Button accountReportBtn = new Button("Account Summary Report");
        Button transactionReportBtn = new Button("Transaction Report");
        Button financialReportBtn = new Button("Financial Summary");
        Button auditReportBtn = new Button("Audit Trail Report");

        customerReportBtn.getStyleClass().add("report-button");
        accountReportBtn.getStyleClass().add("report-button");
        transactionReportBtn.getStyleClass().add("report-button");
        financialReportBtn.getStyleClass().add("report-button");
        auditReportBtn.getStyleClass().add("report-button");

        customerReportBtn.setMaxWidth(Double.MAX_VALUE);
        accountReportBtn.setMaxWidth(Double.MAX_VALUE);
        transactionReportBtn.setMaxWidth(Double.MAX_VALUE);
        financialReportBtn.setMaxWidth(Double.MAX_VALUE);
        auditReportBtn.setMaxWidth(Double.MAX_VALUE);

        reportButtons.getChildren().addAll(
            customerReportBtn, accountReportBtn, transactionReportBtn, 
            financialReportBtn, auditReportBtn
        );

        content.getChildren().addAll(titleLabel, reportButtons);
        tab.setContent(content);

        return tab;
    }

    public void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() {
        return view;
    }
}