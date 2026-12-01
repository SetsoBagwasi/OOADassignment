package bank.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountTest {

    private Customer customer;

    private static BigDecimal bwp(String value) {
        return new BigDecimal(value);
    }

    @BeforeEach
    void setUp() {
        customer = new Customer(1, "Thabo", "Moatlhodi", "Gaborone", "71234567", "t@example.com", "123456789");
    }

    // ---- Customer and ownership ----

    @Test
    void accountCannotExistWithoutCustomer() {
        assertThrows(IllegalArgumentException.class, () -> new SavingsAccount(null, "Main Mall"));
    }

    @Test
    void customerCanHoldAllThreeAccountTypes() {
        new SavingsAccount(customer, "Main Mall");
        new InvestmentAccount(customer, "Main Mall", bwp("500.00"));
        new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown");
        assertEquals(3, customer.getAccounts().size());
    }

    @Test
    void customerCanHoldTwoAccountsOfTheSameType() {
        new SavingsAccount(customer, "Main Mall");
        new SavingsAccount(customer, "Main Mall");
        assertEquals(2, customer.getAccounts().size());
    }

    @Test
    void customerRequiresMandatoryFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(2, " ", "Smith", "Gaborone", "7123", "", "1"));
    }

    @Test
    void accountNumbersAreUnique() {
        Account a = new SavingsAccount(customer, "Main Mall");
        Account b = new SavingsAccount(customer, "Main Mall");
        assertFalse(a.getAccountNumber().equals(b.getAccountNumber()));
    }

    // ---- Deposits (all account types) ----

    @Test
    void depositIncreasesBalanceOnEveryAccountType() {
        List<Account> accounts = List.of(
                new SavingsAccount(customer, "Main Mall"),
                new InvestmentAccount(customer, "Main Mall", bwp("500.00")),
                new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown"));
        for (Account account : accounts) {
            BigDecimal before = account.getBalance();
            account.deposit(bwp("100.00"));
            assertEquals(before.add(bwp("100.00")), account.getBalance());
        }
    }

    @Test
    void overloadedDepositStoresNote() {
        Account cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown");
        cheque.deposit(bwp("8000.00"), "Salary");
        assertEquals("Salary", cheque.getTransactions().get(0).getNote());
    }

    @Test
    void depositRejectsZeroNegativeAndNull() {
        Account savings = new SavingsAccount(customer, "Main Mall");
        assertThrows(IllegalArgumentException.class, () -> savings.deposit(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> savings.deposit(bwp("-5")));
        assertThrows(IllegalArgumentException.class, () -> savings.deposit(null));
    }

    @Test
    void amountsAreRoundedToTwoDecimalPlaces() {
        Account savings = new SavingsAccount(customer, "Main Mall");
        savings.deposit(bwp("10.005"));
        assertEquals(bwp("10.01"), savings.getBalance());
    }

    // ---- Savings rules ----

    @Test
    void savingsAccountDoesNotAllowWithdrawals() {
        Account savings = new SavingsAccount(customer, "Main Mall", bwp("1000.00"));
        assertFalse(savings instanceof Withdrawable);
    }

    // ---- Investment rules ----

    @Test
    void investmentOpensWithExactlyFiveHundred() {
        InvestmentAccount account = new InvestmentAccount(customer, "Main Mall", bwp("500.00"));
        assertEquals(bwp("500.00"), account.getBalance());
    }

    @Test
    void investmentRejectsOpeningDepositBelowFiveHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> new InvestmentAccount(customer, "Main Mall", bwp("499.99")));
        assertTrue(customer.getAccounts().isEmpty(), "failed opening must not attach an account");
    }

    @Test
    void investmentWithdrawalWorksAndRespectsBalance() {
        InvestmentAccount account = new InvestmentAccount(customer, "Main Mall", bwp("600.00"));
        assertTrue(account.withdraw(bwp("100.00")));
        assertEquals(bwp("500.00"), account.getBalance());
        assertFalse(account.withdraw(bwp("500.01")));
        assertEquals(bwp("500.00"), account.getBalance(), "failed withdrawal must not change balance");
    }

    // ---- Cheque rules ----

    @Test
    void chequeRequiresEmployerDetails() {
        assertThrows(IllegalArgumentException.class,
                () -> new ChequeAccount(customer, "Main Mall", "", "Francistown"));
        assertThrows(IllegalArgumentException.class,
                () -> new ChequeAccount(customer, "Main Mall", "Acme Ltd", null));
        assertTrue(customer.getAccounts().isEmpty());
    }

    @Test
    void chequeAllowsWithdrawalOfAnyAmountUpToBalance() {
        ChequeAccount cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown");
        cheque.deposit(bwp("0.50"));
        assertTrue(cheque.withdraw(bwp("0.50")));
        assertFalse(cheque.withdraw(bwp("0.01")));
    }

    @Test
    void withdrawRejectsNonPositiveAmounts() {
        ChequeAccount cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown");
        cheque.deposit(bwp("100.00"));
        assertThrows(IllegalArgumentException.class, () -> cheque.withdraw(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> cheque.withdraw(bwp("-1")));
    }

    // ---- Interest ----

    @Test
    void investmentPaysFivePercentMonthly() {
        InvestmentAccount account = new InvestmentAccount(customer, "Main Mall", bwp("1000.00"));
        assertEquals(bwp("50.00"), account.calcInterest());
        account.payInterest();
        assertEquals(bwp("1050.00"), account.getBalance());
    }

    @Test
    void savingsPaysPointZeroFivePercentMonthly() {
        SavingsAccount account = new SavingsAccount(customer, "Main Mall", bwp("2000.00"));
        assertEquals(bwp("1.00"), account.calcInterest());
        account.payInterest();
        assertEquals(bwp("2001.00"), account.getBalance());
    }

    @Test
    void interestIsRecordedAsATransaction() {
        SavingsAccount account = new SavingsAccount(customer, "Main Mall", bwp("2000.00"));
        account.payInterest();
        List<Transaction> history = account.getTransactions();
        Transaction last = history.get(history.size() - 1);
        assertEquals(TransactionType.INTEREST, last.getType());
        assertEquals(bwp("1.00"), last.getAmount());
        assertEquals(bwp("2001.00"), last.getBalanceAfter());
    }

    @Test
    void zeroBalanceEarnsNoInterestAndAddsNoTransaction() {
        SavingsAccount account = new SavingsAccount(customer, "Main Mall");
        account.payInterest();
        assertTrue(account.getTransactions().isEmpty());
    }

    @Test
    void polymorphicInterestRunAppliesEachAccountsOwnRate() {
        SavingsAccount savings = new SavingsAccount(customer, "Main Mall", bwp("2000.00"));
        InvestmentAccount investment = new InvestmentAccount(customer, "Main Mall", bwp("1000.00"));
        ChequeAccount cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown");
        cheque.deposit(bwp("5000.00"));

        for (Account account : customer.getAccounts()) {
            if (account instanceof InterestBearing payer) {
                payer.payInterest();
            }
        }
        assertEquals(bwp("2001.00"), savings.getBalance());
        assertEquals(bwp("1050.00"), investment.getBalance());
        assertEquals(bwp("5000.00"), cheque.getBalance(), "cheque accounts earn no interest");
    }

    // ---- Transaction history ----

    @Test
    void everyBalanceChangeIsRecordedWithBalanceAfter() {
        InvestmentAccount account = new InvestmentAccount(customer, "Main Mall", bwp("500.00"));
        account.deposit(bwp("250.00"));
        account.withdraw(bwp("100.00"));
        List<Transaction> history = account.getTransactions();
        assertEquals(3, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
        assertEquals(TransactionType.WITHDRAWAL, history.get(2).getType());
        assertEquals(bwp("650.00"), history.get(2).getBalanceAfter());
    }

    @Test
    void transactionHistoryCannotBeEdited() {
        Account savings = new SavingsAccount(customer, "Main Mall", bwp("100.00"));
        List<Transaction> history = savings.getTransactions();
        assertThrows(UnsupportedOperationException.class, history::clear);
    }

    @Test
    void customerAccountListCannotBeEditedDirectly() {
        new SavingsAccount(customer, "Main Mall");
        assertThrows(UnsupportedOperationException.class, () -> customer.getAccounts().clear());
    }

    // ---- Polymorphism / overriding ----

    @Test
    void getAccountTypeAndToStringAreOverridden() {
        Account savings = new SavingsAccount(customer, "Main Mall");
        Account cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Francistown");
        assertEquals("Savings", savings.getAccountType());
        assertEquals("Cheque", cheque.getAccountType());
        assertTrue(cheque.toString().startsWith("Cheque account"));
        assertSame(customer, savings.getOwner());
    }

    // ---- User login ----

    @Test
    void loginAcceptsCorrectPasswordOnly() {
        User user = new User("thabo", "secret1", Role.CUSTOMER, customer);
        assertTrue(user.login("secret1"));
        assertFalse(user.login("wrong"));
        assertFalse(user.login(null));
    }

    @Test
    void customerUserNeedsACustomerRecordButStaffDoNot() {
        assertThrows(IllegalArgumentException.class, () -> new User("x", "secret1", Role.CUSTOMER, null));
        User teller = new User("teller1", "secret1", Role.TELLER, null);
        assertEquals(Role.TELLER, teller.getRole());
    }

    @Test
    void shortPasswordsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User("a", "12345", Role.TELLER, null));
    }
}
