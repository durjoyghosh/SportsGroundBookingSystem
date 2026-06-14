package ui;

import dao.BookingDAO;
import dao.GroundDAO;
import model.Booking;
import model.Ground;
import service.BookingService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for Booking.fxml (Customer booking screen).
 * Calls BookingService for conflict detection and booking creation.
 */
public class BookingController implements Initializable {

    @FXML private ComboBox<Ground>   groundComboBox;
    @FXML private DatePicker         bookingDatePicker;
    @FXML private TextField          startTimeField;
    @FXML private TextField          endTimeField;
    @FXML private Label              groundInfoLabel;
    @FXML private Label              availabilityLabel;
    @FXML private Label              costLabel;
    @FXML private Label              errorLabel;

    // Existing bookings mini-table
    @FXML private TableView<Booking>        existingBookingsTable;
    @FXML private TableColumn<Booking,Integer> colBookingId;
    @FXML private TableColumn<Booking,String>  colStartTime;
    @FXML private TableColumn<Booking,String>  colEndTime;
    @FXML private TableColumn<Booking,String>  colStatus;

    private final GroundDAO     groundDAO     = new GroundDAO();
    private final BookingDAO    bookingDAO    = new BookingDAO();
    private final BookingService bookingService = new BookingService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Populate ground combo
        List<Ground> grounds = groundDAO.getAvailableGrounds();
        groundComboBox.setItems(FXCollections.observableArrayList(grounds));

        // Display ground names in combo
        groundComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Ground g, boolean empty) {
                super.updateItem(g, empty);
                setText(empty || g == null ? null : g.getName() + " (" + g.getType() + ")");
            }
        });
        groundComboBox.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Ground g, boolean empty) {
                super.updateItem(g, empty);
                setText(empty || g == null ? null : g.getName() + " (" + g.getType() + ")");
            }
        });

        // Set minimum date to today
        bookingDatePicker.setDayCellFactory(dp -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        bookingDatePicker.setValue(LocalDate.now().plusDays(1));

        // Set up existing bookings table columns
        colBookingId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colStartTime.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        colEndTime.setCellValueFactory(new PropertyValueFactory<>("endTime"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setText(null); setStyle(""); return; }
                setText(status);
                switch (status) {
                    case "CONFIRMED" -> setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    case "PENDING"   -> setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;");
                    default          -> setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                }
            }
        });
    }

    // ── FXML Handlers ─────────────────────────────────────────────

    @FXML
    private void handleGroundSelected() {
        Ground g = groundComboBox.getValue();
        if (g == null) { groundInfoLabel.setText("—"); return; }
        groundInfoLabel.setText(g.getType() + " | " + g.getLocation() + " | $" +
            String.format("%.2f", g.getPricePerHour()) + "/hr");
        updateCostPreview();
        refreshExistingBookings();
    }

    @FXML
    private void handleCheckAvailability() {
        clearError();
        Ground g     = groundComboBox.getValue();
        LocalDate d  = bookingDatePicker.getValue();
        String start = startTimeField.getText().trim();
        String end   = endTimeField.getText().trim();

        if (g == null || d == null || start.isEmpty() || end.isEmpty()) {
            availabilityLabel.setText("Fill all fields to check availability");
            availabilityLabel.setStyle("-fx-text-fill: -text-muted; -fx-font-size: 13px;");
            costLabel.setText("—");
            return;
        }

        // Validate time format
        LocalTime st, et;
        try {
            st = LocalTime.parse(start);
            et = LocalTime.parse(end);
        } catch (DateTimeParseException e) {
            availabilityLabel.setText("Invalid time format (use HH:MM)");
            availabilityLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 13px;");
            costLabel.setText("—");
            return;
        }

        if (!st.isBefore(et)) {
            availabilityLabel.setText("Start time must be before end time");
            availabilityLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 13px;");
            costLabel.setText("—");
            return;
        }

        boolean available = bookingService.isSlotAvailable(g.getId(), d.toString(), start, end);
        if (available) {
            availabilityLabel.setText("✓ Available");
            availabilityLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 13px;");
        } else {
            availabilityLabel.setText("✕ Already booked");
            availabilityLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 13px;");
        }

        updateCostPreview();
        refreshExistingBookings();
    }

    @FXML
    private void handleBookNow() {
        clearError();

        // Guard: must be logged in as customer
        if (SessionManager.getCurrentUser() == null) {
            showError("You must be logged in to book a ground."); return;
        }

        Ground g     = groundComboBox.getValue();
        LocalDate d  = bookingDatePicker.getValue();
        String start = startTimeField.getText().trim();
        String end   = endTimeField.getText().trim();

        if (g == null)    { showError("Please select a ground."); return; }
        if (d == null)    { showError("Please select a date."); return; }
        if (start.isEmpty()) { showError("Please enter a start time."); return; }
        if (end.isEmpty())   { showError("Please enter an end time."); return; }

        int userId = SessionManager.getCurrentUser().getId();
        String result = bookingService.createBooking(userId, g.getId(), d.toString(), start, end);

        if (result.startsWith("Success")) {
            AlertHelper.showSuccess("Booking Confirmed!", result);
            handleClearForm();
            refreshExistingBookings();
        } else {
            showError(result);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void updateCostPreview() {
        Ground g     = groundComboBox.getValue();
        String start = startTimeField.getText().trim();
        String end   = endTimeField.getText().trim();

        if (g == null || start.isEmpty() || end.isEmpty()) { costLabel.setText("—"); return; }
        try {
            LocalTime st = LocalTime.parse(start);
            LocalTime et = LocalTime.parse(end);
            if (st.isBefore(et)) {
                long mins   = java.time.Duration.between(st, et).toMinutes();
                double hrs  = mins / 60.0;
                double cost = hrs * g.getPricePerHour();
                costLabel.setText(String.format("$%.2f (%.1f hrs)", cost, hrs));
            } else {
                costLabel.setText("—");
            }
        } catch (DateTimeParseException e) {
            costLabel.setText("—");
        }
    }

    private void refreshExistingBookings() {
        Ground g    = groundComboBox.getValue();
        LocalDate d = bookingDatePicker.getValue();
        if (g == null || d == null) {
            existingBookingsTable.setItems(FXCollections.emptyObservableList());
            return;
        }
        List<Booking> bookings = bookingDAO.getBookingsByGroundAndDate(g.getId(), d.toString());
        existingBookingsTable.setItems(FXCollections.observableArrayList(bookings));
    }

    private void handleClearForm() {
        groundComboBox.setValue(null);
        bookingDatePicker.setValue(LocalDate.now().plusDays(1));
        startTimeField.clear();
        endTimeField.clear();
        groundInfoLabel.setText("—");
        availabilityLabel.setText("Select a ground and time");
        availabilityLabel.setStyle("");
        costLabel.setText("—");
        clearError();
        existingBookingsTable.setItems(FXCollections.emptyObservableList());
    }

    private void showError(String msg) { errorLabel.setText(msg); }
    private void clearError()          { errorLabel.setText(""); }
}
