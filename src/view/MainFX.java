package view;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import controller.MainController;

public class MainFX extends Application {

    private Stage primaryStage;
    private MainController mainController;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("NextGen Banking System");
        this.primaryStage.setMinWidth(800);
        this.primaryStage.setMinHeight(600);

        // Initialize the main controller
        mainController = new MainController();
        mainController.initializeComponents(primaryStage);
    }

    public void showMessage(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}