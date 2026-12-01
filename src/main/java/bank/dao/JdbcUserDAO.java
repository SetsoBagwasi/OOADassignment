package bank.dao;

import bank.model.Customer;
import bank.model.Role;
import bank.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of the login user queries. Only the salted hash is stored, never the password. */
public class JdbcUserDAO implements UserDAO {

    private final Database db;

    public JdbcUserDAO(Database db) {
        this.db = db;
    }

    @Override
    public void create(User user) {
        db.inTransaction(connection -> {
            String sql = "INSERT INTO users (username, salt, password_hash, role, customer_id) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getSalt());
                ps.setString(3, user.getPasswordHash());
                ps.setString(4, user.getRole().name());
                if (user.getCustomer() == null) {
                    ps.setNull(5, Types.INTEGER);
                } else {
                    ps.setInt(5, user.getCustomer().getCustomerId());
                }
                ps.executeUpdate();
            }
        });
    }

    @Override
    public Optional<User> findByUsername(String username) {
        record Row(String username, String salt, String hash, String role, Integer customerId) {
        }
        String sql = "SELECT username, salt, password_hash, role, customer_id FROM users WHERE username = ?";
        Row row = null;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int customerId = rs.getInt("customer_id");
                    Integer linked = rs.wasNull() ? null : customerId;
                    row = new Row(rs.getString("username"), rs.getString("salt"),
                            rs.getString("password_hash"), rs.getString("role"), linked);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read user: " + e.getMessage(), e);
        }
        if (row == null) {
            return Optional.empty();
        }
        Customer customer = null;
        if (row.customerId() != null) {
            customer = new JdbcCustomerDAO(db).findById(row.customerId()).orElse(null);
        }
        return Optional.of(User.restore(row.username(), row.salt(), row.hash(),
                Role.valueOf(row.role()), customer));
    }

    @Override
    public List<User> findAll() {
        List<String> names = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT username FROM users ORDER BY username");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("username"));
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read users: " + e.getMessage(), e);
        }
        List<User> users = new ArrayList<>();
        for (String name : names) {
            findByUsername(name).ifPresent(users::add);
        }
        return users;
    }

    @Override
    public void update(User user) {
        db.inTransaction(connection -> {
            String sql = "UPDATE users SET salt = ?, password_hash = ?, role = ? WHERE username = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, user.getSalt());
                ps.setString(2, user.getPasswordHash());
                ps.setString(3, user.getRole().name());
                ps.setString(4, user.getUsername());
                if (ps.executeUpdate() == 0) {
                    throw new DaoException("User " + user.getUsername() + " does not exist.");
                }
            }
        });
    }

    @Override
    public void delete(String username) {
        db.inTransaction(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM users WHERE username = ?")) {
                ps.setString(1, username);
                if (ps.executeUpdate() == 0) {
                    throw new DaoException("User " + username + " does not exist.");
                }
            }
        });
    }
}
