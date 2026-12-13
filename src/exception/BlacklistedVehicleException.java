package exception;

/**
 * Custom exception thrown when a blacklisted vehicle attempts to process a toll or toll payment.
 */
public class BlacklistedVehicleException extends Exception {
    private static final long serialVersionUID = 1L;

    public BlacklistedVehicleException(String message) {
        super(message);
    }

    public BlacklistedVehicleException(String message, Throwable cause) {
        super(message, cause);
    }
}
