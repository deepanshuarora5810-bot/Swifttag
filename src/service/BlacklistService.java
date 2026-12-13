package service;

import repository.BlacklistRepository;
import util.InputValidator;

import java.util.Map;
import java.util.Set;

/**
 * Service managing vehicle blacklisting.
 * Delegates to JDBC BlacklistRepository (MySQL blacklisted_vehicles table).
 */
public class BlacklistService {

    private final BlacklistRepository blacklistRepository;

    public BlacklistService() {
        this.blacklistRepository = new BlacklistRepository();
    }

    public BlacklistService(BlacklistRepository blacklistRepository) {
        this.blacklistRepository = blacklistRepository;
    }

    public boolean addToBlacklist(String regNumber, String reason) throws IllegalArgumentException {
        if (!InputValidator.isValidRegistrationNumber(regNumber)) {
            throw new IllegalArgumentException("Invalid registration number format.");
        }
        String clean = InputValidator.cleanRegistrationNumber(regNumber);
        String finalReason = "Administrative Flag";
        if (InputValidator.isNotBlank(reason)) {
            finalReason = reason.trim();
        }
        blacklistRepository.add(clean, finalReason);
        return true;
    }

    public boolean removeFromBlacklist(String regNumber) throws IllegalArgumentException {
        if (!InputValidator.isNotBlank(regNumber)) {
            throw new IllegalArgumentException("Registration number cannot be empty.");
        }
        String clean = InputValidator.cleanRegistrationNumber(regNumber);
        return blacklistRepository.remove(clean);
    }

    public boolean isBlacklisted(String regNumber) {
        String clean = InputValidator.cleanRegistrationNumber(regNumber);
        return blacklistRepository.isBlacklisted(clean);
    }

    public String getBlacklistReason(String regNumber) {
        String clean = InputValidator.cleanRegistrationNumber(regNumber);
        return blacklistRepository.getReason(clean);
    }

    public Set<String> getAllBlacklistedVehicles() {
        return blacklistRepository.getAllBlacklisted();
    }

    public Map<String, String> getAllWithReasons() {
        return blacklistRepository.getAllWithReasons();
    }

    public int getTotalCount() {
        return blacklistRepository.count();
    }
}
