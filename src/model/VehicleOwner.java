package model;

import java.io.Serializable;

/**
 * Represents the owner of a registered vehicle.
 * Direct public attribute access is used without encapsulation.
 */
public class VehicleOwner implements Serializable {
    private static final long serialVersionUID = 1L;

    public String ownerId;
    public String name;
    public String mobileNumber;
    public String email;
    public String address;

    // Default constructor
    public VehicleOwner() {
    }

    // Overloaded constructor with basic details
    public VehicleOwner(String ownerId, String name, String mobileNumber) {
        this(ownerId, name, mobileNumber, "N/A", "N/A");
    }

    // Overloaded constructor with all details
    public VehicleOwner(String ownerId, String name, String mobileNumber, String email, String address) {
        this.ownerId = ownerId;
        this.name = name;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.address = address;
    }

    // Simple check to match owner by mobile number
    public boolean hasMobileNumber(String mobile) {
        if (this.mobileNumber == null || mobile == null) {
            return false;
        }
        return this.mobileNumber.equals(mobile.trim());
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof VehicleOwner) {
            VehicleOwner that = (VehicleOwner) o;
            if (this.ownerId != null) {
                return this.ownerId.equalsIgnoreCase(that.ownerId);
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.ownerId != null ? this.ownerId.toUpperCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return "VehicleOwner{" +
                "ownerId='" + ownerId + '\'' +
                ", name='" + name + '\'' +
                ", mobileNumber='" + mobileNumber + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}
