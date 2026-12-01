package bank.dao;

import bank.model.User;

import java.util.List;
import java.util.Optional;

// Creates operations for users//
public interface UserDAO {

    void create(User user);

    // Finds a user by username//
    Optional<User> findByUsername(String username);

    List<User> findAll();

    // Replaces user with respective role//
    void update(User user);

    void delete(String username);
}
