package service;

import exception.InvalidFastagException;
import exception.VehicleNotFoundException;
import model.FastagAccount;
import model.Vehicle;
import repository.FastagRepository;
import repository.VehicleRepository;
import util.IDGenerator;
import util.InputValidator;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service managing FASTag account creation, balance checks, status updates.
 */
public class FastagService {

    private final FastagRepository fastagRepository;
    private final VehicleRepository vehicleRepository;

    public FastagService() {
        this.fastagRepository = new FastagRepository();
        this.vehicleRepository = new VehicleRepository();
    }

    public FastagService(FastagRepository fastagRepository, VehicleRepository vehicleRepository) {
        this.fastagRepository = fastagRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Creates a new FASTag account linked to a registered vehicle.
     */
    public FastagAccount createAccount(String regNumber, BigDecimal initialDeposit)
            throws VehicleNotFoundException, InvalidFastagException, IllegalArgumentException {

        if (!InputValidator.isNotBlank(regNumber)) {
            throw new IllegalArgumentException("Vehicle registration number is required.");
        }
        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);

        // Verify vehicle exists
        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(cleanReg);
        if (vehicle == null) {
            throw new VehicleNotFoundException("Cannot create FASTag: Vehicle " + cleanReg + " is not registered in the system.");
        }

        // Check if vehicle already has a FASTag
        if (fastagRepository.existsByVehicleRegNumber(cleanReg)) {
            throw new InvalidFastagException("Vehicle " + cleanReg + " already has an associated FASTag account!");
        }

        BigDecimal deposit;
        if (initialDeposit != null && initialDeposit.compareTo(BigDecimal.ZERO) >= 0) {
            deposit = initialDeposit;
        } else {
            deposit = BigDecimal.ZERO;
        }

        String fastagId = IDGenerator.generateFastagId();
        FastagAccount account = new FastagAccount(fastagId, cleanReg, deposit);
        fastagRepository.save(account);

        return account;
    }

    public FastagAccount getAccountByVehicle(String regNumber) throws InvalidFastagException {
        String cleanReg = InputValidator.cleanRegistrationNumber(regNumber);
        FastagAccount account = fastagRepository.findByVehicleRegNumber(cleanReg);
        if (account == null) {
            throw new InvalidFastagException("No FASTag account linked with vehicle " + cleanReg);
        }
        return account;
    }

    public FastagAccount getAccountById(String fastagId) throws InvalidFastagException {
        if (!InputValidator.isNotBlank(fastagId)) {
            throw new IllegalArgumentException("FASTag ID cannot be empty.");
        }
        FastagAccount account = fastagRepository.findById(fastagId.trim().toUpperCase());
        if (account == null) {
            throw new InvalidFastagException("FASTag account not found with ID: " + fastagId);
        }
        return account;
    }

    public BigDecimal checkBalance(String regNumber) throws InvalidFastagException {
        FastagAccount account = getAccountByVehicle(regNumber);
        return account.balance;
    }

    public void updateAccountStatus(String regNumber, String newStatus) throws InvalidFastagException {
        FastagAccount account = getAccountByVehicle(regNumber);
        if (!FastagAccount.STATUS_ACTIVE.equalsIgnoreCase(newStatus) &&
            !FastagAccount.STATUS_INACTIVE.equalsIgnoreCase(newStatus) &&
            !FastagAccount.STATUS_BLOCKED.equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("Invalid status: " + newStatus + ". Allowed: ACTIVE, INACTIVE, BLOCKED.");
        }
        account.status = newStatus.toUpperCase();
        fastagRepository.update(account);
    }

    public List<FastagAccount> getAllAccounts() {
        return fastagRepository.findAll();
    }

    public int getTotalCount() {
        return fastagRepository.count();
    }
}
