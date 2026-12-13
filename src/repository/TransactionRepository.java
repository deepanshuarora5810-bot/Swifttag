package repository;

import model.Transaction;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Repository layer for the transactions table in MySQL.
 * Replaces the previous ArrayList and LinkedHashMap storage.
 */
public class TransactionRepository {

    private static final String BASE_SELECT =
            "SELECT transaction_id, fastag_id, vehicle_reg_number, transaction_type, amount, " +
            "       balance_after, transaction_time, status, remarks, plaza_id " +
            "FROM transactions ";

    /**
     * Saves a transaction using its own database connection.
     */
    public void save(Transaction txn) {
        if (txn == null) {
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            save(con, txn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction: " + e.getMessage(), e);
        }
    }

    /**
     * Saves a transaction inside an existing JDBC Connection (used for atomic transactions).
     */
    public void save(Connection con, Transaction txn) throws SQLException {
        if (txn == null) {
            return;
        }
        String sql =
                "INSERT INTO transactions (transaction_id, fastag_id, vehicle_reg_number, transaction_type, " +
                "amount, balance_after, transaction_time, status, remarks, plaza_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txn.transactionId);
            ps.setString(2, txn.fastagId.toUpperCase().trim());
            ps.setString(3, txn.vehicleRegNumber.toUpperCase().trim());
            ps.setString(4, txn.transactionType);
            ps.setBigDecimal(5, txn.amount);
            ps.setBigDecimal(6, txn.balanceAfter);
            ps.setTimestamp(7, txn.timestamp != null
                    ? Timestamp.valueOf(txn.timestamp)
                    : new Timestamp(System.currentTimeMillis()));
            ps.setString(8, txn.status != null ? txn.status : Transaction.STATUS_SUCCESS);
            ps.setString(9, txn.remarks);

            // plaza_id has a foreign key to toll_plazas; store NULL for online wallet recharges
            if (txn.tollPlazaId == null || txn.tollPlazaId.trim().isEmpty()
                    || "ONLINE_WALLET".equalsIgnoreCase(txn.tollPlazaId.trim())) {
                ps.setNull(10, Types.VARCHAR);
            } else {
                ps.setString(10, txn.tollPlazaId.trim());
            }

            ps.executeUpdate();
        }
    }

    /**
     * Finds a single transaction by its transaction_id.
     */
    public Transaction findById(String txnId) {
        if (txnId == null) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE transaction_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txnId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTransaction(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transaction by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Returns all transactions ordered by time (oldest to newest).
     */
    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY transaction_time ASC, transaction_id ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToTransaction(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all transactions: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Returns transaction history for a specific vehicle registration number.
     */
    public List<Transaction> findByVehicleRegNumber(String regNumber) {
        List<Transaction> list = new ArrayList<>();
        if (regNumber == null) {
            return list;
        }
        String sql = BASE_SELECT + "WHERE UPPER(vehicle_reg_number) = ? ORDER BY transaction_time ASC, transaction_id ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch transactions by vehicle: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Returns transaction history for a specific FASTag ID.
     */
    public List<Transaction> findByFastagId(String fastagId) {
        List<Transaction> list = new ArrayList<>();
        if (fastagId == null) {
            return list;
        }
        String sql = BASE_SELECT + "WHERE UPPER(fastag_id) = ? ORDER BY transaction_time ASC, transaction_id ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fastagId.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch transactions by FASTag ID: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Returns all transactions recorded on a specific date.
     */
    public List<Transaction> findByDate(LocalDate date) {
        List<Transaction> list = new ArrayList<>();
        if (date == null) {
            return list;
        }
        String sql = BASE_SELECT + "WHERE DATE(transaction_time) = ? ORDER BY transaction_time ASC, transaction_id ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch transactions by date: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Returns total number of transactions stored in MySQL.
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM transactions";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count transactions: " + e.getMessage(), e);
        }
        return 0;
    }

    // Helper: converts a ResultSet row to a Transaction object
    private Transaction mapRowToTransaction(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("transaction_time");
        String plazaId = rs.getString("plaza_id");
        if (plazaId == null) {
            plazaId = "ONLINE_WALLET";
        }
        return new Transaction(
                rs.getString("transaction_id"),
                rs.getString("fastag_id"),
                rs.getString("vehicle_reg_number"),
                rs.getString("transaction_type"),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("balance_after"),
                ts != null ? ts.toLocalDateTime() : null,
                rs.getString("status"),
                rs.getString("remarks"),
                plazaId
        );
    }
}
