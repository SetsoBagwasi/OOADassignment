package bank.controller;

/** An error with a message that is safe and clear enough to show to the user. */
public class BankException extends RuntimeException {

    public BankException(String message) {
        super(message);
    }

    public BankException(String message, Throwable cause) {
        super(message, cause);
    }
}
