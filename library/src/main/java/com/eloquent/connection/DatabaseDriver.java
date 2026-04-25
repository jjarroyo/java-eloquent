package com.eloquent.connection;

public enum DatabaseDriver {
    SQLITE("org.sqlite.JDBC", "jdbc:sqlite:"),
    MYSQL("com.mysql.cj.jdbc.Driver", "jdbc:mysql://"),
    POSTGRES("org.postgresql.Driver", "jdbc:postgresql://");

    private final String driverClass;
    private final String urlPrefix;

    DatabaseDriver(String driverClass, String urlPrefix) {
        this.driverClass = driverClass;
        this.urlPrefix = urlPrefix;
    }

    public String getDriverClass() { return driverClass; }
    public String getUrlPrefix()   { return urlPrefix; }
}
