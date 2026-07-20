package com.shopsphere.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class to manage database connections and transactions.
 * Uses ThreadLocal to manage transaction boundary contexts.
 */
public class DbConnectionManager {

    private static String url;
    private static String username;
    private static String password;

    private static final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    static {
        loadConfig();
    }

    private static void loadConfig() {
        Properties properties = new Properties();
        try (InputStream input = DbConnectionManager.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
                url = properties.getProperty("db.url");
                username = properties.getProperty("db.username");
                password = properties.getProperty("db.password");
            } else {
                System.err.println("Warning: db.properties not found in resources. Falling back to environment variables.");
            }
        } catch (IOException e) {
            System.err.println("Error loading db.properties: " + e.getMessage());
        }

        // Environment variable overrides (useful for containers/environments)
        String envUrl = System.getenv("SHOPSPHERE_DB_URL");
        String envUser = System.getenv("SHOPSPHERE_DB_USER");
        String envPass = System.getenv("SHOPSPHERE_DB_PASSWORD");

        if (envUrl != null) url = envUrl;
        if (envUser != null) username = envUser;
        if (envPass != null) password = envPass;

        if (url == null || username == null) {
            System.err.println("Database URL and username must be configured!");
        }

        // Register JDBC driver explicitly (optional in modern JDBC but good practice for console apps)

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    /**
     * Gets a connection. If a transaction is active on this thread, returns the transaction connection.
     * Otherwise, returns a new standalone connection.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = transactionConnection.get();
        if (conn != null && !conn.isClosed()) {
            return conn;
        }
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Starts a transaction on the current thread.
     */
    public static void startTransaction() throws SQLException {
        if (isTransactionActive()) {
            throw new SQLException("Transaction is already active on this thread.");
        }
        Connection conn = DriverManager.getConnection(url, username, password);
        conn.setAutoCommit(false);
        transactionConnection.set(conn);
    }

    /**
     * Commits the active transaction on the current thread.
     */
    public static void commitTransaction() throws SQLException {
        Connection conn = transactionConnection.get();
        if (conn == null || conn.isClosed()) {
            throw new SQLException("No active transaction found to commit.");
        }
        try {
            conn.commit();
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } finally {
                transactionConnection.remove();
            }
        }
    }

    /**
     * Rolls back the active transaction on the current thread.
     */
    public static void rollbackTransaction() {
        Connection conn = transactionConnection.get();
        if (conn == null) {
            return; // No active transaction to rollback
        }
        try {
            if (!conn.isClosed()) {
                conn.rollback();
            }
        } catch (SQLException e) {
            System.err.println("Error rolling back transaction: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection during rollback: " + e.getMessage());
            } finally {
                transactionConnection.remove();
            }
        }
    }

    /**
     * Checks if a transaction is currently active on the current thread.
     */
    public static boolean isTransactionActive() {
        Connection conn = transactionConnection.get();
        try {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Closes the connection. If the connection belongs to an active transaction,
     * it does NOT close it, leaving the transaction control to commit/rollback.
     */
    public static void closeConnection(Connection conn) {
        if (conn == null) {
            return;
        }

        Connection transConn = transactionConnection.get();
        // If this is the active transaction connection, do not close it yet
        if (conn == transConn) {
            return;
        }
        try {
            if (!conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
