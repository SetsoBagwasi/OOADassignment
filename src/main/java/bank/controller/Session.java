package bank.controller;

import bank.model.Account;
import bank.model.Role;
import bank.model.User;

/**
 * Remembers who is logged in and decides what that person may do (role-based access).
 * The controllers ask the session before they act.
 */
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

    /** The logged-in user, or null if nobody is logged in. */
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

    /** Staff may act for any customer; a customer may act only for themselves. */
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
