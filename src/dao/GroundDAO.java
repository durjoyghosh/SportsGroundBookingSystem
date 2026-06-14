package dao;

import model.Ground;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GroundDAO {

    public boolean addGround(Ground ground) {
        String sql = "INSERT INTO grounds (name, type, price_per_hour, location, is_available) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ground.getName());
            pstmt.setString(2, ground.getType());
            pstmt.setDouble(3, ground.getPricePerHour());
            pstmt.setString(4, ground.getLocation());
            pstmt.setInt(5, ground.isAvailable() ? 1 : 0);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding ground: " + e.getMessage());
            return false;
        }
    }

    public boolean updateGround(Ground ground) {
        String sql = "UPDATE grounds SET name = ?, type = ?, price_per_hour = ?, location = ?, is_available = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ground.getName());
            pstmt.setString(2, ground.getType());
            pstmt.setDouble(3, ground.getPricePerHour());
            pstmt.setString(4, ground.getLocation());
            pstmt.setInt(5, ground.isAvailable() ? 1 : 0);
            pstmt.setInt(6, ground.getId());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating ground: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteGround(int groundId) {
        String sql = "DELETE FROM grounds WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, groundId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting ground: " + e.getMessage());
            return false;
        }
    }

    public Ground getGroundById(int groundId) {
        String sql = "SELECT * FROM grounds WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, groundId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractGroundFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching ground by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Ground> getAllGrounds() {
        List<Ground> grounds = new ArrayList<>();
        String sql = "SELECT * FROM grounds";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                grounds.add(extractGroundFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all grounds: " + e.getMessage());
        }
        return grounds;
    }

    public List<Ground> getAvailableGrounds() {
        List<Ground> grounds = new ArrayList<>();
        String sql = "SELECT * FROM grounds WHERE is_available = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                grounds.add(extractGroundFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching available grounds: " + e.getMessage());
        }
        return grounds;
    }

    public List<Ground> searchGrounds(String query) {
        List<Ground> grounds = new ArrayList<>();
        String sql = "SELECT * FROM grounds WHERE name LIKE ? OR type LIKE ? OR location LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String wildcardQuery = "%" + query + "%";
            pstmt.setString(1, wildcardQuery);
            pstmt.setString(2, wildcardQuery);
            pstmt.setString(3, wildcardQuery);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    grounds.add(extractGroundFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching grounds: " + e.getMessage());
        }
        return grounds;
    }

    private Ground extractGroundFromResultSet(ResultSet rs) throws SQLException {
        Ground ground = new Ground();
        ground.setId(rs.getInt("id"));
        ground.setName(rs.getString("name"));
        ground.setType(rs.getString("type"));
        ground.setPricePerHour(rs.getDouble("price_per_hour"));
        ground.setLocation(rs.getString("location"));
        ground.setAvailable(rs.getInt("is_available") == 1);
        return ground;
    }
}
