package bank.dao;

import bank.model.Customer;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of the customer queries. */
public class JdbcCustomerDAO implements CustomerDAO {

    private final Database db;

    public JdbcCustomerDAO(Database db) {
        this.db = db;
    }

    @Override
    public int nextId() {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COALESCE(MAX(customer_id), 0) + 1 FROM customers");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DaoException("Cannot read the next customer id: " + e.getMessage(), e);
        }
    }

    @Override
    public void create(Customer customer) {
        db.inTransaction(connection -> {
            String sql = "INSERT INTO customers "
                    + "(customer_id, first_name, surname, address, phone, email, id_number) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, customer.getCustomerId());
                ps.setString(2, customer.getFirstName());
                ps.setString(3, customer.getSurname());
                ps.setString(4, customer.getAddress());
                ps.setString(5, customer.getPhone());
                ps.setString(6, customer.getEmail());
                ps.setString(7, customer.getIdNumber());
                ps.executeUpdate();
            }
        });
    }

    @Override
    public Optional<Customer> findById(int customerId) {
        String sql = "SELECT customer_id, first_name, surname, address, phone, email, id_number "
                + "FROM customers WHERE customer_id = ?";
        Customer customer = null;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customer = new Customer(rs.getInt("customer_id"), rs.getString("first_name"),
                            rs.getString("surname"), rs.getString("address"), rs.getString("phone"),
                            rs.getString("email"), rs.getString("id_number"));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read customer: " + e.getMessage(), e);
        }
        if (customer == null) {
            return Optional.empty();
        }
        new JdbcAccountDAO(db).loadAccountsInto(customer);
        return Optional.of(customer);
    }

    @Override
    public Optional<Customer> findByIdNumber(String idNumber) {
        Integer customerId = null;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT customer_id FROM customers WHERE id_number = ?")) {
            ps.setString(1, idNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customerId = rs.getInt("customer_id");
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read customer: " + e.getMessage(), e);
        }
        return customerId == null ? Optional.empty() : findById(customerId);
    }

    @Override
    public List<Customer> findAll() {
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT customer_id FROM customers ORDER BY surname, first_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("customer_id"));
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read customers: " + e.getMessage(), e);
        }
        List<Customer> customers = new ArrayList<>();
        for (int id : ids) {
            findById(id).ifPresent(customers::add);
        }
        return customers;
    }

    @Override
    public void update(Customer customer) {
        db.inTransaction(connection -> {
            String sql = "UPDATE customers SET address = ?, phone = ?, email = ? WHERE customer_id = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, customer.getAddress());
                ps.setString(2, customer.getPhone());
                ps.setString(3, customer.getEmail());
                ps.setInt(4, customer.getCustomerId());
                if (ps.executeUpdate() == 0) {
                    throw new DaoException("Customer " + customer.getCustomerId() + " does not exist.");
                }
            }
        });
    }

    @Override
    public void delete(int customerId) {
        try {
            db.inTransaction(connection -> {
                try (PreparedStatement ps = connection.prepareStatement(
                        "DELETE FROM customers WHERE customer_id = ?")) {
                    ps.setInt(1, customerId);
                    if (ps.executeUpdate() == 0) {
                        throw new DaoException("Customer " + customerId + " does not exist.");
                    }
                }
            });
        } catch (DaoException e) {
            if (e.getCause() instanceof SQLException) {
                throw new DaoException("Customer " + customerId
                        + " still has accounts or a login, so it cannot be deleted.", e);
            }
            throw e;
        }
    }
}
