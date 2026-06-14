package ui;

import dao.UserDAO;
import model.User;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for Login.fxml
 * Handles login form submission and role-based navigation.
 */
public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label errorLabel;
    @FXML private Button loginBtn;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.getItems().addAll("ADMIN", "CUSTOMER");
        roleComboBox.setValue("CUSTOMER");

        // Allow pressing Enter to submit
        passwordField.setOnAction(e -> handleLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());

        // Clear error on typing
        usernameField.textProperty().addListener((o, old, nw) -> clearError());
        passwordField.textProperty().addListener((o, old, nw) -> clearError());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String selectedRole = roleComboBox.getValue();

        // Validation
        if (username.isEmpty()) {
            showError("Please enter your username.");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password.");
            passwordField.requestFocus();
            return;
        }
        if (selectedRole == null) {
            showError("Please select a role.");
            return;
        }

        // Attempt login
        User user = userDAO.loginUser(username, password);
        if (user == null) {
            showError("Invalid username or password. Please try again.");
            passwordField.clear();
            passwordField.requestFocus();
            return;
        }

        // Role mismatch check
        if (!user.getRole().name().equalsIgnoreCase(selectedRole)) {
            showError("Role mismatch. You are registered as " + user.getRole() + ".");
            return;
        }

        // Success — store session and navigate
        SessionManager.login(user);

        if (user.getRole() == User.Role.ADMIN) {
            SceneManager.switchTo("/fxml/AdminDashboard.fxml");
        } else {
            SceneManager.switchTo("/fxml/CustomerDashboard.fxml");
        }
    }

    @FXML
    private void handleGoToRegister() {
        SceneManager.switchTo("/fxml/Register.fxml");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    private void clearError() {
        errorLabel.setText("");
    }
}
