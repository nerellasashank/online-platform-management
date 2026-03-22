package com.cognizant.common.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection — Singleton Pattern
 *
 * WHY SINGLETON:
 *   The entire application needs exactly one JDBC Connection to MySQL.
 *   Creating multiple connections wastes resources and creates
 *   transaction isolation problems.
 *
 * HOW IT WORKS:
 *   1. Private constructor — no one can call new DBConnection()
 *   2. Static getInstance() — returns the one and only instance
 *   3. Reads credentials from db.properties (never hardcoded)
 *   4. Lazy initialization — connection created on first call
 *   5. Reconnect logic — if connection drops, it reopens it
 *
 * V2 MIGRATION NOTE:
 *   In V2 (Spring Boot), this entire class is deleted.
 *   Spring Boot auto-configures a DataSource from application.properties.
 *   Repositories use @Autowired DataSource or JpaRepository instead.
 *   The Repository interfaces (ProductRepository, etc.) stay identical.
 */
public class DBConnection {

    // ── Singleton instance ────────────────────────────────────────────
    // volatile ensures thread-safe visibility in multi-threaded scenarios
    private static volatile DBConnection instance;

    // The single JDBC connection shared across the application
    private Connection connection;

    // Loaded once from db.properties
    private final String url;
    private final String username;
    private final String password;
    private final String driver;

    // ── Private Constructor ───────────────────────────────────────────
    /**
     * Loads db.properties and opens the JDBC connection.
     * Private — called only once by getInstance().
     */
    private DBConnection() {
        Properties props = loadProperties();
        this.driver   = props.getProperty("db.driver");
        this.url      = props.getProperty("db.url");
        this.username = props.getProperty("db.username");
        this.password = props.getProperty("db.password");
        this.connection = openConnection();
    }

    // ── getInstance — Thread-safe Double-Checked Locking ─────────────
    /**
     * Returns the one and only DBConnection instance.
     * Thread-safe via double-checked locking pattern.
     *
     * @return DBConnection singleton
     */
    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }

    // ── getConnection ─────────────────────────────────────────────────
    /**
     * Returns a live JDBC Connection.
     * Auto-reconnects if the connection has been closed or timed out.
     *
     * Usage in Repository:
     *   Connection conn = DBConnection.getInstance().getConnection();
     *   PreparedStatement ps = conn.prepareStatement("SELECT ...");
     *
     * @return java.sql.Connection — live, open connection
     */
    public Connection getConnection() {
        try {
            // isClosed() or isValid(2) checks if connection is still alive
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                System.out.println("[DBConnection] Reconnecting to database...");
                connection = openConnection();
            }
        } catch (SQLException e) {
            System.err.println("[DBConnection] Connection check failed: " + e.getMessage());
            connection = openConnection();
        }
        return connection;
    }

    // ── closeConnection ───────────────────────────────────────────────
    /**
     * Closes the JDBC connection.
     * Called by Main.java on application shutdown.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DBConnection] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
        }
    }

    // ── Private Helpers ───────────────────────────────────────────────

    /**
     * Loads db.properties from the classpath (src/main/resources/).
     */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (is == null) {
                throw new RuntimeException(
                    "[DBConnection] db.properties not found in classpath. " +
                    "Make sure it exists at src/main/resources/db.properties"
                );
            }
            props.load(is);

        } catch (IOException e) {
            throw new RuntimeException(
                "[DBConnection] Failed to load db.properties: " + e.getMessage(), e
            );
        }
        return props;
    }

    /**
     * Opens a fresh JDBC connection using loaded properties.
     */
    private Connection openConnection() {
        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("[DBConnection] Connected to MySQL successfully.");
            return conn;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "[DBConnection] MySQL JDBC driver not found: " + driver, e
            );
        } catch (SQLException e) {
            throw new RuntimeException(
                "[DBConnection] Cannot connect to database. " +
                "Check db.properties and ensure MySQL is running.\n" +
                "URL: " + url + "\nError: " + e.getMessage(), e
            );
        }
    }
}
