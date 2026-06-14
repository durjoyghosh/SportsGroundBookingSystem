package service;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class RevenueService {

    /**
     * Generates a detailed text revenue report.
     */
    public String generateRevenueReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("          SYSTEM REVENUE REPORT          \n");
        sb.append("=========================================\n");

        double totalRevenue = getTotalRevenue();
        sb.append(String.format("Total Revenue Received (Paid): $%.2f\n\n", totalRevenue));

        sb.append("--- Revenue By Ground Type ---\n");
        Map<String, Double> revenueByType = getRevenueByGroundType();
        if (revenueByType.isEmpty()) {
            sb.append("No bookings or payments recorded yet.\n");
        } else {
            for (Map.Entry<String, Double> entry : revenueByType.entrySet()) {
                sb.append(String.format("- %-12s: $%.2f\n", entry.getKey(), entry.getValue()));
            }
        }
        sb.append("\n");

        sb.append("--- Booking Status Counts ---\n");
        Map<String, Integer> statusCounts = getBookingStatusCounts();
        sb.append(String.format("- Confirmed: %d\n", statusCounts.getOrDefault("CONFIRMED", 0)));
        sb.append(String.format("- Pending  : %d\n", statusCounts.getOrDefault("PENDING", 0)));
        sb.append(String.format("- Cancelled: %d\n", statusCounts.getOrDefault("CANCELLED", 0)));
        sb.append("\n");

        sb.append("--- Ground Popularity (Booked Hours) ---\n");
        Map<String, Double> groundHours = getBookedHoursPerGround();
        if (groundHours.isEmpty()) {
            sb.append("No bookings recorded yet.\n");
        } else {
            for (Map.Entry<String, Double> entry : groundHours.entrySet()) {
                sb.append(String.format("- %-20s: %.2f hours\n", entry.getKey(), entry.getValue()));
            }
        }
        sb.append("=========================================\n");

        return sb.toString();
    }

    private double getTotalRevenue() {
        String sql = "SELECT SUM(amount) FROM payments WHERE status = 'SUCCESS'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total revenue: " + e.getMessage());
        }
        return 0.0;
    }

    private Map<String, Double> getRevenueByGroundType() {
        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT g.type, SUM(p.amount) FROM payments p " +
                     "INNER JOIN bookings b ON p.booking_id = b.id " +
                     "INNER JOIN grounds g ON b.ground_id = g.id " +
                     "WHERE p.status = 'SUCCESS' " +
                     "GROUP BY g.type";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getDouble(2));
            }
        } catch (SQLException e) {
            System.err.println("Error getting revenue by ground type: " + e.getMessage());
        }
        return map;
    }

    private Map<String, Integer> getBookingStatusCounts() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT status, COUNT(*) FROM bookings GROUP BY status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            System.err.println("Error getting booking status counts: " + e.getMessage());
        }
        return map;
    }

    private Map<String, Double> getBookedHoursPerGround() {
        Map<String, Double> map = new HashMap<>();
        // Note: SQLite doesn't support complex time math easily, so we fetch details and compute hours in Java,
        // or we can select ground name, start_time, end_time from active bookings
        String sql = "SELECT g.name, b.start_time, b.end_time FROM bookings b " +
                     "INNER JOIN grounds g ON b.ground_id = g.id " +
                     "WHERE b.status <> 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString(1);
                String startStr = rs.getString(2);
                String endStr = rs.getString(3);
                
                try {
                    java.time.LocalTime start = util.DateTimeUtil.parseTime(startStr);
                    java.time.LocalTime end = util.DateTimeUtil.parseTime(endStr);
                    if (start != null && end != null) {
                        long minutes = java.time.Duration.between(start, end).toMinutes();
                        double hours = minutes / 60.0;
                        map.put(name, map.getOrDefault(name, 0.0) + hours);
                    }
                } catch (Exception ignored) {}
            }
        } catch (SQLException e) {
            System.err.println("Error getting booked hours per ground: " + e.getMessage());
        }
        return map;
    }
}
