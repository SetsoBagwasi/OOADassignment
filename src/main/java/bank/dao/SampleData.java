package bank.dao;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.Role;
import bank.model.SavingsAccount;
import bank.model.User;

import java.math.BigDecimal;

/**
 * Fills an empty database with demonstration records: 2 staff logins, 10 customers
 * (with 15 accounts and their transactions) and 3 customer logins.
 * The assignment asks for 10 sample records at the final presentation.
 *
 * <p>Demo logins: admin / admin123, teller / teller123, thabo / password1,
 * neo / password2, lesedi / password3.
 */
public final class SampleData {

    private SampleData() {
    }

    /** Adds the demonstration records only if there are no customers yet. Returns true if it added them. */
    public static boolean seedIfEmpty(CustomerDAO customers, AccountDAO accounts, UserDAO users) {
        if (!customers.findAll().isEmpty()) {
            return false;
        }
        addUser(users, new User("admin", "admin123", Role.ADMINISTRATOR, null));
        addUser(users, new User("teller", "teller123", Role.TELLER, null));

        Customer thabo = add(customers, "Thabo", "Moatlhodi", "Plot 123, Gaborone", "71234567", "123456789");
        savings(accounts, thabo, "Main Mall", "2000.00");
        investment(accounts, thabo, "Main Mall", "1500.00");
        cheque(accounts, thabo, "Main Mall", "Acme Ltd", "Plot 9, Francistown", "8500.00");

        Customer neo = add(customers, "Neo", "Kgosi", "Block 5, Francistown", "72345678", "234567891");
        savings(accounts, neo, "Francistown", "800.00");

        Customer lesedi = add(customers, "Lesedi", "Mothibi", "Plot 77, Maun", "73456789", "345678912");
        investment(accounts, lesedi, "Maun", "5000.00");

        Customer kabo = add(customers, "Kabo", "Sebego", "Plot 45, Gaborone", "74567891", "456789123");
        cheque(accounts, kabo, "Main Mall", "Botswana Power Corporation", "Plot 9, Gaborone", "12000.00");
        savings(accounts, kabo, "Main Mall", "300.00");

        Customer tshepo = add(customers, "Tshepo", "Mogapi", "Mogoditshane", "75678912", "567891234");
        savings(accounts, tshepo, "Main Mall", "1250.50");

        Customer boitumelo = add(customers, "Boitumelo", "Ramotswa", "Plot 8, Palapye", "76789123", "678912345");
        investment(accounts, boitumelo, "Main Mall", "750.00");
        savings(accounts, boitumelo, "Main Mall", "100.00");

        Customer kagiso = add(customers, "Kagiso", "Seretse", "Tlokweng", "77891234", "789123456");
        cheque(accounts, kagiso, "Main Mall", "Choppies Enterprises", "Gaborone", "6400.00");

        Customer mpho = add(customers, "Mpho", "Dikgang", "Plot 30, Lobatse", "78912345", "891234567");
        savings(accounts, mpho, "Main Mall", "4500.00");

        Customer naledi = add(customers, "Naledi", "Phiri", "Plot 2, Orapa", "79123456", "912345678");
        investment(accounts, naledi, "Maun", "2500.00");
        cheque(accounts, naledi, "Maun", "Debswana", "Orapa", "15000.00");

        Customer onkabetse = add(customers, "Onkabetse", "Gaobakwe", "Plot 61, Serowe", "70123456", "102345678");
        savings(accounts, onkabetse, "Main Mall", "650.00");

        addUser(users, new User("thabo", "password1", Role.CUSTOMER, thabo));
        addUser(users, new User("neo", "password2", Role.CUSTOMER, neo));
        addUser(users, new User("lesedi", "password3", Role.CUSTOMER, lesedi));
        return true;
    }

    /** Creates the user unless that username already exists. */
    private static void addUser(UserDAO users, User user) {
        if (users.findByUsername(user.getUsername()).isEmpty()) {
            users.create(user);
        }
    }

    private static Customer add(CustomerDAO customers, String first, String surname,
                                String address, String phone, String idNumber) {
        Customer customer = new Customer(customers.nextId(), first, surname, address, phone,
                first.toLowerCase() + "." + surname.toLowerCase() + "@example.com", idNumber);
        customers.create(customer);
        return customer;
    }

    private static void savings(AccountDAO accounts, Customer owner, String branch, String deposit) {
        accounts.create(new SavingsAccount(owner, branch, new BigDecimal(deposit)));
    }

    private static void investment(AccountDAO accounts, Customer owner, String branch, String deposit) {
        accounts.create(new InvestmentAccount(owner, branch, new BigDecimal(deposit)));
    }

    private static void cheque(AccountDAO accounts, Customer owner, String branch,
                               String employer, String employerAddress, String salary) {
        Account account = new ChequeAccount(owner, branch, employer, employerAddress);
        account.deposit(new BigDecimal(salary), "Salary");
        accounts.create(account);
    }
}
