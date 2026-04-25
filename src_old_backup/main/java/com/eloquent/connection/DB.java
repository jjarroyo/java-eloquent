package com.eloquent.connection;

import com.eloquent.exceptions.EloquentException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton connection manager.
 *
 * Bootstrap once at app startup:
 *   DB.configure(DatabaseConfig.sqlite("app.db"));
 *
 * Then retrieve connection anywhere:
 *   Connection con = DB.connection();
 */
public class DB {

    private static DatabaseConfig config;
    private static Connection     connection;

    private DB() {}

    // ── Configuration ───────────────────────────────────────────────────────

    public static void configure(DatabaseConfig cfg) {
        config = cfg;
        connection = null; // reset on reconfigure
        try {
            Class.forName(cfg.getDriver().getDriverClass());
        } catch (ClassNotFoundException e) {
            throw new EloquentException("JDBC driver not found: "
                + cfg.getDriver().getDriverClass()
                + ". Make sure the dependency is in your classpath.", e);
        }
    }

    // ── Get connection (lazy + auto-reconnect) ──────────────────────────────

    public static Connection connection() {
        if (config == null) {
            throw new EloquentException(
                "DB not configured. Call DB.configure(DatabaseConfig) first.");
        }
        try {
            if (connection == null || connection.isClosed()) {
                String url  = config.buildUrl();
                String user = config.getUsername();
                String pass = config.getPassword();

                connection = (user != null)
                    ? DriverManager.getConnection(url, user, pass)
                    : DriverManager.getConnection(url);
            }
            return connection;
        } catch (SQLException e) {
            throw new EloquentException("Could not open database connection.", e);
        }
    }

    // ── Raw exec (for setup scripts, migrations, etc.) ─────────────────────

    public static int rawExec(String sql, Object... params) {
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql)) {
            com.eloquent.builder.QueryBuilder.bindParams(ps, java.util.Arrays.asList(params));
            return ps.executeUpdate();
        } catch (java.sql.SQLException e) {
            throw new com.eloquent.exceptions.EloquentException("rawExec failed: " + e.getMessage(), e);
        }
    }

    // ── Close manually (optional, e.g. on app shutdown) ────────────────────

    public static void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) {}
            connection = null;
        }
    }

    // ── Getters ─────────────────────────────────────────────────────────────

    /** Returns the configured database driver (SQLITE, MYSQL, POSTGRES). */
    public static DatabaseDriver getDriver() {
        if (config == null) {
            throw new EloquentException(
                "DB not configured. Call DB.configure(DatabaseConfig) first.");
        }
        return config.getDriver();
    }

    // ── Transaction support ─────────────────────────────────────────────────

    /** Execute a block inside a transaction. Auto-commits on success, rolls back on exception. */
    public static void transaction(Runnable block) {
        try {
            Connection con = connection();
            con.setAutoCommit(false);
            try {
                block.run();
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw new EloquentException("Transaction rolled back: " + e.getMessage(), e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (EloquentException e) {
            throw e;
        } catch (SQLException e) {
            throw new EloquentException("Transaction failed: " + e.getMessage(), e);
        }
    }

    /** Begin a manual transaction. */
    public static void beginTransaction() {
        try {
            connection().setAutoCommit(false);
        } catch (SQLException e) {
            throw new EloquentException("beginTransaction failed: " + e.getMessage(), e);
        }
    }

    /** Commit the current transaction. */
    public static void commit() {
        try {
            connection().commit();
            connection().setAutoCommit(true);
        } catch (SQLException e) {
            throw new EloquentException("commit failed: " + e.getMessage(), e);
        }
    }

    /** Rollback the current transaction. */
    public static void rollback() {
        try {
            connection().rollback();
            connection().setAutoCommit(true);
        } catch (SQLException e) {
            throw new EloquentException("rollback failed: " + e.getMessage(), e);
        }
    }
}
