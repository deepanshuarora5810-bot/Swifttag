package interfaces;

import java.math.BigDecimal;

/**
 * Interface defining the contract for toll calculation.
 * Demonstrates Abstraction and enables Runtime Polymorphism across Vehicle subclasses.
 */
public interface TollCalculable {
    /**
     * Standard toll calculation.
     * @return BigDecimal base toll amount
     */
    BigDecimal calculateToll();

    /**
     * Overloaded toll calculation for peak/non-peak hours.
     * Demonstrates Compile-time Polymorphism (Method Overloading) in interface design.
     * @param isPeakHour true if current time is peak traffic hours
     * @return BigDecimal adjusted toll amount
     */
    BigDecimal calculateToll(boolean isPeakHour);
}
