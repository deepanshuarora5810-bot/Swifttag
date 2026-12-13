package repository;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * JDBC Repository layer for the blacklisted_vehicles table in MySQL.
 * Replaces the previous HashSet and HashMap storage.
 */
public class BlacklistRepository {

    /**
     * Adds a vehicle to the blacklist (or updates its reason if already blacklisted).
     */
    public void add(String regNumber, String reason) {
        if (regNumber == null) {
            return;
        }
        String sql =
                "INSERT INTO blacklisted_vehicles (vehicle_reg_number, reason) " +
                "VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE reason = VALUES(reason)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            ps.setString(2, reason != null ? reason : "Administrative Block");
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to blacklist vehicle: " + e.getMessage(), e);
        }
    }

    /**
     * Removes a vehicle from the blacklist.
     */
    public boolean remove(String regNumber) {
        if (regNumber == null) {
            return false;
        }
        String sql = "DELETE FROM blacklisted_vehicles WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove vehicle from blacklist: " + e.getMessage(), e);
        }
    }

    /**
     * Checks whether a vehicle is currently blacklisted in MySQL.
     */
    public boolean isBlacklisted(String regNumber) {
        if (regNumber == null) {
            return false;
        }
        String sql = "SELECT 1 FROM blacklisted_vehicles WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check blacklist status: " + e.getMessage(), e);
        }
    }

    /**
     * Returns all blacklisted vehicle registration numbers from MySQL.
     */
    public Set<String> getAllBlacklisted() {
        Set<String> result = new HashSet<>();
        String sql = "SELECT vehicle_reg_number FROM blacklisted_vehicles";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString("vehicle_reg_number"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch blacklisted vehicles: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * Returns the blacklist reason for a given vehicle registration number.
     */
    public String getReason(String regNumber) {
        if (regNumber == null) {
            return "Unknown";
        }
        String sql = "SELECT reason FROM blacklisted_vehicles WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String reason = rs.getString("reason");
                    return reason != null ? reason : "No specific reason provided";
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch blacklist reason: " + e.getMessage(), e);
        }
        return "No specific reason provided";
    }

    /**
     * Returns a map of blacklisted vehicle numbers to their reasons from MySQL.
     */
    public Map<String, String> getAllWithReasons() {
        Map<String, String> map = new HashMap<>();
        String sql = "SELECT vehicle_reg_number, reason FROM blacklisted_vehicles";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("vehicle_reg_number"), rs.getString("reason"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch blacklist records: " + e.getMessage(), e);
        }
        return map;
    }

    /**
     * Returns total number of blacklisted vehicles in MySQL.
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM blacklisted_vehicles";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count blacklisted vehicles: " + e.getMessage(), e);
        }
        return 0;
    }
}
