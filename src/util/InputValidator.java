package util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utility class providing static methods for input validation.
 * Demonstrates regular expressions, static methods, and defensive programming.
 */
public final class InputValidator {

    // Prevent instantiation of utility class
    private InputValidator() {
        throw new UnsupportedOperationException("InputValidator is a static utility class.");
    }

    // Indian Vehicle Registration format regex (e.g., DL01AB1234 or MH12DE1433 or DL1C1234)
    private static final Pattern VEHICLE_REG_PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{1,2}[A-Z]{1,3}[0-9]{4}$");

    // Standard 10-digit mobile number starting with 6, 7, 8, or 9
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");

    // Email pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    /**
     * Normalizes and validates vehicle registration number.
     * @param regNumber input registration string
     * @return true if valid format
     */
    public static boolean isValidRegistrationNumber(String regNumber) {
        if (regNumber == null) return false;
        String clean = regNumber.replaceAll("\\s+", "").toUpperCase();
        return VEHICLE_REG_PATTERN.matcher(clean).matches();
    }

    /**
     * Cleans registration number by removing spaces and converting to uppercase.
     */
    public static String cleanRegistrationNumber(String regNumber) {
        if (regNumber == null) return "";
        return regNumber.replaceAll("\\s+", "").toUpperCase().trim();
    }

    /**
     * Validates 10-digit mobile number.
     */
    public static boolean isValidMobileNumber(String mobileNumber) {
        if (mobileNumber == null) return false;
        String clean = mobileNumber.replaceAll("\\s+", "").trim();
        return MOBILE_PATTERN.matcher(clean).matches();
    }

    /**
     * Validates non-empty human name.
     */
    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2 && name.matches("^[a-zA-Z\\s.]+$");
    }

    /**
     * Validates email address.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates that monetary amount is strictly positive.
     */
    public static boolean isPositiveAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Checks if string is not null and not blank.
     */
    public static boolean isNotBlank(String str) {
        return str != null && !str.trim().isEmpty();
    }
}
