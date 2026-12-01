package bank.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.SampleData;
import bank.dao.UserDAO;
import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.Role;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import bank.model.TransactionType;
import bank.model.User;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the system from the controllers down: controller, domain model and data access.
 * The same tests run twice: against in-memory DAOs (InMemoryFlowTest) and against the real
 * SQLite database through JDBC (JdbcFlowTest). A subclass only decides which DAOs to use.
 */
abstract class BankFlowTestBase {

    protected CustomerDAO customers;
    protected AccountDAO accounts;
    protected UserDAO users;

    protected Session session;
    protected LoginController login;
    protected CustomerController customerController;
    protected AccountController accountController;

    /** Subclasses assign customers, accounts and users here, each test gets fresh, empty DAOs. */
    protected abstract void createDaos();

    @BeforeEach
    void setUpBase() {
        createDaos();
        users.create(new User("admin", "admin123", Role.ADMINISTRATOR, null));
        users.create(new User("teller", "teller123", Role.TELLER, null));
        session = new Session();
        login = new LoginController(users, session);
        customerController = new CustomerController(customers, users, session);
        accountController = new AccountController(customers, accounts, session);
    }

    private static BigDecimal bwp(String value) {
        return new BigDecimal(value);
    }

    private Customer registerThabo() {
        login.login("teller", "teller123");
        return customerController.registerCustomer("Thabo", "Moatlhodi", "Gaborone", "71234567",
                "thabo@example.com", "123456789");
    }

    private String message(Runnable action) {
        return assertThrows(BankException.class, action::run).getMessage();
    }

    // ---- Login ----

    @Test
    void tellerCanLogIn() {
        User user = login.login("teller", "teller123");
        assertEquals(Role.TELLER, user.getRole());
        assertTrue(session.isLoggedIn());
        assertTrue(session.isStaff());
    }

    @Test
    void usernameIsNotCaseSensitive() {
        login.login("TELLER", "teller123");
        assertTrue(session.isLoggedIn());
    }

    @Test
    void wrongPasswordAndUnknownUserGiveTheSameMessage() {
        String wrongPassword = message(() -> login.login("teller", "nope"));
        String unknownUser = message(() -> login.login("nobody", "teller123"));
        assertEquals("Invalid username or password.", wrongPassword);
        assertEquals(wrongPassword, unknownUser);
        assertFalse(session.isLoggedIn());
    }

    @Test
    void threeWrongPasswordsLockTheUser() {
        for (int i = 0; i < 3; i++) {
            message(() -> login.login("teller", "wrong"));
        }
        String locked = message(() -> login.login("teller", "teller123"));
        assertTrue(locked.contains("locked"));
        assertFalse(session.isLoggedIn());
    }

    @Test
    void successfulLoginResetsTheFailureCount() {
        message(() -> login.login("teller", "wrong"));
        message(() -> login.login("teller", "wrong"));
        login.login("teller", "teller123");
        login.logout();
        message(() -> login.login("teller", "wrong"));
        login.login("teller", "teller123");
        assertTrue(session.isLoggedIn());
    }

    @Test
    void blankCredentialsAreRejected() {
        assertEquals("Enter your username and password.", message(() -> login.login("", "x")));
        assertEquals("Enter your username and password.", message(() -> login.login("teller", "")));
    }

    @Test
    void logoutEndsTheSession() {
        login.login("teller", "teller123");
        login.logout();
        assertFalse(session.isLoggedIn());
        assertEquals("Please log in first.", message(() -> accountController.getBalance("ACC1")));
    }

    // ---- Registration ----

    @Test
    void tellerRegistersACustomerWhoIsSaved() {
        Customer customer = registerThabo();
        assertEquals(1, customer.getCustomerId());
        Customer saved = customers.findByIdNumber("123456789").orElseThrow();
        assertEquals("Thabo Moatlhodi", saved.getFullName());
    }

    @Test
    void duplicateIdNumberIsRejected() {
        registerThabo();
        String text = message(() -> customerController.registerCustomer("Other", "Person", "Maun",
                "70000000", "", "123456789"));
        assertEquals("A customer with this ID number is already registered.", text);
        assertEquals(1, customers.findAll().size());
    }

    @Test
    void missingFieldsAreRejected() {
        login.login("teller", "teller123");
        String text = message(() -> customerController.registerCustomer("", "Person", "Maun",
                "70000000", "", "999"));
        assertEquals("First name is required.", text);
        assertTrue(customers.findAll().isEmpty());
    }

