package ui;

import dao.GroundDAO;
import model.Ground;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for GroundManagement.fxml
 * Handles full CRUD for sports grounds using GroundDAO.
 * Admins can add/update/delete; customers see a read-only view.
 */
public class GroundManagementController implements Initializable {

    @FXML private TableView<Ground> groundTable;
    @FXML private TableColumn<Ground, Integer> colId;
    @FXML private TableColumn<Ground, String>  colName;
    @FXML private TableColumn<Ground, String>  colType;
    @FXML private TableColumn<Ground, String>  colLocation;
    @FXML private TableColumn<Ground, Double>  colPrice;
    @FXML private TableColumn<Ground, Boolean> colAvailable;

    @FXML private TextField     nameField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextField     locationField;
    @FXML private TextField     priceField;
    @FXML private TextField     capacityField;
    @FXML private CheckBox      availableCheckBox;
    @FXML private Label         formErrorLabel;
    @FXML private TextField     searchField;

    @FXML private Button addBtn;
    @FXML private Button updateBtn;
    @FXML private Button deleteBtn;

    private final GroundDAO groundDAO = new GroundDAO();
    private ObservableList<Ground> masterList;
    private FilteredList<Ground> filteredList;
    private Ground selectedGround = null;

    private static final List<String> SPORT_TYPES = Arrays.asList(
        "Football", "Cricket", "Basketball", "Badminton",
        "Tennis", "Volleyball", "Hockey", "Baseball", "Rugby", "Other"
    );

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupColumns();
        typeComboBox.setItems(FXCollections.observableArrayList(SPORT_TYPES));
        typeComboBox.setValue("Football");
        availableCheckBox.setSelected(true);

        // Restrict edit controls for customer role
        boolean isAdmin = SessionManager.isAdmin();
        addBtn.setVisible(isAdmin);
        updateBtn.setVisible(isAdmin);
        deleteBtn.setVisible(isAdmin);
        nameField.setEditable(isAdmin);
        typeComboBox.setDisable(!isAdmin);
        locationField.setEditable(isAdmin);
        priceField.setEditable(isAdmin);
        capacityField.setEditable(isAdmin);
        availableCheckBox.setDisable(!isAdmin);

        loadGrounds();
    }

    // ── Table Column Setup ────────────────────────────────────────

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerHour"));

        // Format price column
        colPrice.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("$%.2f", price));
            }
        });

        // Status column with coloured text
        colAvailable.setCellValueFactory(new PropertyValueFactory<>("available"));
        colAvailable.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean available, boolean empty) {
                super.updateItem(available, empty);
                if (empty || available == null) {
                    setText(null);
                    setStyle("");
                } else if (available) {
                    setText("✓ Available");
                    setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                } else {
                    setText("✕ Unavailable");
                    setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                }
            }
        });
    }

    // ── Data Loading ──────────────────────────────────────────────

    private void loadGrounds() {
        masterList = FXCollections.observableArrayList(groundDAO.getAllGrounds());
        filteredList = new FilteredList<>(masterList, p -> true);
        groundTable.setItems(filteredList);
        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    }

    // ── FXML Handlers ─────────────────────────────────────────────

    @FXML
    private void handleRowSelect() {
        Ground g = groundTable.getSelectionModel().getSelectedItem();
        if (g == null) return;
        selectedGround = g;
        nameField.setText(g.getName());
        typeComboBox.setValue(g.getType());
        locationField.setText(g.getLocation());
        priceField.setText(String.valueOf(g.getPricePerHour()));
        availableCheckBox.setSelected(g.isAvailable());
        capacityField.clear();
        clearError();
        if (SessionManager.isAdmin()) {
            updateBtn.setDisable(false);
            deleteBtn.setDisable(false);
        }
    }

    @FXML
    private void handleAdd() {
        Ground g = buildGroundFromForm();
        if (g == null) return;
        boolean ok = groundDAO.addGround(g);
        if (ok) {
            AlertHelper.showSuccess("Success", "Ground '" + g.getName() + "' added successfully.");
            handleClear();
            loadGrounds();
        } else {
            showError("Failed to add ground. Please try again.");
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedGround == null) { showError("Please select a ground to update."); return; }
        Ground g = buildGroundFromForm();
        if (g == null) return;
        g.setId(selectedGround.getId());
        boolean ok = groundDAO.updateGround(g);
        if (ok) {
            AlertHelper.showSuccess("Success", "Ground updated successfully.");
            handleClear();
            loadGrounds();
        } else {
            showError("Failed to update ground.");
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedGround == null) { showError("Please select a ground to delete."); return; }
        boolean confirm = AlertHelper.showConfirm("Confirm Delete",
            "Delete ground '" + selectedGround.getName() + "'?\nThis will also remove all related bookings.");
        if (confirm) {
            boolean ok = groundDAO.deleteGround(selectedGround.getId());
            if (ok) {
                AlertHelper.showSuccess("Deleted", "Ground deleted successfully.");
                handleClear();
                loadGrounds();
            } else {
                showError("Failed to delete ground.");
            }
        }
    }

    @FXML
    private void handleClear() {
        selectedGround = null;
        nameField.clear();
        typeComboBox.setValue("Football");
        locationField.clear();
        priceField.clear();
        capacityField.clear();
        availableCheckBox.setSelected(true);
        clearError();
        groundTable.getSelectionModel().clearSelection();
        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase().trim();
        filteredList.setPredicate(g -> {
            if (query.isEmpty()) return true;
            return g.getName().toLowerCase().contains(query)
                || g.getType().toLowerCase().contains(query)
                || g.getLocation().toLowerCase().contains(query);
        });
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        loadGrounds();
    }

    // ── Helpers ───────────────────────────────────────────────────

    private Ground buildGroundFromForm() {
        String name     = nameField.getText().trim();
        String type     = typeComboBox.getValue();
        String location = locationField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (name.isEmpty())     { showError("Ground name is required."); return null; }
        if (type == null)       { showError("Sport type is required."); return null; }
        if (location.isEmpty()) { showError("Location is required."); return null; }
        if (priceStr.isEmpty()) { showError("Hourly rate is required."); return null; }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Hourly rate must be a positive number.");
            return null;
        }

        return new Ground(name, type, price, location, availableCheckBox.isSelected());
    }

    private void showError(String msg) { formErrorLabel.setText(msg); }
    private void clearError()          { formErrorLabel.setText(""); }
}
