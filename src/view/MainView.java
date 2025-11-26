package view;

import controller.MainController;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class MainView {
    private Stage primaryStage;
    private MainController controller;

    // Default constructor
    public MainView() {
    }

    // Constructor with parameters
    public MainView(Stage primaryStage, MainController controller) {
        this.primaryStage = primaryStage;
        this.controller = controller;
    }

    private void applyStylesheet(Scene scene) {
        try {
            // Adjust path to match your resources folder inside 'view'
            String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("CSS file not found: " + e.getMessage());
        }
    }

    public void showLoginScreen() {
        LoginView loginView = new LoginView(this);
        Scene scene = new Scene(loginView.getView(), 800, 600);
        applyStylesheet(scene);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showCustomerDashboard(String customerId) {
        CustomerDashboardView customerView = new CustomerDashboardView(this, customerId);
        Scene scene = new Scene(customerView.getView(), 1024, 768);
        applyStylesheet(scene);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showBankDashboard() {
        BankDashboardView bankView = new BankDashboardView(this);
        Scene scene = new Scene(bankView.getView(), 1200, 800);
        applyStylesheet(scene);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public MainController getController() {
        return controller;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