    @Test
    void onlyStaffCanRegisterCustomers() {
        registerThabo();
        customerController.createCustomerLogin(1, "thabo", "password1");
        login.logout();
        login.login("thabo", "password1");
        assertEquals("Only bank staff can do this.", message(() -> customerController.registerCustomer(
                "A", "B", "C", "D", "", "555")));
    }

    @Test
    void nobodyLoggedInCannotRegister() {
        assertEquals("Please log in first.", message(() -> customerController.registerCustomer(
                "A", "B", "C", "D", "", "555")));
    }

    @Test
    void customerLoginCanBeCreatedOnceAndUsed() {
        registerThabo();
        customerController.createCustomerLogin(1, "thabo", "password1");
        assertEquals("That username is already taken.",
                message(() -> customerController.createCustomerLogin(1, "THABO", "password2")));
        login.logout();
        User user = login.login("thabo", "password1");
        assertEquals(Role.CUSTOMER, user.getRole());
        assertEquals(1, user.getCustomer().getCustomerId());
    }

    @Test
    void contactDetailsCanBeUpdated() {
        registerThabo();
        customerController.updateContactDetails(1, "Plot 5, Maun", "72000000", "new@example.com");
        Customer saved = customers.findById(1).orElseThrow();
        assertEquals("Plot 5, Maun", saved.getAddress());
        assertEquals("72000000", saved.getPhone());
    }

    // ---- Opening accounts ----

    @Test
    void customerCanHoldAllThreeAccountTypes() {
        registerThabo();
        accountController.openSavings(1, "Main Mall", "");
        accountController.openInvestment(1, "Main Mall", "500.00");
        accountController.openCheque(1, "Main Mall", "Acme Ltd", "Francistown");
        List<Account> held = accountController.getAccountsFor(1);
        assertEquals(3, held.size());
        assertTrue(held.stream().anyMatch(a -> a instanceof SavingsAccount));
        assertTrue(held.stream().anyMatch(a -> a instanceof InvestmentAccount));
        assertTrue(held.stream().anyMatch(a -> a instanceof ChequeAccount));
    }

    @Test
    void investmentBelowMinimumIsRejectedAndNothingIsSaved() {
        registerThabo();
        String text = message(() -> accountController.openInvestment(1, "Main Mall", "499.99"));
        assertTrue(text.contains("500.00"));
        assertTrue(accounts.findByCustomer(1).isEmpty());
    }

    @Test
    void investmentOpensAtExactlyFiveHundredWithOpeningTransaction() {
        registerThabo();
        Account account = accountController.openInvestment(1, "Main Mall", "500.00");
        Account saved = accounts.findByNumber(account.getAccountNumber()).orElseThrow();
        assertEquals(bwp("500.00"), saved.getBalance());
        assertEquals(1, saved.getTransactions().size());
    }

    @Test
    void chequeNeedsEmployerDetails() {
        registerThabo();
        assertEquals("Employer name is required.",
                message(() -> accountController.openCheque(1, "Main Mall", "", "Francistown")));
        assertEquals("Employer address is required.",
                message(() -> accountController.openCheque(1, "Main Mall", "Acme Ltd", " ")));
        assertTrue(accounts.findByCustomer(1).isEmpty());
    }

    @Test
    void accountCannotBeOpenedForAnUnknownCustomer() {
        login.login("teller", "teller123");
        assertEquals("Customer not found.", message(() -> accountController.openSavings(42, "Main Mall", "")));
    }

    // ---- Deposits, withdrawals, history ----

    @Test
    void depositIsSavedAndSurvivesReload() {
        registerThabo();
        Account account = accountController.openSavings(1, "Main Mall", "");
        BigDecimal balance = accountController.deposit(account.getAccountNumber(), "1250.50");
        assertEquals(bwp("1250.50"), balance);
        Account reloaded = accounts.findByNumber(account.getAccountNumber()).orElseThrow();
        assertEquals(bwp("1250.50"), reloaded.getBalance());
        assertEquals(1, reloaded.getTransactions().size());
    }

    @Test
    void withdrawalWorksOnInvestmentAndCheque() {
        registerThabo();
        Account investment = accountController.openInvestment(1, "Main Mall", "1000.00");
        Account cheque = accountController.openCheque(1, "Main Mall", "Acme Ltd", "Francistown");
        accountController.deposit(cheque.getAccountNumber(), "300.00");
        assertEquals(bwp("900.00"), accountController.withdraw(investment.getAccountNumber(), "100"));
        assertEquals(bwp("0.00"), accountController.withdraw(cheque.getAccountNumber(), "300.00"));
        assertEquals(bwp("900.00"), accounts.findByNumber(investment.getAccountNumber()).orElseThrow().getBalance());
    }

