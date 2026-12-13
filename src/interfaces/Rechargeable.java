package interfaces;

import java.math.BigDecimal;

/**
 * Interface defining recharge capability for wallet-based accounts.
 * Demonstrates Abstraction.
 */
public interface Rechargeable {
    /**
     * Recharges the wallet balance by a given amount.
     * @param amount valid positive monetary amount
     * @throws IllegalArgumentException if amount is zero or negative
     */
    void recharge(BigDecimal amount);

    /**
     * Retrieves current balance.
     * @return current balance
     */
    BigDecimal getBalance();
}
