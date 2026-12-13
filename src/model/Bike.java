package model;

import java.math.BigDecimal;

/**
 * Concrete subclass representing a Bike (Two-Wheeler).
 * Demonstrates Inheritance, Method Overriding, and Constructor Overloading.
 * Direct public attribute access is used without encapsulation.
 */
public class Bike extends Vehicle {
    private static final long serialVersionUID = 1L;

    // Configurable base toll rate for Bike: ₹50
    public static final BigDecimal BASE_TOLL = new BigDecimal("50.00");
    public static final BigDecimal PEAK_SURCHARGE = new BigDecimal("10.00");

    public int engineCc;

    public Bike() {
        super();
        this.vehicleType = "Bike";
        this.engineCc = 150;
    }

    public Bike(String vehicleId, String registrationNumber, VehicleOwner owner) {
        super(vehicleId, registrationNumber, "Bike", owner);
        this.engineCc = 150;
    }

    public Bike(String vehicleId, String registrationNumber, VehicleOwner owner, int engineCc) {
        super(vehicleId, registrationNumber, "Bike", owner);
        this.engineCc = engineCc;
    }

    // Overridden method from Vehicle - Runtime Polymorphism
    @Override
    public BigDecimal calculateToll() {
        return BASE_TOLL;
    }

    @Override
    public BigDecimal calculateToll(boolean isPeakHour) {
        if (isPeakHour) {
            return BASE_TOLL.add(PEAK_SURCHARGE);
        }
        return BASE_TOLL;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Engine: %d cc | Toll: ₹%s", engineCc, BASE_TOLL);
    }
}
