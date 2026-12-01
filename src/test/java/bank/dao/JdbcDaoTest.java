package bank.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the JDBC data access classes directly against an in-memory SQLite database. */
class JdbcDaoTest {

    private Database db;
    private JdbcCustomerDAO customers;
    private JdbcAccountDAO accounts;
    private JdbcTransactionDAO transactions;
    private JdbcUserDAO users;

    private static BigDecimal bwp(String value) {
        return new BigDecimal(value);
    }

    @BeforeEach
    void setUp() {
        db = Database.inMemory();
        customers = new JdbcCustomerDAO(db);
        accounts = new JdbcAccountDAO(db);
        transactions = new JdbcTransactionDAO(db);
        users = new JdbcUserDAO(db);
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    private Customer saveCustomer() {
        Customer customer = new Customer(customers.nextId(), "Thabo", "Moatlhodi", "Gaborone",
                "71234567", "t@example.com", "123456789");
        customers.create(customer);
        return customer;
    }

    // ---- Customers ----

    @Test
    void customerRoundTrip() {
        Customer saved = saveCustomer();
        Customer loaded = customers.findById(saved.getCustomerId()).orElseThrow();
        assertEquals("Thabo Moatlhodi", loaded.getFullName());
        assertEquals("123456789", loaded.getIdNumber());
        assertEquals("t@example.com", loaded.getEmail());
        assertTrue(customers.findByIdNumber("123456789").isPresent());
        assertTrue(customers.findById(99).isEmpty());
    }

    @Test
    void nextIdGrows() {
        assertEquals(1, customers.nextId());
        saveCustomer();
        assertEquals(2, customers.nextId());
    }

    @Test
    void customerUpdateChangesContactDetails() {
        Customer customer = saveCustomer();
        customer.updateContactDetails("Maun", "72000000", "new@example.com");
        customers.update(customer);
        Customer loaded = customers.findById(customer.getCustomerId()).orElseThrow();
        assertEquals("Maun", loaded.getAddress());
        assertEquals("72000000", loaded.getPhone());
    }

    @Test
    void duplicateIdNumberIsRejectedByTheDatabase() {
        saveCustomer();
        Customer clash = new Customer(customers.nextId(), "Other", "Person", "Maun", "70", "", "123456789");
        assertThrows(DaoException.class, () -> customers.create(clash));
    }

    @Test
    void customerWithAccountsCannotBeDeletedUntilAccountsAreGone() {
        Customer customer = saveCustomer();
        Account account = new SavingsAccount(customer, "Main Mall", bwp("100.00"));
        accounts.create(account);
        assertThrows(DaoException.class, () -> customers.delete(customer.getCustomerId()));
        accounts.delete(account.getAccountNumber());
        customers.delete(customer.getCustomerId());
        assertTrue(customers.findById(customer.getCustomerId()).isEmpty());
    }

    // ---- Accounts ----

    @Test
    void allThreeAccountTypesRoundTrip() {
        Customer customer = saveCustomer();
        accounts.create(new SavingsAccount(customer, "Main Mall", bwp("2000.00")));
        accounts.create(new InvestmentAccount(customer, "Maun", bwp("500.00")));
        ChequeAccount cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Plot 9, Francistown");
        cheque.deposit(bwp("8500.00"), "Salary");
        accounts.create(cheque);

        Customer loaded = customers.findById(customer.getCustomerId()).orElseThrow();
        assertEquals(3, loaded.getAccounts().size());
        ChequeAccount loadedCheque = (ChequeAccount) accounts.findByNumber(cheque.getAccountNumber()).orElseThrow();
        assertEquals("Acme Ltd", loadedCheque.getEmployerName());
        assertEquals("Plot 9, Francistown", loadedCheque.getEmployerAddress());
        assertEquals(bwp("8500.00"), loadedCheque.getBalance());
        assertEquals(cheque.getOpenDate(), loadedCheque.getOpenDate());
        assertEquals("Salary", loadedCheque.getTransactions().get(0).getNote());
        assertEquals(1, accounts.findByCustomer(customer.getCustomerId()).stream()
                .filter(a -> a instanceof InvestmentAccount).count());
    }

    @Test
    void newTransactionsGetDatabaseIdsAndAreNotInsertedTwice() {
        Customer customer = saveCustomer();
        SavingsAccount account = new SavingsAccount(customer, "Main Mall", bwp("100.00"));
        Transaction opening = account.getTransactions().get(0);
        assertFalse(opening.isSaved());
        accounts.create(account);
        assertTrue(opening.isSaved());

        account.deposit(bwp("50.00"));
        accounts.update(account);
        accounts.update(account);
        List<Transaction> stored = transactions.findByAccount(account.getAccountNumber());
        assertEquals(2, stored.size());
        assertEquals(bwp("150.00"), stored.get(1).getBalanceAfter());
        assertEquals(TransactionType.DEPOSIT, stored.get(1).getType());
    }

    @Test
    void balancesAreExactToTheThebe() {
        Customer customer = saveCustomer();
        SavingsAccount account = new SavingsAccount(customer, "Main Mall");
        accounts.create(account);
        for (int i = 0; i < 10; i++) {
            account.deposit(bwp("0.01"));
        }
        accounts.update(account);
        assertEquals(bwp("0.10"), accounts.findByNumber(account.getAccountNumber()).orElseThrow().getBalance());
    }

    @Test
    void failedCreateRollsBackEverything() {
        Customer unsaved = new Customer(77, "No", "Row", "Nowhere", "70", "", "000000000");
        SavingsAccount account = new SavingsAccount(unsaved, "Main Mall", bwp("100.00"));
        assertThrows(DaoException.class, () -> accounts.create(account));
        assertTrue(accounts.findAll().isEmpty());
        assertTrue(transactions.findByAccount(account.getAccountNumber()).isEmpty());
    }

    @Test
    void updatingAnUnknownAccountFails() {
        Customer customer = saveCustomer();
        SavingsAccount neverSaved = new SavingsAccount(customer, "Main Mall");
        assertThrows(DaoException.class, () -> accounts.update(neverSaved));
    }

    @Test
    void deletingAnAccountAlsoRemovesItsTransactions() {
        Customer customer = saveCustomer();
        SavingsAccount account = new SavingsAccount(customer, "Main Mall", bwp("100.00"));
        accounts.create(account);
        accounts.delete(account.getAccountNumber());
        assertTrue(accounts.findByNumber(account.getAccountNumber()).isEmpty());
        assertTrue(transactions.findByAccount(account.getAccountNumber()).isEmpty());
    }

    @Test
    void reloadedAccountsDoNotReuseOldAccountNumbers() {
        Customer customer = saveCustomer();
        SavingsAccount first = new SavingsAccount(customer, "Main Mall");
        accounts.create(first);
        Customer reloaded = customers.findById(customer.getCustomerId()).orElseThrow();
        SavingsAccount next = new SavingsAccount(reloaded, "Main Mall");
        assertFalse(next.getAccountNumber().equals(first.getAccountNumber()));
    }

    // ---- Users ----

    @Test
    void userRoundTripKeepsThePasswordCheckable() {
        users.create(new User("teller", "teller123", Role.TELLER, null));
        User loaded = users.findByUsername("TELLER").orElseThrow();
        assertEquals(Role.TELLER, loaded.getRole());
        assertTrue(loaded.login("teller123"));
        assertFalse(loaded.login("wrong"));
        assertTrue(users.findByUsername("nobody").isEmpty());
    }

    @Test
    void customerUserIsLinkedToTheirCustomer() {
        Customer customer = saveCustomer();
        users.create(new User("thabo", "password1", Role.CUSTOMER, customer));
        User loaded = users.findByUsername("thabo").orElseThrow();
        assertEquals(customer.getCustomerId(), loaded.getCustomer().getCustomerId());
    }

    @Test
    void duplicateUsernameIsRejected() {
        users.create(new User("teller", "teller123", Role.TELLER, null));
        assertThrows(DaoException.class, () -> users.create(new User("TELLER", "another1", Role.TELLER, null)));
    }

    @Test
    void passwordCanBeReplacedAndUserDeleted() {
        users.create(new User("teller", "teller123", Role.TELLER, null));
        users.update(new User("teller", "newpass99", Role.TELLER, null));
        assertTrue(users.findByUsername("teller").orElseThrow().login("newpass99"));
        users.delete("teller");
        assertTrue(users.findAll().isEmpty());
    }

    // ---- Sample data ----

    @Test
    void sampleDataIsStoredAndSeedsOnlyOnce() {
        assertTrue(SampleData.seedIfEmpty(customers, accounts, users));
        assertEquals(10, customers.findAll().size());
        assertEquals(15, accounts.findAll().size());
        assertEquals(5, users.findAll().size());
        assertFalse(SampleData.seedIfEmpty(customers, accounts, users));
    }
}
