package bank.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;


 // A person who can log in.//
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

    // Rebuilds a user read back from the database//
    public static User restore(String username, String salt, String passwordHash, Role role, Customer customer) {
        return new User(username, role, customer, salt, passwordHash);
    }

    // stored with hash so it can be checked later

    public String getSalt() {
        return salt;
    }

    
    public String getPasswordHash() {
        return passwordHash;
    }

    // session starts if the password matches //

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

    // The linked customer to user and password authentication//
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
