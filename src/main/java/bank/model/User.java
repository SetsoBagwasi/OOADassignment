package bank.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * A person who can log in. The password is never stored: only a random salt and
 * the SHA-256 hash of salt + password are kept.
 * Customers have a linked Customer record; tellers and administrators do not.
 */
public class User {

    private final String username;
    private final String salt;
    private final String passwordHash;
    private final Role role;
    private final Customer customer;

    public User(String username, String password, Role role, Customer customer) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        if (role == Role.CUSTOMER && customer == null) {
            throw new IllegalArgumentException("A customer user must be linked to a customer.");
        }
        this.username = username.trim();
        this.role = role;
        this.customer = customer;
        this.salt = newSalt();
        this.passwordHash = hash(salt, password);
    }

    private User(String username, Role role, Customer customer, String salt, String passwordHash) {
        this.username = username;
        this.role = role;
        this.customer = customer;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    /** Rebuilds a user read back from the database, keeping the stored salt and hash. */
    public static User restore(String username, String salt, String passwordHash, Role role, Customer customer) {
        return new User(username, role, customer, salt, passwordHash);
    }

    /** The random salt, stored with the hash so the password can be checked later. */
    public String getSalt() {
        return salt;
    }

    /** The salted SHA-256 hash of the password. The password itself is never available. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @return true if the password matches the stored hash */
    public boolean login(String password) {
        if (password == null) {
            return false;
        }
        byte[] expected = passwordHash.getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(salt, password).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    /** The linked customer, or null for staff users. */
    public Customer getCustomer() {
        return customer;
    }

    private static String newSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available.", e);
        }
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
