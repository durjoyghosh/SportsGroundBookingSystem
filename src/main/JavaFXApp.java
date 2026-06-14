package main;

import ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX Application entry point.
 * Launch this class (not MainApp) to start the GUI version.
 */
public class JavaFXApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Register the primary stage with the SceneManager
        SceneManager.setPrimaryStage(primaryStage);

        // Window configuration
        primaryStage.setTitle("Smart Sports Ground Booking & Management System");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setWidth(1100);
        primaryStage.setHeight(720);

        // Navigate to the Login screen
        SceneManager.switchTo("/fxml/Login.fxml");

        primaryStage.show();
    }

    /**
     * Main method — required to launch from IDEs that don't support JavaFX launch directly.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
