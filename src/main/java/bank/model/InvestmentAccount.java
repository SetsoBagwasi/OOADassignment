package bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Investment account: opens only with at least BWP 500.00, allows deposits and
 * withdrawals, and pays 5% interest per month.
 */
public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {

    private static final BigDecimal MIN_OPENING = new BigDecimal("500.00");
    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.05");

    /**
     * @throws IllegalArgumentException if the opening deposit is below BWP 500.00;
     *         the check runs before the account is created, so nothing is attached to the customer
     */
    public InvestmentAccount(Customer owner, String branch, BigDecimal openingDeposit) {
        super(checkOpeningDeposit(owner, openingDeposit), branch);
        deposit(openingDeposit, "Opening deposit");
    }

    private InvestmentAccount(Customer owner, String branch, String accountNumber, LocalDate openDate,
                              BigDecimal balance, List<Transaction> history) {
        super(owner, branch, accountNumber, openDate, balance, history);
    }

    /** Rebuilds an Investment account read back from the database (the opening rule is not re-checked). */
    public static InvestmentAccount restore(Customer owner, String branch, String accountNumber,
                                            LocalDate openDate, BigDecimal balance, List<Transaction> history) {
        return new InvestmentAccount(owner, branch, accountNumber, openDate, balance, history);
    }

    private static Customer checkOpeningDeposit(Customer owner, BigDecimal openingDeposit) {
        if (openingDeposit == null || openingDeposit.compareTo(MIN_OPENING) < 0) {
            throw new IllegalArgumentException(
                    "An Investment account needs an opening deposit of at least BWP " + MIN_OPENING + ".");
        }
        return owner;
    }

    public static BigDecimal getMinimumOpeningDeposit() {
        return MIN_OPENING;
    }

    @Override
    public boolean withdraw(BigDecimal amount) {
        return applyDebit(amount, "Withdrawal");
    }

    @Override
    public BigDecimal calcInterest() {
        return getBalance().multiply(INTEREST_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void payInterest() {
        BigDecimal interest = calcInterest();
        if (interest.signum() > 0) {
            applyCredit(TransactionType.INTEREST, interest, "Monthly interest");
        }
    }

    @Override
    public BigDecimal getInterestRate() {
        return INTEREST_RATE;
    }

    @Override
    public String getAccountType() {
        return "Investment";
    }
}
