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
 * Controller for AdminDashboard.fxml
 * Manages sidebar navigation and loads sub-screens into contentArea.
 */
public class AdminDashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label sidebarUserLabel;

    // Sidebar buttons (for active-state highlighting)
    @FXML private Button btnUsers;
    @FXML private Button btnGrounds;
    @FXML private Button btnBookings;
    @FXML private Button btnRevenue;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (SessionManager.getCurrentUser() != null) {
            sidebarUserLabel.setText("Admin: " + SessionManager.getCurrentUser().getUsername());
        }
        // Load the default home screen (Ground Management)
        showGroundManagement();
    }

    @FXML
    public void showUserManagement() {
        loadContent("/fxml/UserManagement.fxml");
        setActive(btnUsers);
    }

    @FXML
    public void showGroundManagement() {
        loadContent("/fxml/GroundManagement.fxml");
        setActive(btnGrounds);
    }

    @FXML
    public void showBookingHistory() {
        loadContent("/fxml/BookingHistory.fxml");
        setActive(btnBookings);
    }

    @FXML
    public void showRevenueDashboard() {
        loadContent("/fxml/RevenueDashboard.fxml");
        setActive(btnRevenue);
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
        Button[] allBtns = {btnUsers, btnGrounds, btnBookings, btnRevenue};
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
