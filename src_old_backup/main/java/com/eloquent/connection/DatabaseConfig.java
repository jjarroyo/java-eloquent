package com.eloquent.connection;

/**
 * Fluent configuration for database connections.
 *
 * Usage:
 *   DatabaseConfig.sqlite("myapp.db")
 *   DatabaseConfig.mysql("localhost", 3306, "mydb", "root", "secret")
 *   DatabaseConfig.postgres("localhost", 5432, "mydb", "admin", "pass")
 */
public class DatabaseConfig {

    private DatabaseDriver driver;
    private String host;
    private int    port;
    private String database;
    private String username;
    private String password;

    // ── Factories ──────────────────────────────────────────────────────────

    public static DatabaseConfig sqlite(String filePath) {
        DatabaseConfig c = new DatabaseConfig();
        c.driver   = DatabaseDriver.SQLITE;
        c.database = filePath;
        return c;
    }

    public static DatabaseConfig mysql(String host, int port,
                                       String database,
                                       String username, String password) {
        DatabaseConfig c = new DatabaseConfig();
        c.driver   = DatabaseDriver.MYSQL;
        c.host     = host;
        c.port     = port;
        c.database = database;
        c.username = username;
        c.password = password;
        return c;
    }

    public static DatabaseConfig postgres(String host, int port,
                                          String database,
                                          String username, String password) {
        DatabaseConfig c = new DatabaseConfig();
        c.driver   = DatabaseDriver.POSTGRES;
        c.host     = host;
        c.port     = port;
        c.database = database;
        c.username = username;
        c.password = password;
        return c;
    }

    // ── Build JDBC URL ──────────────────────────────────────────────────────

    public String buildUrl() {
        return switch (driver) {
            case SQLITE   -> driver.getUrlPrefix() + database;
            case MYSQL    -> driver.getUrlPrefix() + host + ":" + port + "/" + database
                             + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            case POSTGRES -> driver.getUrlPrefix() + host + ":" + port + "/" + database;
        };
    }

    // ── Getters ─────────────────────────────────────────────────────────────

    public DatabaseDriver getDriver()   { return driver; }
    public String         getUsername() { return username; }
    public String         getPassword() { return password; }
}
