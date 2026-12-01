package bank.dao;

import bank.model.User;

import java.util.List;
import java.util.Optional;

/** Create, read, update and delete operations for login users. */
public interface UserDAO {

    void create(User user);

    /** Finds a user by username (not case sensitive). */
    Optional<User> findByUsername(String username);

    List<User> findAll();

    /** Replaces the stored salt, hash and role of an existing user. */
    void update(User user);

    void delete(String username);
}
