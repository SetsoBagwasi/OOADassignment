package bank.dao;

import bank.model.Account;

import java.util.List;
import java.util.Optional;

/** Create, read, update and delete operations for accounts and their transactions. */
public interface AccountDAO {

    /** Saves a new account and its transactions. The customer must already be saved. */
    void create(Account account);

    Optional<Account> findByNumber(String accountNumber);

    List<Account> findByCustomer(int customerId);

    List<Account> findAll();

    /** Saves the balance and any transactions that were added since the last save, all or nothing. */
    void update(Account account);

    /** Deletes an account together with its transactions. */
    void delete(String accountNumber);
}
