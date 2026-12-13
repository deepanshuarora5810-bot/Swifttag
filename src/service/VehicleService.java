package service;

import exception.DuplicateVehicleException;
import exception.VehicleNotFoundException;
import model.*;
import repository.VehicleRepository;
import util.IDGenerator;
import util.InputValidator;

import java.util.List;

/**
 * Service managing vehicle lifecycle and business logic.
 * Enforces business rules and validation.
 */
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService() {
        this.vehicleRepository = new VehicleRepository();
    }

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Registers a new vehicle with duplicate checking.
     */
    public Vehicle registerVehicle(String regNumber, String vehicleType, String ownerName,
                                   String mobileNumber, String email, String address)
            throws DuplicateVehicleException, IllegalArgumentException {

        if (!InputValidator.isValidRegistrationNumber(regNumber)) {
            throw new IllegalArgumentException("Invalid registration number format. Example format: DL01AB1234");
        }
        if (!InputValidator.isValidMobileNumber(mobileNumber)) {
            throw new IllegalArgumentException("Invalid mobile number. Must be 10 digits starting with 6-9.");
        }
        if (!InputValidator.isValidName(ownerName)) {
            throw new IllegalArgumentException("Invalid owner name. Must contain at least 2 alphabetic characters.");
        }

        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);
        if (vehicleRepository.existsByRegistrationNumber(cleanReg)) {
            throw new DuplicateVehicleException("Vehicle with registration number " + cleanReg + " is already registered!");
        }

        String vehicleId = IDGenerator.generateVehicleId();
        String ownerId = IDGenerator.generateOwnerId();
        VehicleOwner owner = new VehicleOwner(ownerId, ownerName.trim(), mobileNumber.trim(), email, address);

        Vehicle vehicle;
        String typeUpper = vehicleType.toUpperCase().trim();
        switch (typeUpper) {
            case "CAR":
                vehicle = new Car(vehicleId, cleanReg, owner);
                break;
            case "BIKE":
                vehicle = new Bike(vehicleId, cleanReg, owner);
                break;
            case "BUS":
                vehicle = new Bus(vehicleId, cleanReg, owner);
                break;
            case "TRUCK":
                vehicle = new Truck(vehicleId, cleanReg, owner);
                break;
            default:
                throw new IllegalArgumentException("Invalid vehicle type: " + vehicleType + ". Supported: Car, Bike, Bus, Truck.");
        }

        vehicleRepository.save(vehicle);
        return vehicle;
    }

    public Vehicle findVehicle(String regNumber) throws VehicleNotFoundException {
        if (!InputValidator.isNotBlank(regNumber)) {
            throw new IllegalArgumentException("Registration number cannot be empty.");
        }
        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);
        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(cleanReg);
        if (vehicle == null) {
            throw new VehicleNotFoundException("Vehicle with registration number " + cleanReg + " not found.");
        }
        return vehicle;
    }

    public boolean updateOwnerContact(String regNumber, String newMobile, String newEmail)
            throws VehicleNotFoundException, IllegalArgumentException {
        Vehicle vehicle = findVehicle(regNumber);
        if (!InputValidator.isValidMobileNumber(newMobile)) {
            throw new IllegalArgumentException("Invalid mobile number format.");
        }
        vehicle.owner.mobileNumber = newMobile.trim();
        if (InputValidator.isNotBlank(newEmail)) {
            vehicle.owner.email = newEmail.trim();
        }
        vehicleRepository.save(vehicle);
        return true;
    }

    public boolean deleteVehicle(String regNumber) throws VehicleNotFoundException {
        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);
        if (!vehicleRepository.existsByRegistrationNumber(cleanReg)) {
            throw new VehicleNotFoundException("Cannot delete: Vehicle " + cleanReg + " not found.");
        }
        return vehicleRepository.deleteByRegistrationNumber(cleanReg);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public int getTotalCount() {
        return vehicleRepository.count();
    }
}
