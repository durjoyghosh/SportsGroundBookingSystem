package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Centralised scene-switching utility.
 * All navigation in the application goes through this class.
 */
public class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {}

    /** Must be called once from JavaFXApp.start() with the primary stage. */
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Switches the current scene to the specified FXML.
     * @param fxmlPath resource path e.g. "/fxml/Login.fxml"
     */
    public static void switchTo(String fxmlPath) {
        try {
            URL resource = SceneManager.class.getResource(fxmlPath);
            if (resource == null) {
                System.err.println("FXML not found: " + fxmlPath);
                AlertHelper.showError("Navigation Error", "Screen not found: " + fxmlPath);
                return;
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Scene scene = new Scene(root);

            // Apply global stylesheet
            URL css = SceneManager.class.getResource("/css/styles.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showError("Navigation Error", "Could not load screen: " + e.getMessage());
        }
    }

    /**
     * Switches to a FXML and returns the controller for further configuration.
     */
    public static <T> T switchToAndGetController(String fxmlPath) {
        try {
            URL resource = SceneManager.class.getResource(fxmlPath);
            if (resource == null) {
                AlertHelper.showError("Navigation Error", "Screen not found: " + fxmlPath);
                return null;
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Scene scene = new Scene(root);

            URL css = SceneManager.class.getResource("/css/styles.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            primaryStage.setScene(scene);
            primaryStage.show();
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showError("Navigation Error", "Could not load screen: " + e.getMessage());
            return null;
        }
    }
}
