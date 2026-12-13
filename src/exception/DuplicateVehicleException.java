package exception;

/**
 * Custom exception thrown when attempting to register a duplicate vehicle registration number.
 */
public class DuplicateVehicleException extends Exception {
    private static final long serialVersionUID = 1L;

    public DuplicateVehicleException(String message) {
        super(message);
    }

    public DuplicateVehicleException(String message, Throwable cause) {
        super(message, cause);
    }
}
