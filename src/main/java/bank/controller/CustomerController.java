package bank.controller;

import bank.dao.CustomerDAO;
import bank.dao.DaoException;
import bank.dao.UserDAO;
import bank.model.Customer;
import bank.model.Role;
import bank.model.User;

import java.util.List;

/** Registers customers, creates their logins and looks them up. Takes text from the views and validates it. */
public class CustomerController {

    private final CustomerDAO customers;
    private final UserDAO users;
    private final Session session;

    public CustomerController(CustomerDAO customers, UserDAO users, Session session) {
        this.customers = customers;
        this.users = users;
        this.session = session;
    }

    /** Staff only. Rejects missing fields and an ID number that is already registered. */
    public Customer registerCustomer(String firstName, String surname, String address,
                                     String phone, String email, String idNumber) {
        session.requireStaff();
        Customer customer;
        try {
            if (idNumber != null && customers.findByIdNumber(idNumber.trim()).isPresent()) {
                throw new BankException("A customer with this ID number is already registered.");
            }
            customer = new Customer(customers.nextId(), firstName, surname, address, phone, email, idNumber);
            customers.create(customer);
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        } catch (DaoException e) {
            throw new BankException("The customer could not be saved: " + e.getMessage(), e);
        }
        return customer;
    }

    /** Staff only. Gives an existing customer a login so they can use the system themselves. */
    public User createCustomerLogin(int customerId, String username, String password) {
        session.requireStaff();
        try {
            Customer customer = customers.findById(customerId)
                    .orElseThrow(() -> new BankException("Customer not found."));
            if (users.findByUsername(username == null ? "" : username.trim()).isPresent()) {
                throw new BankException("That username is already taken.");
            }
            User user = new User(username, password, Role.CUSTOMER, customer);
            users.create(user);
            return user;
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        } catch (DaoException e) {
            throw new BankException("The login could not be saved: " + e.getMessage(), e);
        }
    }

    /** Staff only. */
    public List<Customer> listCustomers() {
        session.requireStaff();
        return customers.findAll();
    }

    /** Staff may look up anyone; a customer only themselves. */
    public Customer getCustomer(int customerId) {
        session.requireCustomerAccess(customerId);
        return customers.findById(customerId).orElseThrow(() -> new BankException("Customer not found."));
    }

    /** Changes address, phone and email. Staff may change anyone; a customer only themselves. */
    public Customer updateContactDetails(int customerId, String address, String phone, String email) {
        session.requireCustomerAccess(customerId);
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new BankException("Customer not found."));
        try {
            customer.updateContactDetails(address, phone, email);
            customers.update(customer);
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage(), e);
        } catch (DaoException e) {
            throw new BankException("The details could not be saved: " + e.getMessage(), e);
        }
        return customer;
    }
}
