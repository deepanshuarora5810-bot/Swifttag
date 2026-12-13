package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a toll deduction or wallet recharge transaction.
 * Direct public attribute access is used without encapsulation.
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String TYPE_TOLL_PAYMENT = "TOLL_PAYMENT";
    public static final String TYPE_RECHARGE = "RECHARGE";

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    public String transactionId;
    public String fastagId;
    public String vehicleRegNumber;
    public String transactionType; // TOLL_PAYMENT or RECHARGE
    public BigDecimal amount;
    public BigDecimal balanceAfter;
    public LocalDateTime timestamp;
    public String status; // SUCCESS or FAILED
    public String remarks;
    public String tollPlazaId;

    public Transaction() {
        this.timestamp = LocalDateTime.now();
        this.status = STATUS_SUCCESS;
    }

    // Overloaded Constructor for Recharge
    public Transaction(String transactionId, String fastagId, String vehicleRegNumber,
                       BigDecimal amount, BigDecimal balanceAfter, String remarks) {
        this(transactionId, fastagId, vehicleRegNumber, TYPE_RECHARGE, amount, balanceAfter,
                LocalDateTime.now(), STATUS_SUCCESS, remarks, "ONLINE_WALLET");
    }

    // Overloaded Constructor for Toll Deduction
    public Transaction(String transactionId, String fastagId, String vehicleRegNumber,
                       BigDecimal amount, BigDecimal balanceAfter, String tollPlazaId, String remarks) {
        this(transactionId, fastagId, vehicleRegNumber, TYPE_TOLL_PAYMENT, amount, balanceAfter,
                LocalDateTime.now(), STATUS_SUCCESS, remarks, tollPlazaId);
    }

    // Full constructor
    public Transaction(String transactionId, String fastagId, String vehicleRegNumber,
                       String transactionType, BigDecimal amount, BigDecimal balanceAfter,
                       LocalDateTime timestamp, String status, String remarks, String tollPlazaId) {
        this.transactionId = transactionId;
        this.fastagId = fastagId;
        if (vehicleRegNumber != null) {
            this.vehicleRegNumber = vehicleRegNumber.toUpperCase().trim();
        } else {
            this.vehicleRegNumber = "";
        }
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        if (timestamp != null) {
            this.timestamp = timestamp;
        } else {
            this.timestamp = LocalDateTime.now();
        }
        this.status = status;
        this.remarks = remarks;
        this.tollPlazaId = tollPlazaId;
    }

    // Simple check to match transactions by their unique transactionId
    public boolean isSameTransaction(String id) {
        if (this.transactionId == null || id == null) {
            return false;
        }
        return this.transactionId.equalsIgnoreCase(id.trim());
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Transaction) {
            Transaction other = (Transaction) o;
            if (this.transactionId != null) {
                return this.transactionId.equalsIgnoreCase(other.transactionId);
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.transactionId != null ? this.transactionId.toUpperCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | FASTag: %s | Reg: %s | Amount: ₹%.2f | Balance: ₹%.2f | Plaza: %s",
                transactionId, transactionType, fastagId, vehicleRegNumber, amount, balanceAfter, tollPlazaId);
    }
}
