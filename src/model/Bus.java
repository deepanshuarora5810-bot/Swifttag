package model;

import java.math.BigDecimal;

/**
 * Concrete subclass representing a Bus.
 * Demonstrates Inheritance, Method Overriding, and Constructor Overloading.
 * Direct public attribute access is used without encapsulation.
 */
public class Bus extends Vehicle {
    private static final long serialVersionUID = 1L;

    // Configurable base toll rate for Bus: ₹200
    public static final BigDecimal BASE_TOLL = new BigDecimal("200.00");
    public static final BigDecimal PEAK_SURCHARGE = new BigDecimal("40.00");

    public int passengerCapacity;
    public String category; // Public, Private, School

    public Bus() {
        super();
        this.vehicleType = "Bus";
        this.passengerCapacity = 40;
        this.category = "Commercial";
    }

    public Bus(String vehicleId, String registrationNumber, VehicleOwner owner) {
        super(vehicleId, registrationNumber, "Bus", owner);
        this.passengerCapacity = 40;
        this.category = "Commercial";
    }

    public Bus(String vehicleId, String registrationNumber, VehicleOwner owner, int passengerCapacity, String category) {
        super(vehicleId, registrationNumber, "Bus", owner);
        this.passengerCapacity = passengerCapacity;
        this.category = category;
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
        return super.toString() + String.format(" | Capacity: %d | Category: %s | Toll: ₹%s",
                passengerCapacity, category, BASE_TOLL);
    }
}
