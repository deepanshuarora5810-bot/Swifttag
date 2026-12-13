package model;

import java.math.BigDecimal;

/**
 * Concrete subclass representing a Heavy Truck.
 * Demonstrates Inheritance, Method Overriding, and Constructor Overloading.
 * Direct public attribute access is used without encapsulation.
 */
public class Truck extends Vehicle {
    private static final long serialVersionUID = 1L;

    // Configurable base toll rate for Truck: ₹250
    public static final BigDecimal BASE_TOLL = new BigDecimal("250.00");
    public static final BigDecimal PEAK_SURCHARGE = new BigDecimal("50.00");

    public int axleCount;
    public double loadCapacityTons;

    public Truck() {
        super();
        this.vehicleType = "Truck";
        this.axleCount = 2;
        this.loadCapacityTons = 10.0;
    }

    public Truck(String vehicleId, String registrationNumber, VehicleOwner owner) {
        super(vehicleId, registrationNumber, "Truck", owner);
        this.axleCount = 2;
        this.loadCapacityTons = 10.0;
    }

    public Truck(String vehicleId, String registrationNumber, VehicleOwner owner, int axleCount, double loadCapacityTons) {
        super(vehicleId, registrationNumber, "Truck", owner);
        this.axleCount = axleCount;
        this.loadCapacityTons = loadCapacityTons;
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
        return super.toString() + String.format(" | Axles: %d | Load: %.1f Tons | Toll: ₹%s",
                axleCount, loadCapacityTons, BASE_TOLL);
    }
}
