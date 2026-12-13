package model;

import exception.InsufficientBalanceException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a prepaid FASTag Account linked to a vehicle.
 * Implements Serializable. Direct public attribute access is used without encapsulation.
 */
public class FastagAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_BLOCKED = "BLOCKED";

    public String fastagId;
    public String vehicleRegNumber;
    public BigDecimal balance;
    public String status; // ACTIVE, INACTIVE, BLOCKED
    public LocalDateTime createdDate;
    public LocalDateTime lastUpdatedDate;

    public FastagAccount() {
        this.balance = BigDecimal.ZERO;
        this.status = STATUS_ACTIVE;
        this.createdDate = LocalDateTime.now();
        this.lastUpdatedDate = LocalDateTime.now();
    }

    // Overloaded Constructor
    public FastagAccount(String fastagId, String vehicleRegNumber) {
        this(fastagId, vehicleRegNumber, BigDecimal.ZERO);
    }

    // Overloaded Constructor with initial balance
    public FastagAccount(String fastagId, String vehicleRegNumber, BigDecimal initialBalance) {
        this.fastagId = fastagId;
        if (vehicleRegNumber != null) {
            this.vehicleRegNumber = vehicleRegNumber.toUpperCase().trim();
        } else {
            this.vehicleRegNumber = "";
        }

        if (initialBalance != null && initialBalance.compareTo(BigDecimal.ZERO) >= 0) {
            this.balance = initialBalance;
        } else {
            this.balance = BigDecimal.ZERO;
        }

        this.status = STATUS_ACTIVE;
        this.createdDate = LocalDateTime.now();
        this.lastUpdatedDate = LocalDateTime.now();
    }

    public synchronized void recharge(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Recharge amount must be strictly greater than zero.");
        }
        this.balance = this.balance.add(amount);
        this.lastUpdatedDate = LocalDateTime.now();
    }

    public synchronized void deduct(BigDecimal amount) throws InsufficientBalanceException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deduction amount must be positive.");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException(String.format(
                    "Insufficient FASTag balance. Available: ₹%.2f, Required: ₹%.2f",
                    this.balance, amount));
        }
        this.balance = this.balance.subtract(amount);
        this.lastUpdatedDate = LocalDateTime.now();
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equalsIgnoreCase(this.status);
    }

    // Simple check to match account by fastagId
    public boolean isSameAccount(String id) {
        if (this.fastagId == null || id == null) {
            return false;
        }
        return this.fastagId.equalsIgnoreCase(id.trim());
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof FastagAccount) {
            FastagAccount other = (FastagAccount) o;
            if (this.fastagId != null) {
                return this.fastagId.equalsIgnoreCase(other.fastagId);
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.fastagId != null ? this.fastagId.toUpperCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("FASTag ID: %s | Vehicle: %s | Balance: ₹%.2f | Status: %s",
                fastagId, vehicleRegNumber, balance, status);
    }
}
