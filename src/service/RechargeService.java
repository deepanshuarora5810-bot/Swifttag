package service;

import exception.InvalidFastagException;
import model.FastagAccount;
import model.Transaction;
import repository.FastagRepository;
import repository.TransactionRepository;
import util.DBConnection;
import util.IDGenerator;
import util.InputValidator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Service handling wallet recharges using JDBC Transactions.
 * Ensures balance update and transaction log always succeed or roll back together.
 */
public class RechargeService {

    private final FastagRepository fastagRepository;
    private final TransactionRepository transactionRepository;

    public RechargeService() {
        this.fastagRepository = new FastagRepository();
        this.transactionRepository = new TransactionRepository();
    }

    public RechargeService(FastagRepository fastagRepository, TransactionRepository transactionRepository) {
        this.fastagRepository = fastagRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Recharges FASTag wallet inside a JDBC transaction.
     * Rejects zero or negative amounts.
     */
    public Transaction rechargeWallet(String regNumber, BigDecimal amount)
            throws InvalidFastagException, IllegalArgumentException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Recharge amount must be strictly greater than zero! (Entered: ₹" + amount + ")");
        }

        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);
        String txnId = IDGenerator.generateTransactionId();

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            // Start JDBC transaction
            con.setAutoCommit(false);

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
                throw new InvalidFastagException("No FASTag account found for vehicle " + cleanReg);
            }

            if (!account.isActive()) {
                throw new InvalidFastagException("Cannot recharge: FASTag account status is " + account.status + ".");
            }

            // Add recharge amount to balance
            account.recharge(amount);
            String updateSql = "UPDATE fastag_accounts SET balance = ? WHERE fastag_id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, account.balance);
                ps.setString(2, account.fastagId);
                ps.executeUpdate();
            }

            // Insert recharge transaction record in the same transaction
            Transaction txn = new Transaction(
                    txnId,
                    account.fastagId,
                    account.vehicleRegNumber,
                    amount,
                    account.balance,
                    "Online Wallet Top-up"
            );
            transactionRepository.save(con, txn);

            // Commit both changes permanently
            con.commit();
            return txn;

        } catch (InvalidFastagException e) {
            rollbackQuietly(con);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new RuntimeException("Wallet recharge failed (rolled back): " + e.getMessage(), e);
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
