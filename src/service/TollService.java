package service;

import exception.BlacklistedVehicleException;
import exception.InsufficientBalanceException;
import exception.InvalidFastagException;
import exception.VehicleNotFoundException;
import interfaces.PaymentProcessor;
import model.FastagAccount;
import model.TollPlaza;
import model.Transaction;
import model.Vehicle;
import repository.BlacklistRepository;
import repository.FastagRepository;
import repository.TransactionRepository;
import repository.VehicleRepository;
import util.DBConnection;
import util.DataStore;
import util.IDGenerator;
import util.InputValidator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Service managing automated toll deduction using JDBC Transactions.
 * Implements PaymentProcessor interface.
 * Uses setAutoCommit(false), commit(), and rollback() so wallet deduction
 * and transaction logging either both succeed or both roll back.
 */
public class TollService implements PaymentProcessor {

    private final VehicleRepository vehicleRepository;
    private final FastagRepository fastagRepository;
    private final BlacklistRepository blacklistRepository;
    private final TransactionRepository transactionRepository;

    public TollService() {
        this.vehicleRepository = new VehicleRepository();
        this.fastagRepository = new FastagRepository();
        this.blacklistRepository = new BlacklistRepository();
        this.transactionRepository = new TransactionRepository();
    }

    /**
     * Implements PaymentProcessor interface method.
     */
    @Override
    public boolean processPayment(FastagAccount account, BigDecimal amount) throws InsufficientBalanceException {
        if (account == null) {
            return false;
        }
        account.deduct(amount);
        fastagRepository.update(account);
        return true;
    }

    /**
     * Complete Toll Payment Processing Workflow inside a JDBC Transaction:
     * 1. Validate registration input.
     * 2. Find registered vehicle (VehicleNotFoundException).
     * 3. Check blacklist status (BlacklistedVehicleException).
     * 4. Find FASTag account & lock row (InvalidFastagException).
     * 5. Check FASTag status is ACTIVE (InvalidFastagException).
     * 6. Calculate toll based on vehicle type (Runtime Polymorphism).
     * 7. Check balance and deduct in MySQL (InsufficientBalanceException).
     * 8. Insert transaction record in MySQL.
     * 9. Commit only if all steps succeed; rollback if anything fails.
     */
    public Transaction processToll(String regNumber, boolean isPeakHour)
            throws VehicleNotFoundException, BlacklistedVehicleException,
                   InvalidFastagException, InsufficientBalanceException {

        if (!InputValidator.isNotBlank(regNumber)) {
            throw new IllegalArgumentException("Vehicle registration number is required.");
        }
        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);

        // 1. Find registered vehicle
        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(cleanReg);
        if (vehicle == null) {
            throw new VehicleNotFoundException("Vehicle " + cleanReg + " is not registered in the system.");
        }

        // 2. Check blacklist status
        if (blacklistRepository.isBlacklisted(cleanReg)) {
            String reason = blacklistRepository.getReason(cleanReg);
            throw new BlacklistedVehicleException(
                    "Vehicle " + cleanReg + " is BLACKLISTED! Toll access denied. Reason: " + reason);
        }

        // 3. Calculate toll using Runtime Polymorphism (Car/Bike/Bus/Truck)
        BigDecimal tollAmount = isPeakHour ? vehicle.calculateToll(true) : vehicle.calculateToll();
        TollPlaza activePlaza = DataStore.getInstance().getActiveTollPlaza();
        String txnId = IDGenerator.generateTransactionId();

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            // Start JDBC transaction
            con.setAutoCommit(false);

            // 4. Find and lock FASTag row inside the transaction (prevents race conditions)
            FastagAccount account = null;
            String findSql = "SELECT fastag_id, vehicle_reg_number, balance, status " +
                             "FROM fastag_accounts WHERE UPPER(vehicle_reg_number) = ? FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(findSql)) {
                ps.setString(1, cleanReg);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        account = new FastagAccount(
                                rs.getString("fastag_id"),
                                rs.getString("vehicle_reg_number"),
                                rs.getBigDecimal("balance")
                        );
                        account.status = rs.getString("status");
                    }
                }
            }

            if (account == null) {
                throw new InvalidFastagException(
                        "No FASTag account linked to vehicle " + cleanReg + ". Manual lane payment required.");
            }

            // 5. Verify FASTag account status
            if (!account.isActive()) {
                throw new InvalidFastagException(
                        "FASTag account (" + account.fastagId + ") is " + account.status + ". Cannot proceed.");
            }

            // 6. Check balance and deduct
            account.deduct(tollAmount);
            String deductSql = "UPDATE fastag_accounts SET balance = ? WHERE fastag_id = ?";
            try (PreparedStatement ps = con.prepareStatement(deductSql)) {
                ps.setBigDecimal(1, account.balance);
                ps.setString(2, account.fastagId);
                ps.executeUpdate();
            }

            // 7. Build and insert transaction record
            String remarks = "Toll Deduction at " + activePlaza.plazaName;
            if (isPeakHour) {
                remarks = remarks + " (Peak Hour Rate)";
            }

            Transaction txn = new Transaction(
                    txnId,
                    account.fastagId,
                    cleanReg,
                    tollAmount,
                    account.balance,
                    activePlaza.plazaId,
                    remarks
            );
            transactionRepository.save(con, txn);

            // 8. All steps succeeded -> Commit transaction permanently to MySQL
            con.commit();
            return txn;

        } catch (InvalidFastagException | InsufficientBalanceException e) {
            rollbackQuietly(con);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new RuntimeException("Toll payment failed (rolled back): " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }
    }

    private void rollbackQuietly(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
