package bank.dao;

import bank.model.Transaction;

import java.util.List;

// Reads and writes the transaction history/
public interface TransactionDAO {

    // Saves a transaction(deposit withdrwal) and gives it the id the database generated.//
    void insert(String accountNumber, Transaction transaction);

    //All transactions of one account//
    List<Transaction> findByAccount(String accountNumber);
}
