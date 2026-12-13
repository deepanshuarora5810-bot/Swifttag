package exception;

/**
 * Custom exception thrown when a FASTag account is invalid, inactive, or not found.
 */
public class InvalidFastagException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidFastagException(String message) {
        super(message);
    }

    public InvalidFastagException(String message, Throwable cause) {
        super(message, cause);
    }
}
