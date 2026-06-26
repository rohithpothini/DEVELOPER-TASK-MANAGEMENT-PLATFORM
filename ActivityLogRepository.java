package com.devtask.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized JDBC connection provider.
 *
 * In a larger production app this would be replaced by a connection pool
 * (HikariCP), but a single-connection-per-call DriverManager setup is
 * intentionally simple here so it's easy to read and explain in an
 * interview, while still being "real" JDBC.
 *
 * Connection details are read from environment variables with sane
 * local-development defaults, so the same code works in dev and in a
 * container without code changes.
 */
public final class DatabaseConfig {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/devtask_platform?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static final String URL = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
    private static final String USERNAME = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);

    static {
        try {
            // Explicit driver load - works across older JDBC drivers too.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            AppLogger.error(DatabaseConfig.class,
                    "MySQL JDBC driver not found on classpath. Did you add mysql-connector-j to lib/?", e);
        }
    }

    private DatabaseConfig() {
    }

    /**
     * Opens a brand-new JDBC connection. Caller is responsible for closing it
     * (always done via try-with-resources in the repository layer).
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
