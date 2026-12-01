package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.DaoException;
import bank.dao.UserDAO;
import bank.model.Account;
import bank.model.Customer;
import bank.model.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Simple in-memory stand-ins for the DAO interfaces. They let the controller tests run
 * without a database, and prove the controllers depend only on the interfaces.
 */
final class InMemoryDaos {

    private InMemoryDaos() {
    }

    static final class Customers implements CustomerDAO {
        final Map<Integer, Customer> byId = new LinkedHashMap<>();

        @Override
        public int nextId() {
            return byId.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        }

        @Override
        public void create(Customer customer) {
            if (byId.containsKey(customer.getCustomerId())
                    || findByIdNumber(customer.getIdNumber()).isPresent()) {
                throw new DaoException("Duplicate customer.");
            }
            byId.put(customer.getCustomerId(), customer);
        }

        @Override
        public Optional<Customer> findById(int customerId) {
            return Optional.ofNullable(byId.get(customerId));
        }

        @Override
        public Optional<Customer> findByIdNumber(String idNumber) {
            return byId.values().stream().filter(c -> c.getIdNumber().equals(idNumber)).findFirst();
        }

        @Override
        public List<Customer> findAll() {
            List<Customer> all = new ArrayList<>(byId.values());
            all.sort(Comparator.comparing(Customer::getSurname).thenComparing(Customer::getFirstName));
            return all;
        }

        @Override
        public void update(Customer customer) {
            if (!byId.containsKey(customer.getCustomerId())) {
                throw new DaoException("Customer does not exist.");
            }
        }

        @Override
        public void delete(int customerId) {
            byId.remove(customerId);
        }
    }

    static final class Accounts implements AccountDAO {
        private final Customers customers;
        final Map<String, Account> byNumber = new LinkedHashMap<>();

        Accounts(Customers customers) {
            this.customers = customers;
        }

        @Override
        public void create(Account account) {
            if (customers.findById(account.getOwner().getCustomerId()).isEmpty()) {
                throw new DaoException("The customer must be saved before the account.");
            }
            byNumber.put(account.getAccountNumber(), account);
        }

        @Override
        public Optional<Account> findByNumber(String accountNumber) {
            return Optional.ofNullable(byNumber.get(accountNumber));
        }

        @Override
        public List<Account> findByCustomer(int customerId) {
            List<Account> result = new ArrayList<>();
            for (Account a : byNumber.values()) {
                if (a.getOwner().getCustomerId() == customerId) {
                    result.add(a);
                }
            }
            return result;
        }

        @Override
        public List<Account> findAll() {
            return new ArrayList<>(byNumber.values());
        }

        @Override
        public void update(Account account) {
            if (!byNumber.containsKey(account.getAccountNumber())) {
                throw new DaoException("Account does not exist.");
            }
        }

        @Override
        public void delete(String accountNumber) {
            byNumber.remove(accountNumber);
        }
    }

    static final class Users implements UserDAO {
        final Map<String, User> byName = new LinkedHashMap<>();

        @Override
        public void create(User user) {
            String key = user.getUsername().toLowerCase();
            if (byName.containsKey(key)) {
                throw new DaoException("Duplicate username.");
            }
            byName.put(key, user);
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return Optional.ofNullable(byName.get(username.toLowerCase()));
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(byName.values());
        }

        @Override
        public void update(User user) {
            byName.put(user.getUsername().toLowerCase(), user);
        }

        @Override
        public void delete(String username) {
            byName.remove(username.toLowerCase());
        }
    }
}
