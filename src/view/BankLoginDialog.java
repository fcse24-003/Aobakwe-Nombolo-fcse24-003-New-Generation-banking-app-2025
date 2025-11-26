package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import service.LoginService;
import javafx.application.Platform;

public class BankLoginDialog extends Dialog<Boolean> {
    @SuppressWarnings("unused") // Field is used in constructor
    private MainView mainView;
    @SuppressWarnings("unused") // Field is used in constructor
    private LoginService loginService;

    public BankLoginDialog(MainView mainView, LoginService loginService) {
        this.mainView = mainView;
        this.loginService = loginService;

        setTitle("Bank Staff Login");
        setHeaderText("Enter Bank Staff Credentials");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);

        getDialogPane().setContent(grid);

        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        // Set focus to username field initially
        Platform.runLater(() -> usernameField.requestFocus());

        setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                String username = usernameField.getText().trim();
                String password = passwordField.getText();

                if (username.isEmpty() || password.isEmpty()) {
                    mainView.showMessage(Alert.AlertType.WARNING, "Input Required",
                            "Please enter both username and password");
                    return false;
                }

                // Validate bank staff credentials using LoginService
                try {
                    boolean isValid = loginService.validateBankCredentials(username, password);

                    if (isValid) {
                        mainView.showMessage(Alert.AlertType.INFORMATION, "Login Successful",
                                "Welcome, Bank Staff!");
                        mainView.showBankDashboard();
                        return true;
                    } else {
                        mainView.showMessage(Alert.AlertType.ERROR, "Login Failed",
                                "Invalid bank staff credentials. Please try again.");
                        return false;
                    }
                } catch (Exception e) {
                    mainView.showMessage(Alert.AlertType.ERROR, "Login Error",
                            "An error occurred during authentication: " + e.getMessage());
                    return false;
                }
            }
            return false;
        });
    }
}