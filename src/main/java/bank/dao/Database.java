package bank.dao;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Owns the single JDBC connection to the SQLite database and creates the tables
 * (from schema.sql) the first time it is opened. The DAO classes share one Database.
 */
public class Database implements AutoCloseable {

    /** A piece of JDBC work that runs inside one database transaction. */
    @FunctionalInterface
    public interface SqlWork {
        void run(Connection connection) throws SQLException;
    }

    private final Connection connection;

    private final boolean sqlite;

    /** Connects with a URL only (SQLite). */
    public Database(String jdbcUrl) {
        this(jdbcUrl, null, null);
    }

    /** Connects with a URL, user name and password (SQL Server). */
    public Database(String jdbcUrl, String user, String password) {
        this.sqlite = jdbcUrl.startsWith("jdbc:sqlite:");
        this.connection = open(jdbcUrl, user, password);
        if (sqlite) {
            // SQLite creates its own tables from schema.sql. For SQL Server the tables
            // already exist: you created them with schema-mssql.sql in SSMS.
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            } catch (SQLException e) {
                throw new DaoException("Cannot configure the database: " + e.getMessage(), e);
            }
            createSchema();
        }
    }

    /**
     * Reads database.properties from the folder the program runs in (keys: url, user, password).
     * If the file is missing, a local SQLite file banking.db is used instead.
     */
    public static Database fromConfig() {
        Path file = Path.of("database.properties");
        if (!Files.exists(file)) {
            return file("banking.db");
        }
        Properties p = new Properties();
        try (var in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (IOException e) {
            throw new DaoException("Cannot read database.properties: " + e.getMessage(), e);
        }
        String url = p.getProperty("url");
        if (url == null || url.isBlank()) {
            throw new DaoException("database.properties has no url line.");
        }
        return new Database(url.trim(), p.getProperty("user"), p.getProperty("password"));
    }

    /** A database stored in a file, for example "banking.db". It is created if it does not exist. */
    public static Database file(String path) {
        return new Database("jdbc:sqlite:" + path);
    }

    /** A throw-away database that lives only while the application runs. Used by the tests. */
    public static Database inMemory() {
        return new Database("jdbc:sqlite::memory:");
    }

    private static Connection open(String jdbcUrl, String user, String password) {
        try {
            return user == null
                    ? DriverManager.getConnection(jdbcUrl)
                    : DriverManager.getConnection(jdbcUrl, user, password);
        } catch (SQLException e) {
            throw new DaoException("Cannot open the database: " + e.getMessage(), e);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * Runs the work as one all-or-nothing transaction: it is committed if the work
     * finishes, and rolled back if the work throws, so a failure never leaves a half-saved change.
     */
    public void inTransaction(SqlWork work) {
        try {
            boolean previous = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                work.run(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DaoException("Database error: " + e.getMessage(), e);
        }
    }

    private void createSchema() {
        String script;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new DaoException("schema.sql was not found on the classpath.");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            script = reader.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new DaoException("Cannot read schema.sql: " + e.getMessage(), e);
        }
        try (Statement statement = connection.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql.trim());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot create the tables: " + e.getMessage(), e);
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DaoException("Cannot close the database: " + e.getMessage(), e);
        }
    }
}
