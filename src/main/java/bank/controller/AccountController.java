package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.DaoException;
import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InterestBearing;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import bank.model.Withdrawable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sits between the account screens and the domain model. It turns the text the user typed
 * into validated values, checks permissions, calls the model, saves through the DAO and
 * turns every problem into a BankException with a clear message.
 */
public class AccountController {

    private final CustomerDAO customers;
    private final AccountDAO accounts;
    private final Session session;

    public AccountController(CustomerDAO customers, AccountDAO accounts, Session session) {
        this.customers = customers;
        this.accounts = accounts;
        this.session = session;
    }

    // ---- Opening accounts ----

    /** Opens a Savings account. The opening deposit may be left blank. */
    public Account openSavings(int customerId, String branch, String openingDepositText) {
        Customer customer = loadCustomerFor(customerId);
        try {
            Account account = (openingDepositText == null || openingDepositText.isBlank())
                    ? new SavingsAccount(customer, branch)
                    : new SavingsAccount(customer, branch, parseAmount(openingDepositText));
            return save(account);
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        }
    }

    /** Opens an Investment account. It needs an opening deposit of at least BWP 500.00. */
    public Account openInvestment(int customerId, String branch, String openingDepositText) {
        Customer customer = loadCustomerFor(customerId);
        try {
            return save(new InvestmentAccount(customer, branch, parseAmount(openingDepositText)));
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        }
    }

    /** Opens a Cheque account. Only for employed customers, so the employer's details are required. */
    public Account openCheque(int customerId, String branch, String employerName, String employerAddress) {
        Customer customer = loadCustomerFor(customerId);
        try {
            return save(new ChequeAccount(customer, branch, employerName, employerAddress));
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        }
    }

    // ---- Deposits and withdrawals ----

    /** Deposits into any account type and returns the new balance. */
    public BigDecimal deposit(String accountNumber, String amountText) {
        Account account = loadAccount(accountNumber);
        try {
            account.deposit(parseAmount(amountText));
            update(account);
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        }
        return account.getBalance();
    }

    /** Withdraws from an Investment or Cheque account and returns the new balance. */
    public BigDecimal withdraw(String accountNumber, String amountText) {
        Account account = loadAccount(accountNumber);
        if (!(account instanceof Withdrawable withdrawable)) {
            throw new BankException("Savings accounts do not allow withdrawals.");
        }
        try {
            if (!withdrawable.withdraw(parseAmount(amountText))) {
                throw new BankException("Insufficient funds. The balance is BWP "
                        + account.getBalance().toPlainString() + ".");
            }
            update(account);
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        }
        return account.getBalance();
    }

    // ---- Reading ----

    public Account getAccount(String accountNumber) {
        return loadAccount(accountNumber);
    }

    public BigDecimal getBalance(String accountNumber) {
        return loadAccount(accountNumber).getBalance();
    }

    /** The accounts of one customer. A customer may only ask for their own. */
    public List<Account> getAccountsFor(int customerId) {
        session.requireCustomerAccess(customerId);
        return accounts.findByCustomer(customerId);
    }

    /** Staff only: every account in the bank. */
    public List<Account> listAllAccounts() {
        session.requireStaff();
        return accounts.findAll();
    }

    /** The transaction history of an account, newest first. */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        List<Transaction> history = new ArrayList<>(loadAccount(accountNumber).getTransactions());
        Collections.reverse(history);
        return history;
    }

    // ---- Monthly interest ----

    /** Administrator only: pays the month's interest to every Savings and Investment account. */
    public InterestRunResult payMonthlyInterest() {
        session.requireAdministrator();
        int paid = 0;
        BigDecimal total = BigDecimal.ZERO;
        try {
            for (Account account : accounts.findAll()) {
                if (account instanceof InterestBearing payer) {
                    BigDecimal interest = payer.calcInterest();
                    if (interest.signum() > 0) {
                        payer.payInterest();
                        accounts.update(account);
                        paid++;
                        total = total.add(interest);
                    }
                }
            }
        } catch (DaoException e) {
            throw new BankException("The interest run stopped: " + e.getMessage(), e);
        }
        return new InterestRunResult(paid, total);
    }

    // ---- Helpers ----

    private Customer loadCustomerFor(int customerId) {
        session.requireCustomerAccess(customerId);
        return customers.findById(customerId).orElseThrow(() -> new BankException("Customer not found."));
    }

    private Account loadAccount(String accountNumber) {
        session.requireLogin();
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankException("Choose an account.");
        }
        Account account = accounts.findByNumber(accountNumber.trim())
                .orElseThrow(() -> new BankException("Account " + accountNumber.trim() + " was not found."));
        session.requireAccess(account);
        return account;
    }

    private Account save(Account account) {
        try {
            accounts.create(account);
        } catch (DaoException e) {
            throw new BankException("The account could not be saved: " + e.getMessage(), e);
        }
        return account;
    }

    private void update(Account account) {
        try {
            accounts.update(account);
        } catch (DaoException e) {
            throw new BankException("The change could not be saved: " + e.getMessage(), e);
        }
    }

    /** Turns typed text such as "250.50" into an amount. Rejects words, zero, negatives and fractions of a thebe. */
    static BigDecimal parseAmount(String text) {
        if (text == null || text.isBlank()) {
            throw new BankException("Enter an amount.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new BankException("The amount must be a number, for example 250.00.");
        }
        if (amount.signum() <= 0) {
            throw new BankException("The amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new BankException("Use at most two decimal places.");
        }
        return amount;
    }
}
