package bank.dao;

import bank.model.Customer;

import java.util.List;
import java.util.Optional;

/** Create, read, update and delete operations for customers. */
public interface CustomerDAO {

    /** The next unused customer id. */
    int nextId();

    /** Saves a new customer. */
    void create(Customer customer);

    /** Finds a customer, with all of their accounts loaded. */
    Optional<Customer> findById(int customerId);

    Optional<Customer> findByIdNumber(String idNumber);

    /** All customers, ordered by surname then first name. */
    List<Customer> findAll();

    /** Saves changed contact details (address, phone, email). */
    void update(Customer customer);

    /** Deletes a customer. Fails if the customer still has accounts or a login. */
    void delete(int customerId);
}
