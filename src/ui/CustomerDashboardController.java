package ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for CustomerDashboard.fxml
 * Manages sidebar navigation for the customer user.
 */
public class CustomerDashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label sidebarUserLabel;

    @FXML private Button btnAvailableGrounds;
    @FXML private Button btnBookGround;
    @FXML private Button btnMyBookings;
    @FXML private Button btnProfile;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (SessionManager.getCurrentUser() != null) {
            sidebarUserLabel.setText("Hi, " + SessionManager.getCurrentUser().getUsername());
        }
        // Load the default view (Available Grounds)
        showAvailableGrounds();
    }

    @FXML
    public void showAvailableGrounds() {
        loadContent("/fxml/GroundManagement.fxml"); // read-only ground list
        setActive(btnAvailableGrounds);
    }

    @FXML
    public void showBooking() {
        loadContent("/fxml/Booking.fxml");
        setActive(btnBookGround);
    }

    @FXML
    public void showMyBookings() {
        loadContent("/fxml/BookingHistory.fxml");
        setActive(btnMyBookings);
    }

    @FXML
    public void showProfile() {
        // Show a simple profile label for now
        Label lbl = new Label("👤  Profile: " +
            (SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getEmail() : ""));
        lbl.setStyle("-fx-font-size: 18px; -fx-text-fill: #1e293b; -fx-padding: 40;");
        contentArea.getChildren().setAll(lbl);
        setActive(btnProfile);
    }

    @FXML
    private void handleLogout() {
        boolean confirm = AlertHelper.showConfirm("Logout", "Are you sure you want to log out?");
        if (confirm) {
            SessionManager.logout();
            SceneManager.switchTo("/fxml/Login.fxml");
        }
    }

    private void loadContent(String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                AlertHelper.showError("Navigation Error", "Could not find: " + fxmlPath);
                return;
            }
            Node node = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(node);
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showError("Navigation Error", "Failed to load screen: " + e.getMessage());
        }
    }

    private void setActive(Button activeBtn) {
        Button[] allBtns = {btnAvailableGrounds, btnBookGround, btnMyBookings, btnProfile};
        for (Button btn : allBtns) {
            if (btn == null) continue;
            btn.getStyleClass().remove("sidebar-btn-active");
            if (!btn.getStyleClass().contains("sidebar-btn")) {
                btn.getStyleClass().add("sidebar-btn");
            }
        }
        if (activeBtn != null) {
            activeBtn.getStyleClass().remove("sidebar-btn");
            activeBtn.getStyleClass().add("sidebar-btn-active");
        }
    }
}
