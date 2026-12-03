package bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

 
public abstract class Account {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1000);

    private final String accountNumber;
    private BigDecimal balance = BigDecimal.ZERO.setScale(2);
    private final String branch;
    private final LocalDate openDate;
    private final Customer owner;
    private final List<Transaction> transactions = new ArrayList<>();

    
     // Opens an account and throws IllegalArgumentException if no customer is given.//
     
    protected Account(Customer owner, String branch) {
        if (owner == null) {
            throw new IllegalArgumentException("An account must be held by a customer.");
        }
        if (branch == null || branch.isBlank()) {
            throw new IllegalArgumentException("Branch is required.");
        }
        this.owner = owner;
        this.branch = branch.trim();
        this.openDate = LocalDate.now();
        this.accountNumber = "ACC" + SEQUENCE.incrementAndGet();
        owner.addAccount(this);
    }

    
    protected Account(Customer owner, String branch, String accountNumber, LocalDate openDate,
                      BigDecimal balance, List<Transaction> history) {
        if (owner == null) {
            throw new IllegalArgumentException("An account must be held by a customer.");
        }
        this.owner = owner;
        this.branch = requireText(branch, "Branch");
        this.accountNumber = requireText(accountNumber, "Account number");
        this.openDate = openDate;
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
        this.transactions.addAll(history);
        moveSequencePast(this.accountNumber);
        owner.addAccount(this);
    }

    private static void moveSequencePast(String number) {
        if (number.startsWith("ACC")) {
            try {
                SEQUENCE.accumulateAndGet(Integer.parseInt(number.substring(3)), Math::max);
            } catch (NumberFormatException ignored) {
                // a number in another format never clashes with the generated ones
            }
        }
    }

    /** Adds money to the account. Works for every account type. */
    public void deposit(BigDecimal amount) {
        deposit(amount, "");
    }

    // Overload of deposit() that stores a short note//
    public void deposit(BigDecimal amount, String note) {
        applyCredit(TransactionType.DEPOSIT, amount, note);
    }

    public BigDecimal getBalance() {
        return balance;
    }

    // The account type shown to users//
    public abstract String getAccountType();

    // the transactions on this account, oldest first//
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getBranch() {
        return branch;
    }

    public LocalDate getOpenDate() {
        return openDate;
    }

    public Customer getOwner() {
        return owner;
    }

    // adds amount and records that transaction//
    protected final void applyCredit(TransactionType type, BigDecimal amount, String note) {
        BigDecimal value = toMoney(amount);
        balance = balance.add(value);
        transactions.add(new Transaction(type, value, balance, note));
    }

    
    
     // @return false, when nothing changed//
     
    protected final boolean applyDebit(BigDecimal amount, String note) {
        BigDecimal value = toMoney(amount);
        if (value.compareTo(balance) > 0) {
            return false;
        }
        balance = balance.subtract(value);
        transactions.add(new Transaction(TransactionType.WITHDRAWAL, value, balance, note));
        return true;
    }

    //Checks the amount is positive and rounds it to 2 decimal places (BWP thebe).//
    private static BigDecimal toMoney(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        BigDecimal value = amount.setScale(2, RoundingMode.HALF_UP);
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be at least BWP 0.01.");
        }
        return value;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return String.format("%s account %s | %s | balance BWP %s",
                getAccountType(), accountNumber, owner.getFullName(), balance.toPlainString());
    }
}
