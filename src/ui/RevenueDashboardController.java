package ui;

import service.RevenueService;
import util.DBConnection;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.*;
import java.util.*;

/**
 * Controller for RevenueDashboard.fxml.
 * Queries revenue data and populates summary cards and bar charts.
 */
public class RevenueDashboardController implements Initializable {

    @FXML private Label totalRevenueLabel;
    @FXML private Label confirmedCountLabel;
    @FXML private Label pendingCountLabel;
    @FXML private Label cancelledCountLabel;

    @FXML private BarChart<String, Number> revenueByTypeChart;
    @FXML private BarChart<String, Number> bookedHoursChart;

    @FXML private TableView<RevenueRow> revenueTable;
    @FXML private TableColumn<RevenueRow, String> colType;
    @FXML private TableColumn<RevenueRow, Number> colRevenue;
    @FXML private TableColumn<RevenueRow, String> colPercentage;

    private final RevenueService revenueService = new RevenueService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        loadData();
    }

    // ── Table Setup ───────────────────────────────────────────────

    private void setupTable() {
        colType.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().type));
        colRevenue.setCellValueFactory(cd -> new SimpleDoubleProperty(cd.getValue().revenue));
        colRevenue.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Number v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v.doubleValue()));
            }
        });
        colPercentage.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().percentage));
    }

    // ── Data Loading ──────────────────────────────────────────────

    @FXML
    private void handleRefresh() {
        loadData();
    }

    private void loadData() {
        loadSummaryCards();
        loadRevenueByTypeChart();
        loadBookedHoursChart();
        loadRevenueTable();
    }

    private void loadSummaryCards() {
        // Total revenue
        double total = queryDouble(
            "SELECT COALESCE(SUM(amount),0) FROM payments WHERE status='SUCCESS'");
        totalRevenueLabel.setText(String.format("$%.2f", total));

        // Booking status counts
        Map<String, Integer> counts = queryStatusCounts();
        confirmedCountLabel.setText(String.valueOf(counts.getOrDefault("CONFIRMED", 0)));
        pendingCountLabel.setText(String.valueOf(counts.getOrDefault("PENDING", 0)));
        cancelledCountLabel.setText(String.valueOf(counts.getOrDefault("CANCELLED", 0)));
    }

    private void loadRevenueByTypeChart() {
        revenueByTypeChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue ($)");

        String sql = "SELECT g.type, COALESCE(SUM(p.amount),0) " +
                     "FROM payments p " +
                     "JOIN bookings b ON p.booking_id = b.id " +
                     "JOIN grounds g ON b.ground_id = g.id " +
                     "WHERE p.status='SUCCESS' GROUP BY g.type";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                series.getData().add(
                    new XYChart.Data<>(rs.getString(1), rs.getDouble(2)));
            }
        } catch (SQLException e) {
            System.err.println("Revenue chart error: " + e.getMessage());
        }
        revenueByTypeChart.getData().add(series);
    }

    private void loadBookedHoursChart() {
        bookedHoursChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Hours Booked");

        String sql = "SELECT g.name, b.start_time, b.end_time " +
                     "FROM bookings b JOIN grounds g ON b.ground_id = g.id " +
                     "WHERE b.status <> 'CANCELLED'";
        Map<String, Double> hoursMap = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString(1);
                String startStr = rs.getString(2);
                String endStr   = rs.getString(3);
                try {
                    java.time.LocalTime st = util.DateTimeUtil.parseTime(startStr);
                    java.time.LocalTime et = util.DateTimeUtil.parseTime(endStr);
                    if (st != null && et != null) {
                        double hrs = java.time.Duration.between(st, et).toMinutes() / 60.0;
                        hoursMap.merge(name, hrs, Double::sum);
                    }
                } catch (Exception ignored) {}
            }
        } catch (SQLException e) {
            System.err.println("Hours chart error: " + e.getMessage());
        }
        for (Map.Entry<String, Double> e : hoursMap.entrySet()) {
            series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        bookedHoursChart.getData().add(series);
    }

    private void loadRevenueTable() {
        String sql = "SELECT g.type, COALESCE(SUM(p.amount),0) " +
                     "FROM payments p " +
                     "JOIN bookings b ON p.booking_id = b.id " +
                     "JOIN grounds g ON b.ground_id = g.id " +
                     "WHERE p.status='SUCCESS' GROUP BY g.type";
        ObservableList<RevenueRow> rows = FXCollections.observableArrayList();
        List<double[]> rawData = new ArrayList<>();
        List<String> types = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            double grandTotal = queryDouble(
                "SELECT COALESCE(SUM(amount),0) FROM payments WHERE status='SUCCESS'");
            while (rs.next()) {
                String type = rs.getString(1);
                double rev  = rs.getDouble(2);
                String pct  = grandTotal > 0
                    ? String.format("%.1f%%", (rev / grandTotal) * 100) : "0.0%";
                rows.add(new RevenueRow(type, rev, pct));
            }
        } catch (SQLException e) {
            System.err.println("Revenue table error: " + e.getMessage());
        }
        revenueTable.setItems(rows);
    }

    // ── SQL Helpers ───────────────────────────────────────────────

    private double queryDouble(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Query error: " + e.getMessage());
        }
        return 0.0;
    }

    private Map<String, Integer> queryStatusCounts() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT status, COUNT(*) FROM bookings GROUP BY status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
        } catch (SQLException e) {
            System.err.println("Status count error: " + e.getMessage());
        }
        return map;
    }

    // ── Inner Model for Table ─────────────────────────────────────

    public static class RevenueRow {
        public final String type;
        public final double revenue;
        public final String percentage;

        public RevenueRow(String type, double revenue, String percentage) {
            this.type       = type;
            this.revenue    = revenue;
            this.percentage = percentage;
        }
    }
}
