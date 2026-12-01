package bank.controller;

import bank.dao.Database;
import bank.dao.JdbcAccountDAO;
import bank.dao.JdbcCustomerDAO;
import bank.dao.JdbcUserDAO;
import org.junit.jupiter.api.AfterEach;

/**
 * Runs every flow test against a real SQLite database through JDBC (an in-memory database,
 * created fresh for each test). This is the end-to-end integration test:
 * controller, domain model, JDBC data access and the database tables together.
 */
class JdbcFlowTest extends BankFlowTestBase {

    private Database db;

    @Override
    protected void createDaos() {
        db = Database.inMemory();
        this.customers = new JdbcCustomerDAO(db);
        this.accounts = new JdbcAccountDAO(db);
        this.users = new JdbcUserDAO(db);
    }

    @AfterEach
    void closeDatabase() {
        db.close();
    }
}
