package bank.model;

import java.math.BigDecimal;

/**
 * Implemented by accounts that allow withdrawals (Investment and Cheque).
 * SavingsAccount does not implement it, so a Savings withdrawal cannot even be written.
 */
public interface Withdrawable {

    /**
     * Removes money from the account.
     *
     * @return true if the withdrawal went through, false if the balance is too low
     * @throws IllegalArgumentException if the amount is not positive
     */
    boolean withdraw(BigDecimal amount);
}
