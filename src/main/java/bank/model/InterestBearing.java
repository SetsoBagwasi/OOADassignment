package bank.model;

import java.math.BigDecimal;

/**
 * Implemented by accounts that earn monthly interest (Savings and Investment).
 * The monthly run can treat all of them the same way, whatever their rate.
 */
public interface InterestBearing {

    /** Interest earned this month on the current balance, rounded to 2 decimal places. */
    BigDecimal calcInterest();

    /** Calculates this month's interest and credits it to the account. */
    void payInterest();

    /** The monthly interest rate as a fraction (0.05 means 5%). */
    BigDecimal getInterestRate();
}
