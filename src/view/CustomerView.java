package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Customer;
import java.util.List;
import java.util.function.Consumer;

public class CustomerView {
    private VBox view;
    private TableView<Customer> customersTable;
    private TextField searchField;
    private Button addCustomerBtn;
    private Button editCustomerBtn;
    private Button deleteCustomerBtn;
    private Button refreshBtn;
    private Button searchBtn;

    // Event handler callbacks
    private Runnable onAddCustomer;
    private Runnable onEditCustomer;
    private Runnable onDeleteCustomer;
    private Runnable onRefresh;
    private Consumer<String> onSearch;

    public CustomerView() {
        createView();
        setupEventHandlers();
    }

    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.getStyleClass().add("customer-view");

        Label titleLabel = new Label("Customer Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.getStyleClass().add("section-title");

        // Search and Filter Section
        HBox searchBox = createSearchBox();
        
        // Customers Table
        VBox tableSection = createTableSection();

        // Action Buttons
        HBox actionButtons = createActionButtons();

        view.getChildren().addAll(titleLabel, searchBox, tableSection, actionButtons);
    }

    private HBox createSearchBox() {
        HBox searchBox = new HBox(10);
        searchBox.setPadding(new Insets(10));

        searchField = new TextField();
        searchField.setPromptText("Search customers by name or ID...");
        searchField.setPrefWidth(300);

        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("All Customers", "Active", "Inactive");
        filterCombo.setValue("All Customers");

        searchBtn = new Button("Search");
        Button clearBtn = new Button("Clear");

        searchField.getStyleClass().add("form-field");
        searchBtn.getStyleClass().add("action-button");
        clearBtn.getStyleClass().add("secondary-button");

        clearBtn.setOnAction(e -> {
            searchField.clear();
            if (onRefresh != null) {
                onRefresh.run();
            }
        });

        searchBox.getChildren().addAll(searchField, filterCombo, searchBtn, clearBtn);
        return searchBox;
    }

    private VBox createTableSection() {
        VBox tableSection = new VBox(10);
        tableSection.setPadding(new Insets(10));
        tableSection.getStyleClass().add("section-container");

        customersTable = new TableView<>();
        setupCustomersTable();

        VBox.setVgrow(customersTable, Priority.ALWAYS);
        tableSection.getChildren().add(customersTable);

        return tableSection;
    }

    private HBox createActionButtons() {
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10));

        addCustomerBtn = new Button("Add Customer");
        editCustomerBtn = new Button("Edit Customer");
        deleteCustomerBtn = new Button("Delete Customer");
        Button viewDetailsBtn = new Button("View Details");
        refreshBtn = new Button("Refresh");

        addCustomerBtn.getStyleClass().add("primary-button");
        editCustomerBtn.getStyleClass().add("secondary-button");
        deleteCustomerBtn.getStyleClass().add("danger-button");
        viewDetailsBtn.getStyleClass().add("action-button");
        refreshBtn.getStyleClass().add("secondary-button");

        buttonBox.getChildren().addAll(addCustomerBtn, editCustomerBtn, deleteCustomerBtn, viewDetailsBtn, refreshBtn);
        return buttonBox;
    }

    private void setupEventHandlers() {
        // Set up basic event handlers that will call the callback methods
        addCustomerBtn.setOnAction(e -> {
            if (onAddCustomer != null) {
                onAddCustomer.run();
            }
        });

        editCustomerBtn.setOnAction(e -> {
            if (onEditCustomer != null) {
                onEditCustomer.run();
            }
        });

        deleteCustomerBtn.setOnAction(e -> {
            if (onDeleteCustomer != null) {
                onDeleteCustomer.run();
            }
        });

        refreshBtn.setOnAction(e -> {
            if (onRefresh != null) {
                onRefresh.run();
            }
        });

        searchBtn.setOnAction(e -> {
            if (onSearch != null) {
                onSearch.accept(searchField.getText());
            }
        });
    }

    private void setupCustomersTable() {
        customersTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<Customer, String> customerIdCol = new TableColumn<>("Customer ID");
        customerIdCol.setCellValueFactory(cellData -> {
            Customer customer = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(customer.getCustomerId());
        });

        TableColumn<Customer, String> personIdCol = new TableColumn<>("Person ID");
        personIdCol.setCellValueFactory(cellData -> {
            Customer customer = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(customer.getPersonId() != null ? customer.getPersonId() : "N/A");
        });

        TableColumn<Customer, String> firstNameCol = new TableColumn<>("First Name");
        firstNameCol.setCellValueFactory(cellData -> {
            Customer customer = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(customer.getFirstname());
        });

        TableColumn<Customer, String> lastNameCol = new TableColumn<>("Last Name");
        lastNameCol.setCellValueFactory(cellData -> {
            Customer customer = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(customer.getSurname());
        });

        TableColumn<Customer, String> contactCol = new TableColumn<>("Contact");
        contactCol.setCellValueFactory(cellData -> {
            Customer customer = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(customer.getContact());
        });

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cellData -> {
            Customer customer = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(customer.getEmail());
        });

        TableColumn<Customer, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty("Active");
        });

        customersTable.getColumns().add(customerIdCol);
        customersTable.getColumns().add(personIdCol);
        customersTable.getColumns().add(firstNameCol);
        customersTable.getColumns().add(lastNameCol);
        customersTable.getColumns().add(contactCol);
        customersTable.getColumns().add(emailCol);
        customersTable.getColumns().add(statusCol);
    }

    public void displayCustomers(List<Customer> customers) {
        customersTable.getItems().setAll(customers);
    }

    public void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Customer getSelectedCustomer() {
        return customersTable.getSelectionModel().getSelectedItem();
    }

    public VBox getView() {
        return view;
    }

    // Methods to set event handlers from controller
    public void setOnAddCustomer(Runnable handler) {
        this.onAddCustomer = handler;
    }

    public void setOnEditCustomer(Runnable handler) {
        this.onEditCustomer = handler;
    }

    public void setOnDeleteCustomer(Runnable handler) {
        this.onDeleteCustomer = handler;
    }

    public void setOnRefresh(Runnable handler) {
        this.onRefresh = handler;
    }

    public void setOnSearch(Consumer<String> handler) {
        this.onSearch = handler;
    }
}