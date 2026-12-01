package bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Savings account: deposits only (it does not implement Withdrawable)
 * and pays 0.05% interest per month.
 */
public class SavingsAccount extends Account implements InterestBearing {

    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.0005");

    public SavingsAccount(Customer owner, String branch) {
        super(owner, branch);
    }

    /** Opens the account and makes a first deposit. */
    public SavingsAccount(Customer owner, String branch, BigDecimal openingDeposit) {
        super(owner, branch);
        deposit(openingDeposit, "Opening deposit");
    }

    private SavingsAccount(Customer owner, String branch, String accountNumber, LocalDate openDate,
                           BigDecimal balance, List<Transaction> history) {
        super(owner, branch, accountNumber, openDate, balance, history);
    }

    /** Rebuilds a Savings account read back from the database. */
    public static SavingsAccount restore(Customer owner, String branch, String accountNumber,
                                         LocalDate openDate, BigDecimal balance, List<Transaction> history) {
        return new SavingsAccount(owner, branch, accountNumber, openDate, balance, history);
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
        return "Savings";
    }
}
