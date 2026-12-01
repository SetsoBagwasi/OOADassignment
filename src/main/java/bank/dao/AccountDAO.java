package bank.dao;

import bank.model.Account;

import java.util.List;
import java.util.Optional;

// Create operations for accounts / /
public interface AccountDAO {

    //Saves a new account and it history transactions//
    void create(Account account);

    Optional<Account> findByNumber(String accountNumber);

    List<Account> findByCustomer(int customerId);

    List<Account> findAll();

    // Saves the balance //
    void update(Account account);

    //deletes the account
    void delete(String accountNumber);
}
