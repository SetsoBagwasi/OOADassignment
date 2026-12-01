package bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One recorded change to an account balance. The amount, type and time cannot be
 * changed after creation, so history cannot be edited. The id is 0 until the
 * database saves the transaction and hands out its id.
 */
public class Transaction {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int transactionId;
    private final LocalDateTime dateTime;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final String note;

    /** Creates a new, not yet saved transaction stamped with the current time. */
    public Transaction(TransactionType type, BigDecimal amount, BigDecimal balanceAfter, String note) {
        this(0, LocalDateTime.now(), type, amount, balanceAfter, note);
    }

    private Transaction(int transactionId, LocalDateTime dateTime, TransactionType type,
                        BigDecimal amount, BigDecimal balanceAfter, String note) {
        this.transactionId = transactionId;
        this.dateTime = dateTime;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.note = note == null ? "" : note;
    }

    /** Rebuilds a transaction that was read back from the database. */
    public static Transaction restore(int transactionId, LocalDateTime dateTime, TransactionType type,
                                      BigDecimal amount, BigDecimal balanceAfter, String note) {
        return new Transaction(transactionId, dateTime, type, amount, balanceAfter, note);
    }

    /** True once the database has stored this transaction. */
    public boolean isSaved() {
        return transactionId > 0;
    }

    /** Called once by the data access layer after the insert, with the id the database generated. */
    public void markSaved(int generatedId) {
        if (transactionId != 0) {
            throw new IllegalStateException("Transaction is already saved.");
        }
        if (generatedId <= 0) {
            throw new IllegalArgumentException("Generated id must be positive.");
        }
        this.transactionId = generatedId;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public String getNote() {
        return note;
    }

    /** One-line description for statements and history lists. */
    public String describe() {
        String text = String.format("%s  %-10s BWP %10s  balance BWP %10s",
                dateTime.format(FORMAT), type, amount.toPlainString(), balanceAfter.toPlainString());
        return note.isEmpty() ? text : text + "  (" + note + ")";
    }

    @Override
    public String toString() {
        return describe();
    }
}
