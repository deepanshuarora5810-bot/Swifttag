package model;

import interfaces.TollCalculable;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Abstract parent class representing a Vehicle.
 * Demonstrates Abstraction, Inheritance, Composition (has-a VehicleOwner),
 * and implements TollCalculable for Runtime Polymorphism.
 * Direct public attribute access is used without encapsulation.
 */
public abstract class Vehicle implements TollCalculable, Serializable {
    private static final long serialVersionUID = 1L;

    // Public fields - Direct access without encapsulation
    public String vehicleId;
    public String registrationNumber;
    public String vehicleType;
    public VehicleOwner owner; // Composition / Association
    public LocalDateTime registrationDate;

    // Default Constructor
    public Vehicle() {
        this.registrationDate = LocalDateTime.now();
    }

    // Overloaded Constructor with owner object
    public Vehicle(String vehicleId, String registrationNumber, String vehicleType, VehicleOwner owner) {
        this.vehicleId = vehicleId;
        if (registrationNumber != null) {
            this.registrationNumber = registrationNumber.toUpperCase().trim();
        } else {
            this.registrationNumber = "";
        }
        this.vehicleType = vehicleType;
        this.owner = owner;
        this.registrationDate = LocalDateTime.now();
    }

    // Overloaded Constructor with owner details
    public Vehicle(String vehicleId, String registrationNumber, String vehicleType,
                   String ownerId, String ownerName, String ownerMobile) {
        this(vehicleId, registrationNumber, vehicleType, new VehicleOwner(ownerId, ownerName, ownerMobile));
    }

    // Abstract method for toll calculation to be overridden by subclasses (Runtime Polymorphism)
    @Override
    public abstract BigDecimal calculateToll();

    // Overloaded abstract method for peak hour calculation (Compile-time / Runtime Polymorphism)
    @Override
    public abstract BigDecimal calculateToll(boolean isPeakHour);

    // Simple equals check based on registration number
    @Override
    public boolean equals(Object o) {
        if (o instanceof Vehicle) {
            Vehicle other = (Vehicle) o;
            if (this.registrationNumber != null) {
                return this.registrationNumber.equalsIgnoreCase(other.registrationNumber);
            }
        }
        return false;
    }

    // Simple hashCode using the registration number
    @Override
    public int hashCode() {
        if (this.registrationNumber != null) {
            return this.registrationNumber.toUpperCase().hashCode();
        }
        return 0;
    }

    @Override
    public String toString() {
        String ownerName = "N/A";
        String ownerMobile = "N/A";
        if (owner != null) {
            ownerName = owner.name;
            ownerMobile = owner.mobileNumber;
        }
        return String.format("[%s] Reg: %s | Type: %s | Owner: %s (%s)",
                vehicleId, registrationNumber, vehicleType, ownerName, ownerMobile);
    }
}
