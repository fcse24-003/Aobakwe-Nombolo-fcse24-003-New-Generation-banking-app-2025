
// src/Main.java
import controller.MainController;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        System.out.println("NextGen Bank -Application");
        System.out.println("============================================");

        MainController controller = new MainController();

        try {
            controller.initializeComponents(primaryStage);
            
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}