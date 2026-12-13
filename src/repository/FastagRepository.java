package repository;

import model.FastagAccount;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Repository layer for the fastag_accounts table in MySQL.
 * Replaces the previous HashMap-based storage.
 */
public class FastagRepository {

    /**
     * Inserts a new FASTag account, or updates it if the fastag_id already exists.
     */
    public void save(FastagAccount account) {
        if (account == null) {
            return;
        }
        String sql =
                "INSERT INTO fastag_accounts (fastag_id, vehicle_reg_number, balance, status) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE balance = VALUES(balance), status = VALUES(status)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, account.fastagId.toUpperCase().trim());
            ps.setString(2, account.vehicleRegNumber.toUpperCase().trim());
            ps.setBigDecimal(3, account.balance != null ? account.balance : BigDecimal.ZERO);
            ps.setString(4, account.status != null ? account.status.toUpperCase().trim() : FastagAccount.STATUS_ACTIVE);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save FASTag account: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a FASTag account by its fastag_id.
     */
    public FastagAccount findById(String fastagId) {
        if (fastagId == null) {
            return null;
        }
        String sql = "SELECT fastag_id, vehicle_reg_number, balance, status, created_date, last_updated_date " +
                     "FROM fastag_accounts WHERE UPPER(fastag_id) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fastagId.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find FASTag by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Finds a FASTag account linked to the given vehicle registration number.
     */
    public FastagAccount findByVehicleRegNumber(String regNumber) {
        if (regNumber == null) {
            return null;
        }
        String sql = "SELECT fastag_id, vehicle_reg_number, balance, status, created_date, last_updated_date " +
                     "FROM fastag_accounts WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find FASTag by vehicle number: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Returns all FASTag accounts from MySQL.
     */
    public List<FastagAccount> findAll() {
        List<FastagAccount> accounts = new ArrayList<>();
        String sql = "SELECT fastag_id, vehicle_reg_number, balance, status, created_date, last_updated_date " +
                     "FROM fastag_accounts ORDER BY fastag_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                accounts.add(mapRowToAccount(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all FASTag accounts: " + e.getMessage(), e);
        }
        return accounts;
    }

    /**
     * Checks if a vehicle already has a FASTag account.
     */
    public boolean existsByVehicleRegNumber(String regNumber) {
        if (regNumber == null) {
            return false;
        }
        String sql = "SELECT 1 FROM fastag_accounts WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check FASTag existence: " + e.getMessage(), e);
        }
    }

    /**
     * Checks the current wallet balance for a vehicle's FASTag account.
     */
    public BigDecimal checkBalance(String regNumber) {
        FastagAccount account = findByVehicleRegNumber(regNumber);
        return account != null ? account.balance : null;
    }

    /**
     * Recharges a FASTag account by adding the given amount in MySQL.
     */
    public boolean recharge(String regNumber, BigDecimal amount) {
        if (regNumber == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        String sql = "UPDATE fastag_accounts SET balance = balance + ? WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setString(2, regNumber.toUpperCase().trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to recharge FASTag account: " + e.getMessage(), e);
        }
    }

    /**
     * Deducts a toll amount from a FASTag account only if sufficient balance exists.
     */
    public boolean deduct(String regNumber, BigDecimal amount) {
        if (regNumber == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        String sql = "UPDATE fastag_accounts SET balance = balance - ? " +
                     "WHERE UPPER(vehicle_reg_number) = ? AND balance >= ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setString(2, regNumber.toUpperCase().trim());
            ps.setBigDecimal(3, amount);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to deduct toll from FASTag account: " + e.getMessage(), e);
        }
    }

    /**
     * Updates the status (ACTIVE, INACTIVE, BLOCKED) of a FASTag account.
     */
    public boolean updateStatus(String regNumber, String newStatus) {
        if (regNumber == null || newStatus == null) {
            return false;
        }
        String sql = "UPDATE fastag_accounts SET status = ? WHERE UPPER(vehicle_reg_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus.toUpperCase().trim());
            ps.setString(2, regNumber.toUpperCase().trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update FASTag status: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing FASTag account's balance and status.
     */
    public void update(FastagAccount account) {
        save(account);
    }

    /**
     * Returns total number of FASTag accounts in MySQL.
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM fastag_accounts";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count FASTag accounts: " + e.getMessage(), e);
        }
        return 0;
    }

    // Helper: converts a ResultSet row to a FastagAccount object
    private FastagAccount mapRowToAccount(ResultSet rs) throws SQLException {
        FastagAccount acc = new FastagAccount(
                rs.getString("fastag_id"),
                rs.getString("vehicle_reg_number"),
                rs.getBigDecimal("balance")
        );
        acc.status = rs.getString("status");
        Timestamp created = rs.getTimestamp("created_date");
        Timestamp updated = rs.getTimestamp("last_updated_date");
        if (created != null) {
            acc.createdDate = created.toLocalDateTime();
        }
        if (updated != null) {
            acc.lastUpdatedDate = updated.toLocalDateTime();
        }
        return acc;
    }
}
