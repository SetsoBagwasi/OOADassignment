package bank.dao;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * JDBC implementation of the account queries. Accounts are always loaded together with
 * their customer, so the Customer object and its accounts stay consistent.
 */
public class JdbcAccountDAO implements AccountDAO {

    private final Database db;
    private final JdbcTransactionDAO transactions;

    public JdbcAccountDAO(Database db) {
        this.db = db;
        this.transactions = new JdbcTransactionDAO(db);
    }

    @Override
    public void create(Account account) {
        db.inTransaction(connection -> {
            String sql = "INSERT INTO accounts (account_number, account_type, customer_id, branch, "
                    + "open_date, balance_thebe, employer_name, employer_address) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, account.getAccountNumber());
                ps.setString(2, typeOf(account));
                ps.setInt(3, account.getOwner().getCustomerId());
                ps.setString(4, account.getBranch());
                ps.setString(5, account.getOpenDate().toString());
                ps.setLong(6, Money.toThebe(account.getBalance()));
                if (account instanceof ChequeAccount cheque) {
                    ps.setString(7, cheque.getEmployerName());
                    ps.setString(8, cheque.getEmployerAddress());
                } else {
                    ps.setNull(7, Types.VARCHAR);
                    ps.setNull(8, Types.VARCHAR);
                }
                ps.executeUpdate();
            }
            saveNewTransactions(connection, account);
        });
    }

    @Override
    public void update(Account account) {
        db.inTransaction(connection -> {
            String sql = "UPDATE accounts SET balance_thebe = ?, branch = ? WHERE account_number = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setLong(1, Money.toThebe(account.getBalance()));
                ps.setString(2, account.getBranch());
                ps.setString(3, account.getAccountNumber());
                if (ps.executeUpdate() == 0) {
                    throw new DaoException("Account " + account.getAccountNumber() + " does not exist.");
                }
            }
            saveNewTransactions(connection, account);
        });
    }

    @Override
    public void delete(String accountNumber) {
        db.inTransaction(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM transactions WHERE account_number = ?")) {
                ps.setString(1, accountNumber);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM accounts WHERE account_number = ?")) {
                ps.setString(1, accountNumber);
                if (ps.executeUpdate() == 0) {
                    throw new DaoException("Account " + accountNumber + " does not exist.");
                }
            }
        });
    }

    @Override
    public Optional<Account> findByNumber(String accountNumber) {
        String sql = "SELECT customer_id FROM accounts WHERE account_number = ?";
        Integer customerId = null;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customerId = rs.getInt("customer_id");
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read account: " + e.getMessage(), e);
        }
        if (customerId == null) {
            return Optional.empty();
        }
        return new JdbcCustomerDAO(db).findById(customerId)
                .flatMap(customer -> customer.getAccounts().stream()
                        .filter(a -> a.getAccountNumber().equals(accountNumber))
                        .findFirst());
    }

    @Override
    public List<Account> findByCustomer(int customerId) {
        return new JdbcCustomerDAO(db).findById(customerId)
                .map(customer -> List.copyOf(customer.getAccounts()))
                .orElse(List.of());
    }

    @Override
    public List<Account> findAll() {
        List<Account> all = new ArrayList<>();
        for (Customer customer : new JdbcCustomerDAO(db).findAll()) {
            all.addAll(customer.getAccounts());
        }
        return all;
    }

    /** Reads the customer's account rows and attaches the rebuilt accounts to the customer. */
    void loadAccountsInto(Customer customer) {
        record Row(String number, String type, String branch, String openDate, long balance,
                   String employerName, String employerAddress) {
        }
        String sql = "SELECT account_number, account_type, branch, open_date, balance_thebe, "
                + "employer_name, employer_address FROM accounts WHERE customer_id = ? "
                + "ORDER BY account_number";
        List<Row> rows = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customer.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Row(rs.getString("account_number"), rs.getString("account_type"),
                            rs.getString("branch"), rs.getString("open_date"),
                            rs.getLong("balance_thebe"), rs.getString("employer_name"),
                            rs.getString("employer_address")));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read accounts: " + e.getMessage(), e);
        }
        for (Row row : rows) {
            List<Transaction> history = transactions.findByAccount(row.number());
            BigDecimal balance = Money.fromThebe(row.balance());
            LocalDate opened = LocalDate.parse(row.openDate());
            switch (row.type()) {
                case "SAVINGS" -> SavingsAccount.restore(customer, row.branch(), row.number(),
                        opened, balance, history);
                case "INVESTMENT" -> InvestmentAccount.restore(customer, row.branch(), row.number(),
                        opened, balance, history);
                case "CHEQUE" -> ChequeAccount.restore(customer, row.branch(), row.number(),
                        opened, balance, history, row.employerName(), row.employerAddress());
                default -> throw new DaoException("Unknown account type in database: " + row.type());
            }
        }
    }

    private void saveNewTransactions(Connection connection, Account account) throws SQLException {
        for (Transaction transaction : account.getTransactions()) {
            transactions.insertInTransaction(connection, account.getAccountNumber(), transaction);
        }
    }

    private static String typeOf(Account account) {
        return account.getAccountType().toUpperCase(Locale.ROOT);
    }
}
