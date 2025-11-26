package controller;

import dao.CustomerDao;
import model.Customer;
import view.CustomerView;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ButtonBar;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CustomerController {

    private CustomerDao dao;
    private CustomerView view;

    public CustomerController() {
        dao = new CustomerDao();
        view = new CustomerView();
        setupEventHandlers();
        initialize();
    }

    private void setupEventHandlers() {
        view.setOnAddCustomer(this::handleAddCustomer);
        view.setOnEditCustomer(this::handleEditCustomer);
        view.setOnDeleteCustomer(this::handleDeleteCustomer);
        view.setOnRefresh(this::handleRefresh);
        view.setOnSearch(this::handleSearchCustomerByName);
    }

    public void initialize() {
        refreshCustomerList();
    }

    private void handleAddCustomer() {
        showAddCustomerDialog();
    }

    private void handleEditCustomer() {
        Customer selectedCustomer = view.getSelectedCustomer();
        if (selectedCustomer != null) {
            showEditCustomerDialog(selectedCustomer);
        } else {
            view.showError("Please select a customer to edit.");
        }
    }

    private void handleDeleteCustomer() {
        Customer selectedCustomer = view.getSelectedCustomer();
        if (selectedCustomer == null) {
            view.showError("Please select a customer to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete Customer");
        confirmation.setContentText("Are you sure you want to delete customer: " +
                selectedCustomer.getCustomerId() + " - " +
                selectedCustomer.getFirstname() + " " + selectedCustomer.getSurname() + "?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = dao.deleteCustomer(selectedCustomer.getCustomerId());
            if (success) {
                view.showMessage("Customer deleted successfully!");
                refreshCustomerList();
            } else {
                view.showError("Failed to delete customer!");
            }
        }
    }

    private void handleRefresh() {
        refreshCustomerList();
        view.showMessage("Customer list refreshed successfully!");
    }

    private void handleSearchCustomerByName(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            handleRefresh();
            return;
        }

        List<Customer> customers = dao.getCustomerByName(searchText);
        if (customers != null && !customers.isEmpty()) {
            view.displayCustomers(customers);
            view.showMessage("Found " + customers.size() + " customer(s) matching '" + searchText + "'");
        } else {
            view.showError("No customers found with that name.");
        }
    }

    private void showAddCustomerDialog() {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("Add New Customer");
        dialog.setHeaderText("Enter customer details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField customerIdField = new TextField();
        customerIdField.setPromptText("Customer ID");
        TextField personIdField = new TextField();
        personIdField.setPromptText("Person ID (optional)");
        TextField firstnameField = new TextField();
        firstnameField.setPromptText("First Name");
        TextField surnameField = new TextField();
        surnameField.setPromptText("Last Name");
        TextField contactField = new TextField();
        contactField.setPromptText("Contact");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField passwordField = new TextField();
        passwordField.setPromptText("Password");

        grid.add(new Label("Customer ID:"), 0, 0);
        grid.add(customerIdField, 1, 0);
        grid.add(new Label("Person ID:"), 0, 1);
        grid.add(personIdField, 1, 1);
        grid.add(new Label("First Name:"), 0, 2);
        grid.add(firstnameField, 1, 2);
        grid.add(new Label("Last Name:"), 0, 3);
        grid.add(surnameField, 1, 3);
        grid.add(new Label("Contact:"), 0, 4);
        grid.add(contactField, 1, 4);
        grid.add(new Label("Email:"), 0, 5);
        grid.add(emailField, 1, 5);
        grid.add(new Label("Password:"), 0, 6);
        grid.add(passwordField, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                String personId = personIdField.getText().trim();
                String password = passwordField.getText().trim();
                if (personId.isEmpty()) {
                    return new Customer(
                            customerIdField.getText(),
                            firstnameField.getText(),
                            surnameField.getText(),
                            contactField.getText(),
                            emailField.getText(),
                            password
                    );
                } else {
                    return new Customer(
                            customerIdField.getText(),
                            personId,
                            firstnameField.getText(),
                            surnameField.getText(),
                            contactField.getText(),
                            emailField.getText(),
                            password
                    );
                }
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        result.ifPresent(this::addCustomer);
    }

    private void showEditCustomerDialog(Customer customer) {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("Edit Customer");
        dialog.setHeaderText("Edit customer details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField customerIdField = new TextField(customer.getCustomerId());
        customerIdField.setEditable(false);
        TextField personIdField = new TextField(customer.getPersonId() != null ? customer.getPersonId() : "");
        personIdField.setPromptText("Person ID");
        TextField firstnameField = new TextField(customer.getFirstname());
        TextField surnameField = new TextField(customer.getSurname());
        TextField contactField = new TextField(customer.getContact());
        TextField emailField = new TextField(customer.getEmail());
        TextField passwordField = new TextField(customer.getPassword());
        passwordField.setPromptText("Password");

        grid.add(new Label("Customer ID:"), 0, 0);
        grid.add(customerIdField, 1, 0);
        grid.add(new Label("Person ID:"), 0, 1);
        grid.add(personIdField, 1, 1);
        grid.add(new Label("First Name:"), 0, 2);
        grid.add(firstnameField, 1, 2);
        grid.add(new Label("Last Name:"), 0, 3);
        grid.add(surnameField, 1, 3);
        grid.add(new Label("Contact:"), 0, 4);
        grid.add(contactField, 1, 4);
        grid.add(new Label("Email:"), 0, 5);
        grid.add(emailField, 1, 5);
        grid.add(new Label("Password:"), 0, 6);
        grid.add(passwordField, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                customer.setFirstname(firstnameField.getText());
                customer.setSurname(surnameField.getText());
                customer.setContact(contactField.getText());
                customer.setEmail(emailField.getText());
                customer.setPassword(passwordField.getText());
                String personId = personIdField.getText().trim();
                if (!personId.isEmpty()) {
                    customer.setPersonId(personId);
                }
                return customer;
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        result.ifPresent(this::updateCustomer);
    }

    private void addCustomer(Customer customer) {
        // FIXED: Use local validation method instead of DAO method
        if (customer.getPersonId() != null && !isValidPersonId(customer.getPersonId())) {
            view.showError("Invalid Person ID format! Must be exactly 9 digits.");
            return;
        }

        boolean success;
        if (customer.getPersonId() != null && !customer.getPersonId().trim().isEmpty()) {
            success = dao.createCustomer(customer, customer.getPersonId());
        } else {
            success = dao.createCustomer(customer);
        }

        if (success) {
            view.showMessage("Customer added successfully!");
            refreshCustomerList();
        } else {
            view.showError("Failed to add customer!");
        }
    }

    private void updateCustomer(Customer customer) {
        boolean success = dao.updateCustomer(customer);
        if (success) {
            view.showMessage("Customer updated successfully!");
            refreshCustomerList();
        } else {
            view.showError("Failed to update customer!");
        }
    }

    // FIXED: Added local validation method
    private boolean isValidPersonId(String personId) {
        return personId != null && personId.matches("^[0-9]{9}$");
    }

    // Helper method to refresh customer list
    private void refreshCustomerList() {
        List<Customer> customers = dao.getAllCustomers();
        if (customers != null) {
            view.displayCustomers(customers);
        } else {
            view.showError("Failed to refresh customer list!");
        }
    }

    // JavaFX GUI Methods
    public void showCustomerManagementGUI() {
        refreshCustomerList();
    }

    // Console compatibility methods
    public void run() throws SQLException {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        while (true) {
            System.out.println("\n=== Customer Management ===");
            System.out.println("1. Add Customer");
            System.out.println("2. View All Customers");
            System.out.println("3. Search Customer by ID");
            System.out.println("4. Search Customer by Name");
            System.out.println("5. Update Customer");
            System.out.println("6. Delete Customer");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> addCustomerConsole(scanner);
                case 2 -> viewAllCustomersConsole();
                case 3 -> searchCustomerByIdConsole(scanner);
                case 4 -> searchCustomerByNameConsole(scanner);
                case 5 -> updateCustomerConsole(scanner);
                case 6 -> deleteCustomerConsole(scanner);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private void addCustomerConsole(java.util.Scanner scanner) throws SQLException {
        System.out.print("Enter customer ID: ");
        String customerId = scanner.nextLine();
        System.out.print("Enter first name: ");
        String firstname = scanner.nextLine();
        System.out.print("Enter surname: ");
        String surname = scanner.nextLine();
        System.out.print("Enter contact: ");
        String contact = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        Customer customer = new Customer(customerId, firstname, surname, contact, email, password);
        boolean success = dao.createCustomer(customer);
        System.out.println(success ? "Customer added successfully!" : "Failed to add customer!");
    }

    private void viewAllCustomersConsole() throws SQLException {
        List<Customer> customers = dao.getAllCustomers();
        if (customers == null || customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.println("\n=== Customer List ===");
        for (Customer customer : customers) {
            System.out.println("ID: " + customer.getCustomerId() +
                    ", Name: " + customer.getFirstname() + " " + customer.getSurname() +
                    ", Email: " + customer.getEmail());
        }
    }

    private void searchCustomerByIdConsole(java.util.Scanner scanner) throws SQLException {
        System.out.print("Enter customer ID: ");
        String customerId = scanner.nextLine();
        Customer customer = dao.getCustomerById(customerId);
        if (customer != null) {
            System.out.println("Customer found: " + customer.getFirstname() + " " + customer.getSurname());
        } else {
            System.out.println("Customer not found!");
        }
    }

    private void searchCustomerByNameConsole(java.util.Scanner scanner) throws SQLException {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        List<Customer> customers = dao.getCustomerByName(name);
        if (customers != null && !customers.isEmpty()) {
            System.out.println("Found " + customers.size() + " customer(s):");
            for (Customer customer : customers) {
                System.out.println("ID: " + customer.getCustomerId() +
                        ", Name: " + customer.getFirstname() + " " + customer.getSurname());
            }
        } else {
            System.out.println("No customers found with that name.");
        }
    }

    private void updateCustomerConsole(java.util.Scanner scanner) throws SQLException {
        System.out.print("Enter customer ID to update: ");
        String customerId = scanner.nextLine();
        Customer customer = dao.getCustomerById(customerId);
        if (customer == null) {
            System.out.println("Customer not found!");
            return;
        }

        System.out.print("Enter new first name: ");
        String firstname = scanner.nextLine();
        System.out.print("Enter new surname: ");
        String surname = scanner.nextLine();
        System.out.print("Enter new contact: ");
        String contact = scanner.nextLine();
        System.out.print("Enter new email: ");
        String email = scanner.nextLine();
        System.out.print("Enter new password: ");
        String password = scanner.nextLine();

        customer.setFirstname(firstname);
        customer.setSurname(surname);
        customer.setContact(contact);
        customer.setEmail(email);
        customer.setPassword(password);

        boolean success = dao.updateCustomer(customer);
        System.out.println(success ? "Customer updated successfully!" : "Failed to update customer!");
    }

    private void deleteCustomerConsole(java.util.Scanner scanner) throws SQLException {
        System.out.print("Enter customer ID to delete: ");
        String customerId = scanner.nextLine();
        boolean success = dao.deleteCustomer(customerId);
        System.out.println(success ? "Customer deleted successfully!" : "Failed to delete customer!");
    }

    // Public methods for other controllers to use
    public Customer getCustomer(String customerId) {
        return dao.getCustomerById(customerId);
    }

    public List<Customer> getAllCustomers() {
        return dao.getAllCustomers();
    }

    public boolean customerExists(String customerId) {
        return dao.getCustomerById(customerId) != null;
    }

    public CustomerView getView() {
        return view;
    }

    // Method for MainView compatibility
    public void handleAddCustomerWithPersonId(String customerId, String personId,
                                              String firstname, String surname,
                                              String contact, String email, String password) {
        Customer customer;
        if (personId.trim().isEmpty()) {
            customer = new Customer(customerId, firstname, surname, contact, email, password);
        } else {
            customer = new Customer(customerId, personId, firstname, surname, contact, email, password);
        }
        addCustomer(customer);
    }

    public void handleSearchCustomerById(String customerId) {
        Customer customer = dao.getCustomerById(customerId);
        if (customer != null) {
            view.showMessage("Customer found: " + customer.getFirstname() + " " + customer.getSurname());
        } else {
            view.showError("Customer not found!");
        }
    }
}