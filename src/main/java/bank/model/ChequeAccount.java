package bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Cheque account: for employed customers, used for salary credits. Deposits and
 * withdrawals of any amount. Employer name and address are required.
 */
public class ChequeAccount extends Account implements Withdrawable {

    private final String employerName;
    private final String employerAddress;

    /**
     * @throws IllegalArgumentException if the employer name or address is missing;
     *         the check runs before the account is created, so nothing is attached to the customer
     */
    public ChequeAccount(Customer owner, String branch, String employerName, String employerAddress) {
        super(checkEmployer(owner, employerName, employerAddress), branch);
        this.employerName = employerName.trim();
        this.employerAddress = employerAddress.trim();
    }

    private ChequeAccount(Customer owner, String branch, String accountNumber, LocalDate openDate,
                          BigDecimal balance, List<Transaction> history,
                          String employerName, String employerAddress) {
        super(owner, branch, accountNumber, openDate, balance, history);
        this.employerName = requireText(employerName, "Employer name");
        this.employerAddress = requireText(employerAddress, "Employer address");
    }

    /** Rebuilds a Cheque account read back from the database. */
    public static ChequeAccount restore(Customer owner, String branch, String accountNumber,
                                        LocalDate openDate, BigDecimal balance, List<Transaction> history,
                                        String employerName, String employerAddress) {
        return new ChequeAccount(owner, branch, accountNumber, openDate, balance, history,
                employerName, employerAddress);
    }

    private static Customer checkEmployer(Customer owner, String employerName, String employerAddress) {
        requireText(employerName, "Employer name");
        requireText(employerAddress, "Employer address");
        return owner;
    }

    @Override
    public boolean withdraw(BigDecimal amount) {
        return applyDebit(amount, "Withdrawal");
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }

    @Override
    public String getAccountType() {
        return "Cheque";
    }
}
