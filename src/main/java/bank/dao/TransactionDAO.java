package bank.dao;

import bank.model.Transaction;

import java.util.List;

/** Reads and writes the transaction history of accounts. History is append-only. */
public interface TransactionDAO {

    /** Saves a transaction and gives it the id the database generated. */
    void insert(String accountNumber, Transaction transaction);

    /** All transactions of one account, oldest first. */
    List<Transaction> findByAccount(String accountNumber);
}
