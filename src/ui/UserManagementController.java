package ui;

import dao.UserDAO;
import model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for UserManagement.fxml (Admin only).
 * Lists all users, supports search, role toggle and delete.
 */
public class UserManagementController implements Initializable {

    @FXML private TableView<User>           userTable;
    @FXML private TableColumn<User,Integer> colId;
    @FXML private TableColumn<User,String>  colUsername;
    @FXML private TableColumn<User,String>  colEmail;
    @FXML private TableColumn<User,String>  colRole;

    @FXML private Label     totalUsersLabel;
    @FXML private Label     customerCountLabel;
    @FXML private Label     adminCountLabel;
    @FXML private TextField searchField;
    @FXML private Button    deleteBtn;
    @FXML private Button    toggleRoleBtn;
    @FXML private Label     selectionLabel;

    private final UserDAO userDAO = new UserDAO();
    private ObservableList<User> masterList;
    private FilteredList<User>   filteredList;
    private User selectedUser = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupColumns();
        loadUsers();
    }

    // ── Column Setup ──────────────────────────────────────────────

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        // Colour role column — colRole is TableColumn<User,String>, cell must use String
        colRole.setCellValueFactory(cellData -> {
            User.Role r = cellData.getValue().getRole();
            return new javafx.beans.property.SimpleStringProperty(r == null ? "" : r.name());
        });
        colRole.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null || role.isEmpty()) { setText(null); setStyle(""); return; }
                setText(role);
                setStyle("ADMIN".equals(role)
                    ? "-fx-text-fill: #4f46e5; -fx-font-weight: bold;"
                    : "-fx-text-fill: #16a34a; -fx-font-weight: bold;");
            }
        });
    }

    // ── Data Loading ──────────────────────────────────────────────

    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        masterList   = FXCollections.observableArrayList(users);
        filteredList = new FilteredList<>(masterList, p -> true);
        userTable.setItems(filteredList);
        updateStats(users);
        resetActions();
    }

    private void updateStats(List<User> users) {
        totalUsersLabel.setText(String.valueOf(users.size()));
        long customers = users.stream().filter(u -> u.getRole() == User.Role.CUSTOMER).count();
        long admins    = users.stream().filter(u -> u.getRole() == User.Role.ADMIN).count();
        customerCountLabel.setText(String.valueOf(customers));
        adminCountLabel.setText(String.valueOf(admins));
    }

    // ── FXML Handlers ─────────────────────────────────────────────

    @FXML
    private void handleRowSelect() {
        selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) { resetActions(); return; }

        // Prevent deleting yourself
        boolean isSelf = SessionManager.getCurrentUser() != null &&
            SessionManager.getCurrentUser().getId() == selectedUser.getId();
        deleteBtn.setDisable(isSelf);
        toggleRoleBtn.setDisable(isSelf);
        selectionLabel.setText("Selected: " + selectedUser.getUsername() +
            " [" + selectedUser.getRole() + "]");
    }

    @FXML
    private void handleDelete() {
        if (selectedUser == null) return;
        boolean confirm = AlertHelper.showConfirm("Delete User",
            "Delete user '" + selectedUser.getUsername() + "'?\n" +
            "All their bookings will also be removed.");
        if (!confirm) return;

        boolean ok = userDAO.deleteUser(selectedUser.getId());
        if (ok) {
            AlertHelper.showSuccess("Deleted", "User deleted successfully.");
            loadUsers();
        } else {
            AlertHelper.showError("Error", "Failed to delete user.");
        }
    }

    @FXML
    private void handleToggleRole() {
        if (selectedUser == null) return;
        User.Role newRole = (selectedUser.getRole() == User.Role.ADMIN)
            ? User.Role.CUSTOMER : User.Role.ADMIN;
        boolean confirm = AlertHelper.showConfirm("Toggle Role",
            "Change " + selectedUser.getUsername() + "'s role to " + newRole + "?");
        if (!confirm) return;

        selectedUser.setRole(newRole);
        boolean ok = userDAO.updateUserRole(selectedUser.getId(), newRole);
        if (ok) {
            AlertHelper.showSuccess("Updated", "Role changed to " + newRole + ".");
            loadUsers();
        } else {
            AlertHelper.showError("Error", "Failed to update role.");
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase().trim();
        filteredList.setPredicate(u -> {
            if (query.isEmpty()) return true;
            return u.getUsername().toLowerCase().contains(query)
                || u.getEmail().toLowerCase().contains(query)
                || u.getRole().name().toLowerCase().contains(query);
        });
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        loadUsers();
    }

    private void resetActions() {
        deleteBtn.setDisable(true);
        toggleRoleBtn.setDisable(true);
        selectionLabel.setText("Select a row to perform actions");
    }
}
