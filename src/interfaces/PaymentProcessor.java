package interfaces;

import model.FastagAccount;
import exception.InsufficientBalanceException;
import java.math.BigDecimal;

/**
 * Interface defining the payment processing abstraction.
 */
public interface PaymentProcessor {
    /**
     * Processes payment deduction from a FASTag account.
     * @param account Target FASTag account
     * @param amount Amount to deduct
     * @return true if successful
     * @throws InsufficientBalanceException if account has insufficient funds
     */
    boolean processPayment(FastagAccount account, BigDecimal amount) throws InsufficientBalanceException;
}
