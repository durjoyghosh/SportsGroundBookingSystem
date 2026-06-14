package ui;

import dao.UserDAO;
import model.User;
import util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for Register.fxml
 * Handles user registration with form validation.
 */
public class RegisterController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.getItems().addAll("CUSTOMER", "ADMIN");
        roleComboBox.setValue("CUSTOMER");
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String password = passwordField.getText().trim();
        String confirm  = confirmPasswordField.getText().trim();
        String roleStr  = roleComboBox.getValue();

        // Validation chain
        if (username.isEmpty()) { showError("Username is required."); return; }
        if (!ValidationUtil.isValidUsername(username)) {
            showError("Username must be 4–20 alphanumeric characters (letters, digits, underscore)."); return;
        }
        if (email.isEmpty()) { showError("Email is required."); return; }
        if (!ValidationUtil.isValidEmail(email)) {
            showError("Please enter a valid email address."); return;
        }
        if (password.isEmpty()) { showError("Password is required."); return; }
        if (!ValidationUtil.isValidPassword(password)) {
            showError("Password must be at least 6 characters long."); return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match."); return;
        }

        // Check username uniqueness
        if (userDAO.getUserByUsername(username) != null) {
            showError("Username '" + username + "' is already taken. Please choose another."); return;
        }

        // Build and persist user
        User.Role role = "ADMIN".equals(roleStr) ? User.Role.ADMIN : User.Role.CUSTOMER;
        User newUser = new User(username, password, email, role);
        boolean success = userDAO.registerUser(newUser);

        if (success) {
            AlertHelper.showSuccess("Registration Successful",
                "Welcome, " + username + "! Your account has been created.\nYou can now log in.");
            SceneManager.switchTo("/fxml/Login.fxml");
        } else {
            showError("Registration failed. The email may already be in use.");
        }
    }

    @FXML
    private void handleGoToLogin() {
        SceneManager.switchTo("/fxml/Login.fxml");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }
}
