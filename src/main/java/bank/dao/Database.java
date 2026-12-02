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


public class Database implements AutoCloseable {

    @FunctionalInterface
    public interface SqlWork {
        void run(Connection connection) throws SQLException;
    }

    private final Connection connection;

    private final boolean sqlite;


    public Database(String jdbcUrl) {
        this(jdbcUrl, null, null);
    }

    
    public Database(String jdbcUrl, String user, String password) {
        this.sqlite = jdbcUrl.startsWith("jdbc:sqlite:");
        this.connection = open(jdbcUrl, user, password);
        if (sqlite) {
        
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            } catch (SQLException e) {
                throw new DaoException("Cannot configure the database: " + e.getMessage(), e);
            }
            createSchema();
        }
    }

    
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

    
    public static Database file(String path) {
        return new Database("jdbc:sqlite:" + path);
    }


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
