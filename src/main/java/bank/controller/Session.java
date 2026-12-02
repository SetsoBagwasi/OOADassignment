package bank.controller;

import bank.model.Account;
import bank.model.Role;
import bank.model.User;

// decides roles then begins respectives operations//
public class Session {

    private User user;

    void start(User user) {
        this.user = user;
    }

    void end() {
        this.user = null;
    }

    public boolean isLoggedIn() {
        return user != null;
    }

    //  logged in user//

    public User getUser() {
        return user;
    }

    public boolean isStaff() {
        return user != null && (user.getRole() == Role.TELLER || user.getRole() == Role.ADMINISTRATOR);
    }

    public boolean isAdministrator() {
        return user != null && user.getRole() == Role.ADMINISTRATOR;
    }

    public void requireLogin() {
        if (user == null) {
            throw new BankException("Please log in first.");
        }
    }

    public void requireStaff() {
        requireLogin();
        if (!isStaff()) {
            throw new BankException("Only bank staff can do this.");
        }
    }

    public void requireAdministrator() {
        requireLogin();
        if (!isAdministrator()) {
            throw new BankException("Only an administrator can do this.");
        }
    }


    public void requireCustomerAccess(int customerId) {
        requireLogin();
        if (isStaff()) {
            return;
        }
        if (user.getCustomer() == null || user.getCustomer().getCustomerId() != customerId) {
            throw new BankException("You can only use your own accounts.");
        }
    }

    public void requireAccess(Account account) {
        requireCustomerAccess(account.getOwner().getCustomerId());
    }
}
