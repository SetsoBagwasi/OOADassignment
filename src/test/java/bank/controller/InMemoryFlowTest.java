package bank.controller;

/** Runs every flow test against the in-memory DAOs (no database needed). */
class InMemoryFlowTest extends BankFlowTestBase {

    @Override
    protected void createDaos() {
        InMemoryDaos.Customers customerDao = new InMemoryDaos.Customers();
        this.customers = customerDao;
        this.accounts = new InMemoryDaos.Accounts(customerDao);
        this.users = new InMemoryDaos.Users();
    }
}
