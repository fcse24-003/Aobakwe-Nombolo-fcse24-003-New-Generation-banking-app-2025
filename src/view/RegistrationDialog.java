package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import service.LoginService;

public class RegistrationDialog extends Dialog<Boolean> {
    private MainView mainView;
    private LoginService loginService;

    public RegistrationDialog(MainView mainView, LoginService loginService) {
        this.mainView = mainView;
        this.loginService = loginService;

        setTitle("Customer Registration");
        setHeaderText("Register New Customer");

        // Create form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField customerIdField = new TextField();
        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        PasswordField passwordField = new PasswordField();
        PasswordField confirmPasswordField = new PasswordField();

        grid.add(new Label("Customer ID:"), 0, 0);
        grid.add(customerIdField, 1, 0);
        grid.add(new Label("First Name:"), 0, 1);
        grid.add(firstNameField, 1, 1);
        grid.add(new Label("Last Name:"), 0, 2);
        grid.add(lastNameField, 1, 2);
        grid.add(new Label("Email:"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(new Label("Phone:"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(new Label("Password:"), 0, 5);
        grid.add(passwordField, 1, 5);
        grid.add(new Label("Confirm Password:"), 0, 6);
        grid.add(confirmPasswordField, 1, 6);

        getDialogPane().setContent(grid);

        // Add buttons
        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        // Result converter
        setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                // Validate and register customer
                return validateAndRegister(
                        customerIdField.getText().trim(),
                        firstNameField.getText().trim(),
                        lastNameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        passwordField.getText(),
                        confirmPasswordField.getText()
                );
            }
            return false;
        });
    }

    private boolean validateAndRegister(String customerId, String firstName, String lastName,
                                        String email, String phone, String password, String confirmPassword) {
        // Validate inputs
        if (!validateInputs(customerId, firstName, lastName, email, phone, password, confirmPassword)) {
            return false;
        }

        // Register customer using LoginService
        try {
            boolean success = loginService.registerCustomer(customerId, firstName, lastName, phone, email, password);

            if (success) {
                mainView.showMessage(Alert.AlertType.INFORMATION, "Registration Successful",
                        "Customer registered successfully! You can now login with your credentials.");
                return true;
            } else {
                mainView.showMessage(Alert.AlertType.ERROR, "Registration Failed",
                        "Failed to register customer. Customer ID may already exist or there was a database error.");
                return false;
            }
        } catch (Exception e) {
            mainView.showMessage(Alert.AlertType.ERROR, "Registration Error",
                    "An error occurred during registration: " + e.getMessage());
            return false;
        }
    }

    private boolean validateInputs(String customerId, String firstName, String lastName,
                                   String email, String phone, String password, String confirmPassword) {
        StringBuilder errorMessage = new StringBuilder();

        // Check required fields
        if (customerId.isEmpty()) {
            errorMessage.append("• Customer ID is required\n");
        } else if (customerId.length() < 3) {
            errorMessage.append("• Customer ID must be at least 3 characters\n");
        }

        if (firstName.isEmpty()) {
            errorMessage.append("• First Name is required\n");
        }

        if (lastName.isEmpty()) {
            errorMessage.append("• Last Name is required\n");
        }

        if (email.isEmpty()) {
            errorMessage.append("• Email is required\n");
        } else if (!isValidEmail(email)) {
            errorMessage.append("• Please enter a valid email address\n");
        }

        if (phone.isEmpty()) {
            errorMessage.append("• Phone number is required\n");
        }

        if (password.isEmpty()) {
            errorMessage.append("• Password is required\n");
        } else if (password.length() < 6) {
            errorMessage.append("• Password must be at least 6 characters\n");
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {
            errorMessage.append("• Passwords do not match\n");
        }

        // If there are validation errors, show them and return false
        if (errorMessage.length() > 0) {
            mainView.showMessage(Alert.AlertType.ERROR, "Validation Error", errorMessage.toString());
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        // Basic email validation
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}