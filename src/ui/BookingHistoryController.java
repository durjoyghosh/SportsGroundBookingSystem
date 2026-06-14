package ui;

import dao.BookingDAO;
import dao.GroundDAO;
import dao.UserDAO;
import model.Booking;
import model.Ground;
import model.User;
import service.BookingService;
import javafx.beans.property.SimpleStringProperty;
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
 * Controller for BookingHistory.fxml.
 * Admins see all bookings; customers see only their own.
 * Supports cancel and payment (Admin only) actions.
 */
public class BookingHistoryController implements Initializable {

    @FXML private TableView<Booking>           bookingTable;
    @FXML private TableColumn<Booking,Integer> colId;
    @FXML private TableColumn<Booking,String>  colGroundName;
    @FXML private TableColumn<Booking,String>  colDate;
    @FXML private TableColumn<Booking,String>  colStart;
    @FXML private TableColumn<Booking,String>  colEnd;
    @FXML private TableColumn<Booking,Double>  colAmount;
    @FXML private TableColumn<Booking,String>  colStatus;
    @FXML private TableColumn<Booking,Integer> colUserId;

    @FXML private Label        pageTitle;
    @FXML private Label        pageSubtitle;
    @FXML private TextField    searchField;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private Button       cancelBtn;
    @FXML private Button       payBtn;
    @FXML private Label        selectionLabel;

    private final BookingDAO    bookingDAO    = new BookingDAO();
    private final GroundDAO     groundDAO     = new GroundDAO();
    private final BookingService bookingService = new BookingService();
    private final UserDAO       userDAO        = new UserDAO();

    private ObservableList<Booking> masterList;
    private FilteredList<Booking>   filteredList;
    private Booking selectedBooking = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupColumns();
        setupFilters();

        boolean isAdmin = SessionManager.isAdmin();
        if (isAdmin) {
            pageTitle.setText("All Bookings");
            pageSubtitle.setText("Manage every booking in the system");
            payBtn.setVisible(true);
        } else {
            pageTitle.setText("My Bookings");
            pageSubtitle.setText("View and manage your own bookings");
            payBtn.setVisible(false);
            colUserId.setVisible(false);
        }

        loadBookings();
    }

    // ── Column Setup ──────────────────────────────────────────────

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("bookingDate"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endTime"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));

        // Format amount column
        colAmount.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        // Ground name — resolve from groundId
        colGroundName.setCellValueFactory(cellData -> {
            int gid = cellData.getValue().getGroundId();
            Ground g = groundDAO.getGroundById(gid);
            return new SimpleStringProperty(g != null ? g.getName() : "#" + gid);
        });

        // Status with colour — colStatus is TableColumn<Booking,String>, cell must use String
        colStatus.setCellValueFactory(cellData -> {
            Booking.Status s = cellData.getValue().getStatus();
            return new javafx.beans.property.SimpleStringProperty(s == null ? "" : s.name());
        });
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null || status.isEmpty()) { setText(null); setStyle(""); return; }
                setText(status);
                switch (status) {
                    case "CONFIRMED" -> setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    case "PENDING"   -> setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;");
                    default          -> setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                }
            }
        });
    }

    private void setupFilters() {
        statusFilterCombo.setItems(FXCollections.observableArrayList(
            "All", "PENDING", "CONFIRMED", "CANCELLED"
        ));
        statusFilterCombo.setValue("All");
        statusFilterCombo.setOnAction(e -> applyFilter());
    }

    // ── Data Loading ──────────────────────────────────────────────

    private void loadBookings() {
        List<Booking> raw;
        if (SessionManager.isAdmin()) {
            raw = bookingDAO.getAllBookings();
        } else {
            int uid = SessionManager.getCurrentUser().getId();
            raw = bookingDAO.getBookingsByUserId(uid);
        }
        masterList   = FXCollections.observableArrayList(raw);
        filteredList = new FilteredList<>(masterList, p -> true);
        bookingTable.setItems(filteredList);
        resetActions();
    }

    // ── FXML Handlers ─────────────────────────────────────────────

    @FXML
    private void handleRowSelect() {
        selectedBooking = bookingTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) { resetActions(); return; }

        boolean notCancelled = selectedBooking.getStatus() != Booking.Status.CANCELLED;
        cancelBtn.setDisable(!notCancelled);
        selectionLabel.setText("Selected: Booking #" + selectedBooking.getId());

        if (SessionManager.isAdmin()) {
            boolean isPending = selectedBooking.getStatus() == Booking.Status.PENDING;
            payBtn.setDisable(!isPending);
        }
    }

    @FXML
    private void handleCancel() {
        if (selectedBooking == null) return;
        boolean confirm = AlertHelper.showConfirm("Cancel Booking",
            "Cancel Booking #" + selectedBooking.getId() + "?\nThis action cannot be undone.");
        if (!confirm) return;

        boolean isAdmin = SessionManager.isAdmin();
        int uid = SessionManager.getCurrentUser().getId();
        String result = bookingService.cancelBooking(selectedBooking.getId(), uid, isAdmin);

        if (result.startsWith("Success")) {
            AlertHelper.showSuccess("Cancelled", result);
            loadBookings();
        } else {
            AlertHelper.showError("Error", result);
        }
    }

    @FXML
    private void handlePayment() {
        if (selectedBooking == null) return;
        if (selectedBooking.getStatus() != Booking.Status.PENDING) {
            AlertHelper.showWarning("Invalid Action", "Only PENDING bookings can be paid."); return;
        }
        boolean confirm = AlertHelper.showConfirm("Process Payment",
            "Mark Booking #" + selectedBooking.getId() + " as CONFIRMED (Card payment)?");
        if (!confirm) return;

        String result = bookingService.processPayment(selectedBooking.getId(), "Card");
        if (result.startsWith("Success")) {
            AlertHelper.showSuccess("Payment Done", result);
            loadBookings();
        } else {
            AlertHelper.showError("Payment Error", result);
        }
    }

    @FXML
    private void handleSearch() {
        applyFilter();
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        statusFilterCombo.setValue("All");
        loadBookings();
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void applyFilter() {
        String query  = searchField.getText().toLowerCase().trim();
        String status = statusFilterCombo.getValue();

        filteredList.setPredicate(b -> {
            // Status filter
            if (status != null && !"All".equals(status)
                && !b.getStatus().name().equals(status)) return false;
            // Text search on date, ground id
            if (!query.isEmpty()) {
                Ground g = groundDAO.getGroundById(b.getGroundId());
                String groundName = g != null ? g.getName().toLowerCase() : "";
                return groundName.contains(query)
                    || b.getBookingDate().contains(query)
                    || String.valueOf(b.getId()).contains(query);
            }
            return true;
        });
    }

    private void resetActions() {
        cancelBtn.setDisable(true);
        payBtn.setDisable(true);
        selectionLabel.setText("Select a row to perform actions");
    }
}
