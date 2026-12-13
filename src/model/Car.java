package model;

import java.math.BigDecimal;

/**
 * Concrete subclass representing a Car.
 * Demonstrates Inheritance, Method Overriding, and Constructor Overloading.
 * Direct public attribute access is used without encapsulation.
 */
public class Car extends Vehicle {
    private static final long serialVersionUID = 1L;

    // Configurable base toll rate for Car: ₹100
    public static final BigDecimal BASE_TOLL = new BigDecimal("100.00");
    public static final BigDecimal PEAK_SURCHARGE = new BigDecimal("20.00");

    public int seatingCapacity;
    public String fuelType;

    public Car() {
        super();
        this.vehicleType = "Car";
        this.seatingCapacity = 5;
        this.fuelType = "Petrol";
    }

    public Car(String vehicleId, String registrationNumber, VehicleOwner owner) {
        super(vehicleId, registrationNumber, "Car", owner);
        this.seatingCapacity = 5;
        this.fuelType = "Petrol";
    }

    public Car(String vehicleId, String registrationNumber, VehicleOwner owner, int seatingCapacity, String fuelType) {
        super(vehicleId, registrationNumber, "Car", owner);
        this.seatingCapacity = seatingCapacity;
        this.fuelType = fuelType;
    }

    // Overridden method from Vehicle - Runtime Polymorphism
    @Override
    public BigDecimal calculateToll() {
        return BASE_TOLL;
    }

    // Overridden overloaded method
    @Override
    public BigDecimal calculateToll(boolean isPeakHour) {
        if (isPeakHour) {
            return BASE_TOLL.add(PEAK_SURCHARGE);
        }
        return BASE_TOLL;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Seats: %d | Fuel: %s | Toll: ₹%s",
                seatingCapacity, fuelType, BASE_TOLL);
    }
}
