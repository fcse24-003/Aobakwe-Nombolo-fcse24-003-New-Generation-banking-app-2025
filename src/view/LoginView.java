// src/view/LoginView.java
package view;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import model.Customer;
import service.LoginService;

public class LoginView {

    /** The central navigation view – gives us access to the controller and stage */
    private final MainView mainView;

    private VBox root;                     // the whole login screen
    private TextField customerIdField;
    private PasswordField passwordField;
    private Button loginButton;
    private Button registerButton;
    private Button bankLoginButton;
    private ProgressIndicator progressIndicator;
    private final LoginService loginService = new LoginService();

    /* --------------------------------------------------------------------- */
    public LoginView(MainView mainView) {
        this.mainView = mainView;
        createView();
    }

    /* --------------------------------------------------------------------- */
    private void createView() {
        // ------------------- Header -------------------
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 0, 30, 0));

        Label title = new Label("NextGen Bank");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.DARKBLUE);

        Label subtitle = new Label("Secure Banking System");
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitle.setTextFill(Color.GRAY);

        header.getChildren().addAll(title, subtitle);

        // ------------------- Form container -------------------
        VBox formBox = new VBox(20);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(400);
        formBox.setPadding(new Insets(40, 50, 40, 50));
        formBox.setStyle(
                "-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                        "-fx-border-radius: 10; -fx-background-radius: 10;");

        // ----- Customer login section -----
        Label custHeader = new Label("Customer Login");
        custHeader.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        custHeader.setTextFill(Color.DARKBLUE);

        VBox custForm = new VBox(15);
        custForm.setAlignment(Pos.CENTER);

        // Customer ID
        VBox idBox = new VBox(5);
        Label idLbl = new Label("Customer ID");
        idLbl.setFont(Font.font("Arial", 12));
        idLbl.setTextFill(Color.DARKGRAY);
        customerIdField = new TextField();
        customerIdField.setPromptText("Enter your Customer ID");
        customerIdField.setPrefHeight(40);
        styleField(customerIdField);
        idBox.getChildren().addAll(idLbl, customerIdField);

        // Password
        VBox pwdBox = new VBox(5);
        Label pwdLbl = new Label("Password");
        pwdLbl.setFont(Font.font("Arial", 12));
        pwdLbl.setTextFill(Color.DARKGRAY);
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(40);
        styleField(passwordField);
        pwdBox.getChildren().addAll(pwdLbl, passwordField);

        // Login button + spinner
        HBox btnBox = new HBox(10);
        btnBox.setAlignment(Pos.CENTER);
        loginButton = new Button("Login as Customer");
        loginButton.setPrefHeight(45);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle(
                "-fx-background-color: #2c5aa0; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-background-radius: 5;");
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(20, 20);
        btnBox.getChildren().addAll(loginButton, progressIndicator);

        custForm.getChildren().addAll(custHeader, idBox, pwdBox, btnBox);

        // ----- Separator -----
        Separator sep = new Separator();
        sep.setPadding(new Insets(20, 0, 20, 0));

        // ----- Other options -----
        VBox options = new VBox(10);
        options.setAlignment(Pos.CENTER);

        registerButton = new Button("Register New Customer");
        styleSecondaryButton(registerButton);

        bankLoginButton = new Button("Bank Staff Login");
        styleSecondaryButton(bankLoginButton);

        options.getChildren().addAll(registerButton, bankLoginButton);

        // ----- Assemble form -----
        formBox.getChildren().addAll(custForm, sep, options);

        // ------------------- Root layout -------------------
        root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #f8f9fa, #e9ecef);");
        root.getChildren().addAll(header, formBox);

        bindActions();
        bindValidation();
        root.requestFocus();
    }

    /* --------------------------------------------------------------------- */
    private void styleField(TextInputControl field) {
        field.setStyle(
                "-fx-border-color: #cccccc; -fx-border-radius: 5; " +
                        "-fx-background-radius: 5; -fx-padding: 10;");
    }

    private void styleSecondaryButton(Button btn) {
        btn.setPrefHeight(40);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
                "-fx-background-color: #f8f9fa; -fx-text-fill: #2c5aa0; " +
                        "-fx-border-color: #2c5aa0; -fx-border-radius: 5; " +
                        "-fx-background-radius: 5;");
    }

    /* --------------------------------------------------------------------- */
    private void bindActions() {
        loginButton.setOnAction(e -> performCustomerLogin());
        registerButton.setOnAction(e -> showRegistrationDialog());
        bankLoginButton.setOnAction(e -> showBankLoginDialog());

        // Enter key on password field → login
        passwordField.setOnAction(e -> performCustomerLogin());

        // Tab navigation
        setupTabNavigation();

        // ESC clears fields
        root.setOnKeyPressed(ev -> {
            if (ev.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                clearFields();
                customerIdField.requestFocus();
            }
        });
    }

    private void setupTabNavigation() {
        // Create focus traversal array
        Control[] focusOrder = new Control[] {
            customerIdField, passwordField, loginButton, 
            registerButton, bankLoginButton
        };

        for (int i = 0; i < focusOrder.length; i++) {
            final int index = i;
            focusOrder[i].setOnKeyPressed(ev -> {
                if (ev.getCode() == javafx.scene.input.KeyCode.TAB) {
                    if (ev.isShiftDown()) {
                        // Shift+Tab: move to previous
                        int prevIndex = (index - 1 + focusOrder.length) % focusOrder.length;
                        focusOrder[prevIndex].requestFocus();
                    } else {
                        // Tab: move to next
                        int nextIndex = (index + 1) % focusOrder.length;
                        focusOrder[nextIndex].requestFocus();
                    }
                    ev.consume();
                }
            });
        }
    }

    /* --------------------------------------------------------------------- */
    private void bindValidation() {
        // Only alphanumerics in Customer ID
        customerIdField.textProperty().addListener((obs, old, nw) -> {
            if (!nw.matches("[a-zA-Z0-9]*")) customerIdField.setText(old);
            clearError(customerIdField);
        });

        // Enable/disable login button
        Runnable check = () -> loginButton.setDisable(
                customerIdField.getText().trim().isEmpty() ||
                        passwordField.getText().trim().isEmpty());

        customerIdField.textProperty().addListener((o, ov, nv) -> check.run());
        passwordField.textProperty().addListener((o, ov, nv) -> check.run());
    }

    /* --------------------------------------------------------------------- */
    private void performCustomerLogin() {
        String cid = customerIdField.getText().trim();
        String pwd = passwordField.getText();

        if (!validateForm()) return;

        setLoading(true);

        new Thread(() -> {
            try {
                Customer cust = loginService.loginCustomer(cid, pwd);
                Platform.runLater(() -> {
                    setLoading(false);
                    if (cust != null) {
                        mainView.getController().showCustomerDashboard(cid);
                    } else {
                        showLoginError();
                        shakeForm();
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    setLoading(false);
                    mainView.showMessage(Alert.AlertType.ERROR, "Login Error",
                            "Authentication service failed: " + ex.getMessage());
                });
            }
        }).start();
    }

    /* --------------------------------------------------------------------- */
    private boolean validateForm() {
        clearAllErrors();
        boolean ok = true;

        String cid = customerIdField.getText().trim();
        if (cid.isEmpty()) { markError(customerIdField, "Customer ID required"); ok = false; }
        else if (cid.length() < 3) { markError(customerIdField, "At least 3 characters"); ok = false; }

        String pwd = passwordField.getText();
        if (pwd.isEmpty()) { markError(passwordField, "Password required"); ok = false; }
        else if (pwd.length() < 4) { markError(passwordField, "At least 4 characters"); ok = false; }

        return ok;
    }

    private void markError(Control c, String msg) {
        c.setStyle("-fx-border-color: #dc3545; -fx-border-width: 2; -fx-border-radius: 5;");
        // auto-clear when user types
        if (c instanceof TextInputControl tic) {
            tic.textProperty().addListener((o, ov, nv) -> {
                if (!nv.isEmpty()) clearError(c);
            });
        }
    }

    private void clearError(Control c) {
        c.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-border-radius: 5;");
    }

    private void clearAllErrors() {
        clearError(customerIdField);
        clearError(passwordField);
    }

    /* --------------------------------------------------------------------- */
    private void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        progressIndicator.setVisible(loading);
        registerButton.setDisable(loading);
        bankLoginButton.setDisable(loading);
        customerIdField.setDisable(loading);
        passwordField.setDisable(loading);

        if (loading) {
            loginButton.setText("Logging in...");
            loginButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        } else {
            loginButton.setText("Login as Customer");
            loginButton.setStyle("-fx-background-color: #2c5aa0; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        }
    }

    private void showLoginError() {
        mainView.showMessage(Alert.AlertType.ERROR, "Login Failed",
                "Invalid Customer ID or Password. Please try again.");
        passwordField.clear();
        passwordField.requestFocus();
    }

    private void shakeForm() {
        TranslateTransition tt = new TranslateTransition(Duration.millis(100), root);
        tt.setFromX(0);
        tt.setByX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.play();
    }

    /* --------------------------------------------------------------------- */
    private void showRegistrationDialog() {
        RegistrationDialog dlg = new RegistrationDialog(mainView, loginService);
        dlg.showAndWait().ifPresent(success -> {
            if (success) {
                mainView.showMessage(Alert.AlertType.INFORMATION, "Registration",
                        "Registration completed successfully!");
                clearFields();
            }
        });
    }

    private void showBankLoginDialog() {
        BankLoginDialog dlg = new BankLoginDialog(mainView, loginService);
        dlg.showAndWait().ifPresent(ok -> {
            if (ok) mainView.getController().showBankDashboard();
        });
    }

    /* --------------------------------------------------------------------- */
    private void clearFields() {
        customerIdField.clear();
        passwordField.clear();
        clearAllErrors();
    }

    /** Returns the root node that should be placed in the Scene */
    public VBox getView() {
        return root;
    }

    /** Call when returning to the login screen (clears fields, resets focus) */
    public void reset() {
        clearFields();
        setLoading(false);
        customerIdField.requestFocus();
    }
}