    @Test
    void savingsWithdrawalIsRejected() {
        registerThabo();
        Account savings = accountController.openSavings(1, "Main Mall", "1000.00");
        assertEquals("Savings accounts do not allow withdrawals.",
                message(() -> accountController.withdraw(savings.getAccountNumber(), "10")));
        assertEquals(bwp("1000.00"), accounts.findByNumber(savings.getAccountNumber()).orElseThrow().getBalance());
    }

    @Test
    void overdrawingIsRejectedAndBalanceIsUnchanged() {
        registerThabo();
        Account investment = accountController.openInvestment(1, "Main Mall", "600.00");
        String text = message(() -> accountController.withdraw(investment.getAccountNumber(), "600.01"));
        assertTrue(text.startsWith("Insufficient funds"));
        Account reloaded = accounts.findByNumber(investment.getAccountNumber()).orElseThrow();
        assertEquals(bwp("600.00"), reloaded.getBalance());
        assertEquals(1, reloaded.getTransactions().size());
    }

    @Test
    void badAmountsAreRejectedWithClearMessages() {
        registerThabo();
        String number = accountController.openSavings(1, "Main Mall", "").getAccountNumber();
        assertEquals("Enter an amount.", message(() -> accountController.deposit(number, "")));
        assertEquals("The amount must be a number, for example 250.00.",
                message(() -> accountController.deposit(number, "abc")));
        assertEquals("The amount must be greater than zero.", message(() -> accountController.deposit(number, "0")));
        assertEquals("The amount must be greater than zero.", message(() -> accountController.deposit(number, "-5")));
        assertEquals("Use at most two decimal places.", message(() -> accountController.deposit(number, "10.123")));
        assertEquals(bwp("0.00"), accounts.findByNumber(number).orElseThrow().getBalance());
    }

    @Test
    void unknownAccountNumberIsReported() {
        login.login("teller", "teller123");
        assertEquals("Account ACC0 was not found.", message(() -> accountController.deposit("ACC0", "10")));
        assertEquals("Choose an account.", message(() -> accountController.deposit(" ", "10")));
    }

    @Test
    void historyIsNewestFirstAndKeepsEveryTransaction() {
        registerThabo();
        String number = accountController.openInvestment(1, "Main Mall", "500.00").getAccountNumber();
        accountController.deposit(number, "250.00");
        accountController.withdraw(number, "100.00");
        List<Transaction> history = accountController.getTransactionHistory(number);
        assertEquals(3, history.size());
        assertEquals(TransactionType.WITHDRAWAL, history.get(0).getType());
        assertEquals(bwp("650.00"), history.get(0).getBalanceAfter());
        assertEquals(TransactionType.DEPOSIT, history.get(2).getType());
        assertEquals("Opening deposit", history.get(2).getNote());
    }

    @Test
    void balanceIsExactAfterManySmallDeposits() {
        registerThabo();
        String number = accountController.openSavings(1, "Main Mall", "").getAccountNumber();
        for (int i = 0; i < 10; i++) {
            accountController.deposit(number, "0.01");
        }
        assertEquals(bwp("0.10"), accountController.getBalance(number));
    }

    // ---- Interest ----

    @Test
    void administratorRunsMonthlyInterest() {
        registerThabo();
        String savings = accountController.openSavings(1, "Main Mall", "2000.00").getAccountNumber();
        String investment = accountController.openInvestment(1, "Main Mall", "1000.00").getAccountNumber();
        String cheque = accountController.openCheque(1, "Main Mall", "Acme Ltd", "Francistown").getAccountNumber();
        accountController.deposit(cheque, "5000.00");
        login.logout();

        login.login("admin", "admin123");
        InterestRunResult result = accountController.payMonthlyInterest();

        assertEquals(2, result.accountsPaid());
        assertEquals(bwp("51.00"), result.totalInterest());
        assertEquals(bwp("2001.00"), accountController.getBalance(savings));
        assertEquals(bwp("1050.00"), accountController.getBalance(investment));
        assertEquals(bwp("5000.00"), accountController.getBalance(cheque));
        List<Transaction> history = accountController.getTransactionHistory(investment);
        assertEquals(TransactionType.INTEREST, history.get(0).getType());
        assertEquals(bwp("50.00"), history.get(0).getAmount());
    }

    @Test
    void interestIsNotPaidOnAZeroBalance() {
        registerThabo();
        accountController.openSavings(1, "Main Mall", "");
        login.logout();
        login.login("admin", "admin123");
        InterestRunResult result = accountController.payMonthlyInterest();
        assertEquals(0, result.accountsPaid());
        assertEquals(0, result.totalInterest().signum());
    }

