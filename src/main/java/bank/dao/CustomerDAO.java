package bank.dao;

import bank.model.Customer;

import java.util.List;
import java.util.Optional;

// Create operations for customer//
public interface CustomerDAO {


    int nextId();

    // Saves a new customer//
    void create(Customer customer);

    // Finds a customer//
    Optional<Customer> findById(int customerId);

    Optional<Customer> findByIdNumber(String idNumber);

    //  customers ordered by surname //
    List<Customer> findAll();

    // Saves changed contact details//
    void update(Customer customer);

    //deletes a customer//
    void delete(int customerId);
}
