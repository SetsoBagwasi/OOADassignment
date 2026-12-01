package bank.controller;

import bank.dao.UserDAO;
import bank.model.User;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Handles login and logout. Three wrong passwords in a row lock that username until restart. */
public class LoginController {

    static final int MAX_FAILED_ATTEMPTS = 3;

    private final UserDAO users;
    private final Session session;
    private final Map<String, Integer> failedAttempts = new HashMap<>();

    public LoginController(UserDAO users, Session session) {
        this.users = users;
        this.session = session;
    }

    /**
     * Checks the credentials and starts the session.
     *
     * @throws BankException with one generic message for a wrong username or password,
     *         so the screen never reveals which of the two was wrong
     */
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new BankException("Enter your username and password.");
        }
        String name = username.trim();
        String key = name.toLowerCase(Locale.ROOT);
        if (failedAttempts.getOrDefault(key, 0) >= MAX_FAILED_ATTEMPTS) {
            throw new BankException("Too many failed attempts. This user is locked until the application restarts.");
        }
        Optional<User> found = users.findByUsername(name);
        if (found.isPresent() && found.get().login(password)) {
            failedAttempts.remove(key);
            session.start(found.get());
            return found.get();
        }
        failedAttempts.merge(key, 1, Integer::sum);
        throw new BankException("Invalid username or password.");
    }

    public void logout() {
        session.end();
    }

    public Session getSession() {
        return session;
    }
}
