package bank.dao;

import bank.model.Transaction;
import bank.model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of the transaction history queries. */
public class JdbcTransactionDAO implements TransactionDAO {

    private final Database db;

    public JdbcTransactionDAO(Database db) {
        this.db = db;
    }

    @Override
    public void insert(String accountNumber, Transaction transaction) {
        db.inTransaction(connection -> insertInTransaction(connection, accountNumber, transaction));
    }

    /** Inserts using a connection that is already inside a transaction. Already saved rows are skipped. */
    void insertInTransaction(Connection connection, String accountNumber, Transaction transaction)
            throws SQLException {
        if (transaction.isSaved()) {
            return;
        }
        String sql = "INSERT INTO transactions "
                + "(account_number, date_time, type, amount_thebe, balance_after_thebe, note) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, accountNumber);
            ps.setString(2, transaction.getDateTime().toString());
            ps.setString(3, transaction.getType().name());
            ps.setLong(4, Money.toThebe(transaction.getAmount()));
            ps.setLong(5, Money.toThebe(transaction.getBalanceAfter()));
            ps.setString(6, transaction.getNote());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    transaction.markSaved(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Transaction> findByAccount(String accountNumber) {
        String sql = "SELECT transaction_id, date_time, type, amount_thebe, balance_after_thebe, note "
                + "FROM transactions WHERE account_number = ? ORDER BY transaction_id";
        List<Transaction> result = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(Transaction.restore(
                            rs.getInt("transaction_id"),
                            LocalDateTime.parse(rs.getString("date_time")),
                            TransactionType.valueOf(rs.getString("type")),
                            Money.fromThebe(rs.getLong("amount_thebe")),
                            Money.fromThebe(rs.getLong("balance_after_thebe")),
                            rs.getString("note")));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read transactions: " + e.getMessage(), e);
        }
        return result;
    }
}