    @Test
    void tellerCannotRunInterest() {
        login.login("teller", "teller123");
        assertEquals("Only an administrator can do this.", message(() -> accountController.payMonthlyInterest()));
    }

    // ---- Customer access rules ----

    @Test
    void customerSeesAndUsesOnlyTheirOwnAccounts() {
        Customer thabo = registerThabo();
        customerController.createCustomerLogin(thabo.getCustomerId(), "thabo", "password1");
        String thabosAccount = accountController.openSavings(1, "Main Mall", "100.00").getAccountNumber();
        Customer neo = customerController.registerCustomer("Neo", "Kgosi", "Francistown", "72345678", "", "234567891");
        String neosAccount = accountController.openSavings(neo.getCustomerId(), "Main Mall", "200.00").getAccountNumber();
        login.logout();

        login.login("thabo", "password1");
        assertEquals(1, accountController.getAccountsFor(1).size());
        assertEquals(bwp("150.00"), accountController.deposit(thabosAccount, "50.00"));
        assertEquals("You can only use your own accounts.", message(() -> accountController.getAccountsFor(2)));
        assertEquals("You can only use your own accounts.", message(() -> accountController.deposit(neosAccount, "1")));
        assertEquals("You can only use your own accounts.", message(() -> accountController.getBalance(neosAccount)));
        assertEquals("Only bank staff can do this.", message(() -> accountController.listAllAccounts()));
    }

    @Test
    void customerCanOpenAnAccountForThemselvesOnly() {
        Customer thabo = registerThabo();
        customerController.createCustomerLogin(thabo.getCustomerId(), "thabo", "password1");
        customerController.registerCustomer("Neo", "Kgosi", "Francistown", "72345678", "", "234567891");
        login.logout();
        login.login("thabo", "password1");
        accountController.openSavings(1, "Main Mall", "");
        assertEquals("You can only use your own accounts.", message(() -> accountController.openSavings(2, "Main Mall", "")));
    }

    // ---- Sample data ----

    @Test
    void sampleDataAddsTenCustomersAndDemoLogins() {
        assertTrue(SampleData.seedIfEmpty(customers, accounts, users));
        assertEquals(10, customers.findAll().size());
        assertEquals(15, accounts.findAll().size());
        assertFalse(SampleData.seedIfEmpty(customers, accounts, users));
        assertEquals(10, customers.findAll().size());
        login.login("thabo", "password1");
        assertEquals(3, accountController.getAccountsFor(1).size());
    }

    // ---- The full flow from the assignment ----

    @Test
    void fullUserFlowFromLoginToDatabase() {
        // 1. A teller logs in, registers a customer, gives them a login and opens their accounts
        login.login("teller", "teller123");
        Customer customer = customerController.registerCustomer("Kabo", "Sebego", "Plot 45, Gaborone",
                "74567891", "kabo@example.com", "456789123");
        customerController.createCustomerLogin(customer.getCustomerId(), "kabo", "secret1");
        String cheque = accountController.openCheque(customer.getCustomerId(), "Main Mall",
                "Botswana Power Corporation", "Gaborone").getAccountNumber();
        String investment = accountController.openInvestment(customer.getCustomerId(), "Main Mall",
                "1000.00").getAccountNumber();
        accountController.deposit(cheque, "12000.00");
        login.logout();

        // 2. The customer logs in and uses their own accounts
        login.login("kabo", "secret1");
        accountController.withdraw(cheque, "2000.00");
        accountController.deposit(investment, "500.00");
        assertEquals(bwp("10000.00"), accountController.getBalance(cheque));
        assertEquals(bwp("1500.00"), accountController.getBalance(investment));
        login.logout();

        // 3. The administrator pays interest
        login.login("admin", "admin123");
        InterestRunResult result = accountController.payMonthlyInterest();
        assertEquals(1, result.accountsPaid());
        assertEquals(bwp("75.00"), result.totalInterest());
        login.logout();

        // 4. Straight from the data layer: the final state is what was stored
        Account storedInvestment = accounts.findByNumber(investment).orElseThrow();
        Account storedCheque = accounts.findByNumber(cheque).orElseThrow();
        assertEquals(bwp("1575.00"), storedInvestment.getBalance());
        assertEquals(bwp("10000.00"), storedCheque.getBalance());
        assertEquals(3, storedInvestment.getTransactions().size());
        assertEquals(2, storedCheque.getTransactions().size());
    }
}
