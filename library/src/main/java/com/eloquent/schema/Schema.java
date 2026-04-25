package com.eloquent.schema;

import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseDriver;
import com.eloquent.exceptions.EloquentException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Fluent schema / migration helper. Similar to Laravel's Schema facade.
 *
 * <pre>
 * Schema.createIfNotExists("users", t -> {
 *     t.id();
 *     t.string("name");
 *     t.string("email", 150).unique();
 *     t.integer("age").defaultValue(18);
 *     t.boolean_("active").defaultValue(true);
 *     t.text("bio").nullable();
 *     t.timestamps();
 * });
 *
 * Schema.dropIfExists("users");
 * boolean exists = Schema.hasTable("users");
 * </pre>
 */
public class Schema {

    @FunctionalInterface
    public interface TableCallback {
        void define(Blueprint table);
    }

    public static void create(String table, TableCallback cb) {
        exec(buildSQL(table, false, cb));
    }

    public static void createIfNotExists(String table, TableCallback cb) {
        exec(buildSQL(table, true, cb));
    }

    public static void drop(String table) {
        exec("DROP TABLE " + table);
    }

    public static void dropIfExists(String table) {
        exec("DROP TABLE IF EXISTS " + table);
    }

    public static boolean hasTable(String table) {
        try {
            var rs = DB.connection().getMetaData().getTables(null, null, table, null);
            return rs.next();
        } catch (SQLException e) {
            throw new EloquentException("hasTable failed: " + e.getMessage(), e);
        }
    }

    private static String buildSQL(String table, boolean ifNotExists, TableCallback cb) {
        Blueprint bp = new Blueprint();
        cb.define(bp);
        String ifNot = ifNotExists ? "IF NOT EXISTS " : "";
        // Detect driver for dialect-specific SQL
        DatabaseDriver driver = DB.getDriver();
        String cols  = String.join(",\n  ", bp.buildColumns(driver));
        return "CREATE TABLE " + ifNot + table + " (\n  " + cols + "\n)";
    }

    private static void exec(String sql) {
        try {
            DB.connection().createStatement().execute(sql);
        } catch (SQLException e) {
            throw new EloquentException("Schema error: " + e.getMessage() + "\nSQL: " + sql, e);
        }
    }

    // ── Blueprint ────────────────────────────────────────────────────────────

    public static class Blueprint {

        private final List<ColumnDef> columns = new ArrayList<>();

        public ColumnDef id()                             { return add("id","INTEGER").primaryKey().autoIncrement(); }
        public ColumnDef string(String name)              { return add(name,"VARCHAR(255)"); }
        public ColumnDef string(String name, int length)  { return add(name,"VARCHAR("+length+")"); }
        public ColumnDef text(String name)                { return add(name,"TEXT"); }
        public ColumnDef integer(String name)             { return add(name,"INTEGER"); }
        public ColumnDef bigInteger(String name)          { return add(name,"BIGINT"); }
        public ColumnDef decimal(String name, int p, int s){ return add(name,"DECIMAL("+p+","+s+")"); }
        public ColumnDef double_(String name)             { return add(name,"DOUBLE"); }
        public ColumnDef float_(String name)              { return add(name,"FLOAT"); }
        public ColumnDef boolean_(String name)            { return add(name,"BOOLEAN"); }
        public ColumnDef date(String name)                { return add(name,"DATE"); }
        public ColumnDef dateTime(String name)            { return add(name,"DATETIME"); }
        public ColumnDef timestamp(String name)           { return add(name,"TIMESTAMP"); }
        public ColumnDef blob(String name)                { return add(name,"BLOB"); }
        public ColumnDef foreignId(String name)           { return add(name,"INTEGER"); }
        public ColumnDef column(String name, String type) { return add(name,type); }

        public void timestamps()  { add("created_at","DATETIME").nullable(); add("updated_at","DATETIME").nullable(); }
        public void softDeletes() { add("deleted_at","DATETIME").nullable(); }

        List<String> buildColumns(DatabaseDriver driver) {
            return columns.stream().map(c -> c.build(driver)).toList();
        }

        private ColumnDef add(String name, String type) {
            ColumnDef def = new ColumnDef(name, type);
            columns.add(def);
            return def;
        }
    }

    // ── ColumnDef ─────────────────────────────────────────────────────────────

    public static class ColumnDef {
        private final String name, type;
        private boolean isPk, isAutoInc, isNotNull = true, isUnique;
        private String defaultVal;

        ColumnDef(String name, String type) { this.name = name; this.type = type; }

        public ColumnDef primaryKey()           { isPk = true; return this; }
        public ColumnDef autoIncrement()        { isAutoInc = true; return this; }
        public ColumnDef nullable()             { isNotNull = false; return this; }
        public ColumnDef notNull()              { isNotNull = true; return this; }
        public ColumnDef unique()               { isUnique = true; return this; }
        public ColumnDef defaultValue(Object v) {
            defaultVal = (v instanceof String s) ? "'"+s+"'" : String.valueOf(v);
            return this;
        }

        String build(DatabaseDriver driver) {
            StringBuilder sb = new StringBuilder(name).append(" ").append(type);
            if (isPk)                   sb.append(" PRIMARY KEY");
            if (isAutoInc) {
                // SQLite uses AUTOINCREMENT, MySQL uses AUTO_INCREMENT,
                // PostgreSQL uses SERIAL type (or GENERATED ALWAYS AS IDENTITY)
                if (driver == DatabaseDriver.MYSQL) {
                    sb.append(" AUTO_INCREMENT");
                } else {
                    sb.append(" AUTOINCREMENT");
                }
            }
            if (isNotNull && !isPk)     sb.append(" NOT NULL");
            if (isUnique)               sb.append(" UNIQUE");
            if (defaultVal != null)     sb.append(" DEFAULT ").append(defaultVal);
            return sb.toString();
        }
    }
}
