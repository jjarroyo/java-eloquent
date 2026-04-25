package com.eloquent.model;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.connection.DB;
import com.eloquent.exceptions.EloquentException;
import com.eloquent.pagination.Paginator;

import java.lang.reflect.*;
import java.sql.*;
import java.time.*;
import java.util.*;

/**
 * Base class for all Eloquent models.
 *
 * @param <T> the concrete model type (e.g. class User extends Model&lt;User&gt;)
 */
@SuppressWarnings({"unchecked", "unused"})
public abstract class Model<T extends Model<T>> {

    // ── Internal state ───────────────────────────────────────────────────────

    /** Tracks whether this instance already exists in the DB (for save()). */
    private boolean persisted = false;

    /** Cache for loaded relationships. */
    private transient Map<String, Object> relations = new LinkedHashMap<>();

    /** Snapshot of field values when loaded from DB (for isDirty tracking). */
    private transient Map<String, Object> original = new LinkedHashMap<>();

    /** Stores counts from withCount() subqueries. */
    private transient Map<String, Long> counts = new LinkedHashMap<>();

    // ═══════════════════════════════════════════════════════════════════════
    // METADATA HELPERS
    // ═══════════════════════════════════════════════════════════════════════

    /** Resolve table name: @Table annotation or pluralized class name. */
    public static <M extends Model<M>> String resolveTable(Class<M> clazz) {
        Table annotation = clazz.getAnnotation(Table.class);
        if (annotation != null) return annotation.value();
        String name = clazz.getSimpleName();
        String snake = camelToSnake(name);
        return snake.endsWith("s") ? snake : snake + "s";
    }

    /** Find the field annotated with @PrimaryKey, or default to "id". */
    public static <M extends Model<M>> Field resolvePkField(Class<M> clazz) {
        for (Field f : getAllFields(clazz)) {
            if (f.isAnnotationPresent(PrimaryKey.class)) return f;
        }
        for (Field f : getAllFields(clazz)) {
            if (f.getName().equals("id")) return f;
        }
        return null;
    }

    /** Resolve DB column name for a field: @Column annotation or field name. */
    public static String resolveColumn(Field field) {
        Column col = field.getAnnotation(Column.class);
        return (col != null) ? col.value() : camelToSnake(field.getName());
    }

    /** Get all non-static, non-transient, non-hidden fields (including superclass). */
    public static List<Field> getMappableFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        for (Field f : getAllFields(clazz)) {
            int mod = f.getModifiers();
            if (Modifier.isStatic(mod) || Modifier.isTransient(mod)) continue;
            if (f.isAnnotationPresent(Hidden.class)) continue;
            if (f.getName().equals("persisted")) continue;
            fields.add(f);
        }
        return fields;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // STATIC QUERY API
    // ═══════════════════════════════════════════════════════════════════════

    public static <M extends Model<M>> QueryBuilder<M> buildQuery(Class<M> clazz) {
        return query(clazz);
    }

    public static <M extends Model<M>> QueryBuilder<M> buildQueryWithoutScope(Class<M> clazz) {
        String table = resolveTable(clazz);
        return new QueryBuilder<>(clazz, table, rs -> mapRow(rs, clazz));
    }

    protected static <M extends Model<M>> QueryBuilder<M> query(Class<M> clazz) {
        String table = resolveTable(clazz);
        QueryBuilder<M> qb = new QueryBuilder<>(clazz, table, rs -> mapRow(rs, clazz));
        if (com.eloquent.traits.SoftDeletes.class.isAssignableFrom(clazz)) {
            qb.whereNull("deleted_at");
        }
        return qb;
    }

    protected static <M extends Model<M>> QueryBuilder<M> where(
            Class<M> clazz, String column, Object value) {
        return query(clazz).where(column, value);
    }

    protected static <M extends Model<M>> QueryBuilder<M> where(
            Class<M> clazz, String column, String op, Object value) {
        return query(clazz).where(column, op, value);
    }

    protected static <M extends Model<M>> List<M> all(Class<M> clazz) {
        return query(clazz).get();
    }

    protected static <M extends Model<M>> M find(Class<M> clazz, Object id) {
        Field pk = resolvePkField(clazz);
        String col = (pk != null && pk.isAnnotationPresent(PrimaryKey.class))
            ? pk.getAnnotation(PrimaryKey.class).value() : "id";
        return query(clazz).where(col, id).first();
    }

    protected static <M extends Model<M>> M findOrFail(Class<M> clazz, Object id) {
        M result = find(clazz, id);
        if (result == null)
            throw new EloquentException(clazz.getSimpleName() + " with id=" + id + " not found.");
        return result;
    }

    protected static <M extends Model<M>> M first(Class<M> clazz) {
        return query(clazz).first();
    }

    protected static <M extends Model<M>> M last(Class<M> clazz) {
        return query(clazz).last();
    }

    protected static <M extends Model<M>> long count(Class<M> clazz) {
        return query(clazz).count();
    }

    protected static <M extends Model<M>> Paginator<M> paginate(
            Class<M> clazz, int page, int perPage) {
        return query(clazz).paginate(page, perPage);
    }

    protected static <M extends Model<M>> List<M> raw(Class<M> clazz,
                                                        String sql, Object... params) {
        List<Object> p = Arrays.asList(params);
        return new QueryBuilder<>(clazz, resolveTable(clazz), rs -> mapRow(rs, clazz))
            .executeSelect(sql, p);
    }

    protected static int rawExec(String sql, Object... params) {
        try (PreparedStatement ps = DB.connection().prepareStatement(sql)) {
            QueryBuilder.bindParams(ps, Arrays.asList(params));
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new EloquentException("rawExec failed: " + e.getMessage(), e);
        }
    }

    protected static <M extends Model<M>> boolean destroy(Class<M> clazz, Object id) {
        String table = resolveTable(clazz);
        Field  pk    = resolvePkField(clazz);
        String col   = (pk != null && pk.isAnnotationPresent(PrimaryKey.class))
            ? pk.getAnnotation(PrimaryKey.class).value() : "id";
        int affected = rawExec("DELETE FROM " + table + " WHERE " + col + " = ?", id);
        return affected > 0;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // STATIC FACTORY METHODS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Create a new model instance from a Map and save it to the DB.
     * Example: User.create(Map.of("name", "Ana", "email", "ana@mail.com"))
     */
    protected static <M extends Model<M>> M create(Class<M> clazz, Map<String, Object> attributes) {
        try {
            M instance = clazz.getDeclaredConstructor().newInstance();
            for (var entry : attributes.entrySet()) {
                setFieldByColumn(clazz, instance, entry.getKey(), entry.getValue());
            }
            instance.save();
            return instance;
        } catch (EloquentException e) {
            throw e;
        } catch (Exception e) {
            throw new EloquentException("create() failed: " + e.getMessage(), e);
        }
    }

    /**
     * Find the first model matching search criteria, or create it.
     */
    protected static <M extends Model<M>> M firstOrCreate(Class<M> clazz,
                                                            Map<String, Object> search,
                                                            Map<String, Object> additional) {
        QueryBuilder<M> qb = query(clazz);
        for (var entry : search.entrySet()) {
            qb.where(entry.getKey(), entry.getValue());
        }
        M existing = qb.first();
        if (existing != null) return existing;

        Map<String, Object> all = new LinkedHashMap<>(search);
        if (additional != null) all.putAll(additional);
        return create(clazz, all);
    }

    protected static <M extends Model<M>> M firstOrCreate(Class<M> clazz,
                                                            Map<String, Object> search) {
        return firstOrCreate(clazz, search, null);
    }

    /**
     * Find the first model matching search criteria and update it, or create a new one.
     */
    protected static <M extends Model<M>> M updateOrCreate(Class<M> clazz,
                                                             Map<String, Object> search,
                                                             Map<String, Object> values) {
        QueryBuilder<M> qb = query(clazz);
        for (var entry : search.entrySet()) {
            qb.where(entry.getKey(), entry.getValue());
        }
        M existing = qb.first();

        if (existing != null) {
            for (var entry : values.entrySet()) {
                setFieldByColumn(clazz, existing, entry.getKey(), entry.getValue());
            }
            existing.save();
            return existing;
        }

        Map<String, Object> all = new LinkedHashMap<>(search);
        all.putAll(values);
        return create(clazz, all);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // STATIC BULK METHODS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Insert multiple rows at once using a single INSERT statement.
     * Much faster than calling create() in a loop.
     *
     * Example: User.insertMany(User.class, List.of(
     *              Map.of("name", "Ana", "email", "ana@mail.com"),
     *              Map.of("name", "Bob", "email", "bob@mail.com")
     *          ));
     *
     * @param clazz  the model class
     * @param rows   list of column→value maps
     * @return number of inserted rows
     */
    protected static <M extends Model<M>> int insertMany(Class<M> clazz, List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) return 0;

        String table = resolveTable(clazz);

        // Use column names from the first row
        List<String> columns = new ArrayList<>(rows.get(0).keySet());
        String colStr = String.join(", ", columns);
        String singleRow = "(" + String.join(", ", Collections.nCopies(columns.size(), "?")) + ")";
        String allRows = String.join(", ", Collections.nCopies(rows.size(), singleRow));

        String sql = "INSERT INTO " + table + " (" + colStr + ") VALUES " + allRows;

        List<Object> bindings = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            for (String col : columns) {
                bindings.add(row.get(col));
            }
        }

        try (PreparedStatement ps = DB.connection().prepareStatement(sql)) {
            QueryBuilder.bindParams(ps, bindings);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new EloquentException("insertMany failed: " + e.getMessage(), e);
        }
    }

    /**
     * Truncate (empty) the table.
     *
     * Example: User.truncate(User.class);
     */
    protected static <M extends Model<M>> void truncate(Class<M> clazz) {
        query(clazz).truncate();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // INSTANCE API — QUERYING (No more static boilerplate!)
    // ═══════════════════════════════════════════════════════════════════════

    /** Get all records of this model type. Usage: new User().all() */
    public List<T> all() {
        return (List<T>) all(getClass());
    }

    /** Find a record by ID. Usage: new User().find(1) */
    public T find(Object id) {
        return (T) find(getClass(), id);
    }

    /** Find by ID or throw exception. Usage: new User().findOrFail(1) */
    public T findOrFail(Object id) {
        return (T) findOrFail(getClass(), id);
    }

    /** Get first record. */
    public T first() {
        return (T) first(getClass());
    }

    /** Get last record. */
    public T last() {
        return (T) last(getClass());
    }

    /** Count records. */
    public long count() {
        return count(getClass());
    }

    /** Start a query builder. Usage: new User().where("name", "Ana").get() */
    public QueryBuilder<T> where(String column, Object value) {
        return (QueryBuilder<T>) where(getClass(), column, value);
    }

    /** Start a query builder with operator. */
    public QueryBuilder<T> where(String column, String op, Object value) {
        return (QueryBuilder<T>) where(getClass(), column, op, value);
    }

    /** Get a fresh QueryBuilder instances. */
    public QueryBuilder<T> query() {
        return (QueryBuilder<T>) query(getClass());
    }

    /** Paginate results. */
    public Paginator<T> paginate(int page, int perPage) {
        return (Paginator<T>) paginate(getClass(), page, perPage);
    }

    /** Create from map and save. */
    public T create(Map<String, Object> attrs) {
        return (T) create(getClass(), attrs);
    }

    /** Find matching or create. */
    public T firstOrCreate(Map<String, Object> search, Map<String, Object> additional) {
        return (T) firstOrCreate(getClass(), search, additional);
    }

    /** Find matching and update or create. */
    public T updateOrCreate(Map<String, Object> search, Map<String, Object> values) {
        return (T) updateOrCreate(getClass(), search, values);
    }

    /** Insert many rows. */
    public int insertMany(List<Map<String, Object>> rows) {
        return insertMany(getClass(), rows);
    }

    /** Run raw SQL mapping to this model. */
    public List<T> raw(String sql, Object... params) {
        return (List<T>) raw(getClass(), sql, params);
    }

    /** Truncate the table. */
    public void truncate() {
        truncate(getClass());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // INSTANCE API — PERSISTENCE
    // ═══════════════════════════════════════════════════════════════════════

    /** INSERT or UPDATE depending on whether this instance already has a PK value. */
    public void save() {
        Class<T> clazz = (Class<T>) getClass();
        String   table = resolveTable(clazz);
        Field    pkField = resolvePkField(clazz);

        List<Field>  fields  = getMappableFields(clazz);
        List<String> columns = new ArrayList<>();
        List<Object> values  = new ArrayList<>();

        Object pkValue = null;
        String pkCol   = "id";

        if (pkField != null) {
            pkField.setAccessible(true);
            pkCol = pkField.isAnnotationPresent(PrimaryKey.class)
                ? pkField.getAnnotation(PrimaryKey.class).value() : "id";
            try { pkValue = pkField.get(this); } catch (IllegalAccessException ignored) {}
        }

        boolean isInsert = !persisted && (pkValue == null
            || (pkValue instanceof Number n && n.longValue() == 0));

        // ── Fire lifecycle events ────────────────────────────────────────
        onSaving();
        if (isInsert) {
            onCreating();
        } else {
            onUpdating();
        }

        for (Field f : fields) {
            if (f.equals(pkField) && isInsert
                && pkField.isAnnotationPresent(PrimaryKey.class)
                && pkField.getAnnotation(PrimaryKey.class).autoIncrement()) {
                continue;
            }
            f.setAccessible(true);
            try {
                columns.add(resolveColumn(f));
                values.add(f.get(this));
            } catch (IllegalAccessException ignored) {}
        }

        try {
            if (isInsert) {
                String placeholders = String.join(", ",
                    Collections.nCopies(columns.size(), "?"));
                String sql = "INSERT INTO " + table
                    + " (" + String.join(", ", columns) + ")"
                    + " VALUES (" + placeholders + ")";

                try (PreparedStatement ps = DB.connection().prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    QueryBuilder.bindParams(ps, values);
                    ps.executeUpdate();

                    if (pkField != null) {
                        ResultSet keys = ps.getGeneratedKeys();
                        if (keys.next()) {
                            pkField.setAccessible(true);
                            try { setFieldValue(pkField, this, keys.getObject(1)); }
                            catch (IllegalAccessException ignored) {}
                        }
                    }
                }
                persisted = true;
                onCreated();
            } else {
                String setClause = String.join(", ",
                    columns.stream().map(c -> c + " = ?").toList());
                String sql = "UPDATE " + table + " SET " + setClause
                    + " WHERE " + pkCol + " = ?";

                values.add(pkValue);
                try (PreparedStatement ps = DB.connection().prepareStatement(sql)) {
                    QueryBuilder.bindParams(ps, values);
                    ps.executeUpdate();
                }
                onUpdated();
            }
            // Snapshot after save so isDirty() resets
            snapshotOriginal();

            onSaved();

        } catch (SQLException e) {
            throw new EloquentException("save() failed: " + e.getMessage(), e);
        }
    }

    /** Delete this instance from the DB. */
    public boolean delete() {
        Class<T> clazz   = (Class<T>) getClass();
        String   table   = resolveTable(clazz);
        Field    pkField = resolvePkField(clazz);
        if (pkField == null)
            throw new EloquentException("Cannot delete: no primary key defined on " + clazz.getSimpleName());

        pkField.setAccessible(true);
        Object pkValue;
        try { pkValue = pkField.get(this); }
        catch (IllegalAccessException e) { throw new EloquentException("delete() failed", e); }

        String pkCol = pkField.isAnnotationPresent(PrimaryKey.class)
            ? pkField.getAnnotation(PrimaryKey.class).value() : "id";

        onDeleting();

        int affected = rawExec("DELETE FROM " + table + " WHERE " + pkCol + " = ?", pkValue);
        persisted = false;

        onDeleted();

        return affected > 0;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MODEL LIFECYCLE EVENTS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Override these methods in your model to hook into lifecycle events.
     *
     * <pre>
     * public class User extends EloquentModel&lt;User&gt; {
     *     {@literal @}Override
     *     protected void onCreating() {
     *         this.slug = slugify(this.name);
     *     }
     *
     *     {@literal @}Override
     *     protected void onDeleting() {
     *         System.out.println("About to delete user: " + this.id);
     *     }
     * }
     * </pre>
     */
    protected void onCreating()  {}
    protected void onCreated()   {}
    protected void onUpdating()  {}
    protected void onUpdated()   {}
    protected void onSaving()    {}
    protected void onSaved()     {}
    protected void onDeleting()  {}
    protected void onDeleted()   {}

    // ═══════════════════════════════════════════════════════════════════════
    // INSTANCE API — DATA ACCESS
    // ═══════════════════════════════════════════════════════════════════════

    /** Serialize this model's fields into a Map. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Field f : getMappableFields(getClass())) {
            f.setAccessible(true);
            try { map.put(resolveColumn(f), f.get(this)); }
            catch (IllegalAccessException ignored) {}
        }
        return map;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + toMap();
    }

    /**
     * Mass-assign field values from a Map.
     * Keys are DB column names.
     *
     * Example: user.fill(Map.of("name", "Ana", "age", 26));
     *
     * @return this instance (for chaining)
     */
    @SuppressWarnings("rawtypes")
    public T fill(Map<String, Object> attributes) {
        Class clazz = getClass();
        for (var entry : attributes.entrySet()) {
            setFieldByColumn(clazz, this, entry.getKey(), entry.getValue());
        }
        return (T) this;
    }

    /**
     * Return a fresh instance of this model from the DB.
     * Does NOT modify the current instance.
     */
    public T fresh() {
        return find((Class<T>) getClass(), getPkValue());
    }

    /**
     * Reload this instance's fields from the DB.
     * Resets dirty state.
     */
    public void refresh() {
        T freshInstance = fresh();
        if (freshInstance == null) return;
        for (Field f : getMappableFields(getClass())) {
            f.setAccessible(true);
            try { f.set(this, f.get(freshInstance)); }
            catch (IllegalAccessException ignored) {}
        }
        snapshotOriginal();
    }

    /**
     * Clone this model without the primary key.
     * The clone is NOT persisted — call save() on it.
     */
    public T replicate() {
        try {
            Class<T> clazz = (Class<T>) getClass();
            T clone = clazz.getDeclaredConstructor().newInstance();
            Field pk = resolvePkField(clazz);
            for (Field f : getMappableFields(clazz)) {
                f.setAccessible(true);
                if (f.equals(pk)) continue; // skip PK
                f.set(clone, f.get(this));
            }
            return clone;
        } catch (Exception e) {
            throw new EloquentException("replicate() failed: " + e.getMessage(), e);
        }
    }

    /**
     * Atomically increment a numeric column in the DB.
     *
     * Example: user.increment("views");
     *          user.increment("balance", 50.0);
     */
    public void increment(String column) { increment(column, 1); }

    public void increment(String column, Number amount) {
        Class<T> clazz = (Class<T>) getClass();
        String table = resolveTable(clazz);
        String pkCol = resolvePkCol();
        Object pkValue = getPkValue();

        rawExec("UPDATE " + table + " SET " + column + " = " + column + " + ? WHERE " + pkCol + " = ?",
                amount, pkValue);

        // Update the local field
        updateLocalNumericField(column, amount, true);
    }

    /**
     * Atomically decrement a numeric column in the DB.
     *
     * Example: user.decrement("credits");
     *          user.decrement("balance", 25.0);
     */
    public void decrement(String column) { decrement(column, 1); }

    public void decrement(String column, Number amount) {
        Class<T> clazz = (Class<T>) getClass();
        String table = resolveTable(clazz);
        String pkCol = resolvePkCol();
        Object pkValue = getPkValue();

        rawExec("UPDATE " + table + " SET " + column + " = " + column + " - ? WHERE " + pkCol + " = ?",
                amount, pkValue);

        // Update the local field
        updateLocalNumericField(column, amount, false);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // DIRTY TRACKING
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Check if any field has been modified since the model was loaded or last saved.
     */
    public boolean isDirty() {
        if (original.isEmpty()) return false;
        Map<String, Object> current = toMap();
        return !current.equals(original);
    }

    /**
     * Check if a specific column has been modified.
     */
    public boolean isDirty(String column) {
        Object currentVal = getFieldValueByColumn(column);
        Object originalVal = original.get(column);
        return !Objects.equals(currentVal, originalVal);
    }

    /**
     * Check if the model is clean (no modifications since load/save).
     */
    public boolean isClean() {
        return !isDirty();
    }

    /**
     * Check if a specific column is clean.
     */
    public boolean isClean(String column) {
        return !isDirty(column);
    }

    /**
     * Get the original field values as loaded from the DB.
     */
    public Map<String, Object> getOriginal() {
        return Collections.unmodifiableMap(original);
    }

    /**
     * Get the original value of a specific column.
     */
    public Object getOriginal(String column) {
        return original.get(column);
    }

    /**
     * Get a Map of only the columns that have been changed.
     */
    public Map<String, Object> getDirty() {
        Map<String, Object> dirty = new LinkedHashMap<>();
        Map<String, Object> current = toMap();
        for (var entry : current.entrySet()) {
            Object orig = original.get(entry.getKey());
            if (!Objects.equals(entry.getValue(), orig)) {
                dirty.put(entry.getKey(), entry.getValue());
            }
        }
        return dirty;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // WITH COUNT — ACCESS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Get the count for a related table, loaded via withCount().
     *
     * Example:
     * <pre>
     *   List&lt;User&gt; users = User.query().withCount("posts", "user_id").get();
     *   for (User u : users) {
     *       System.out.println(u.name + " has " + u.getCount("posts") + " posts");
     *   }
     * </pre>
     *
     * @param relation the relation/table name (without "_count" suffix)
     * @return the count, or 0 if not loaded
     */
    public long getCount(String relation) {
        if (counts == null) return 0;
        return counts.getOrDefault(relation, 0L);
    }

    /**
     * Get all loaded counts.
     */
    public Map<String, Long> getCounts() {
        return counts == null ? Map.of() : Collections.unmodifiableMap(counts);
    }

    /** Used internally by mapRow to store withCount results. */
    void setCount(String relation, long count) {
        if (counts == null) counts = new LinkedHashMap<>();
        counts.put(relation, count);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // RELATIONSHIPS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * One-to-One. FK is on the RELATED table.
     * Example: User.hasOne(Profile.class, "user_id")
     */
    protected <R extends Model<R>> R hasOne(Class<R> relatedClass, String foreignKey) {
        Object pkValue = getPkValue();
        return query(relatedClass).where(foreignKey, pkValue).first();
    }

    /** hasOne with auto-inferred FK: User → "user_id" */
    protected <R extends Model<R>> R hasOne(Class<R> relatedClass) {
        return hasOne(relatedClass, inferForeignKey());
    }

    /**
     * One-to-Many. FK is on the RELATED table.
     * Example: User.hasMany(Post.class, "user_id")
     */
    protected <R extends Model<R>> List<R> hasMany(Class<R> relatedClass, String foreignKey) {
        Object pkValue = getPkValue();
        return query(relatedClass).where(foreignKey, pkValue).get();
    }

    /** hasMany with auto-inferred FK */
    protected <R extends Model<R>> List<R> hasMany(Class<R> relatedClass) {
        return hasMany(relatedClass, inferForeignKey());
    }

    /**
     * Inverse. FK is on THIS table.
     * Example: Post.belongsTo(User.class, "user_id")
     */
    protected <R extends Model<R>> R belongsTo(Class<R> relatedClass, String foreignKey) {
        Object fkValue = getFieldValueByColumn(foreignKey);
        if (fkValue == null) return null;
        return find(relatedClass, fkValue);
    }

    /** belongsTo with auto-inferred FK */
    protected <R extends Model<R>> R belongsTo(Class<R> relatedClass) {
        String fk = camelToSnake(relatedClass.getSimpleName()) + "_id";
        return belongsTo(relatedClass, fk);
    }

    /**
     * Many-to-Many through a pivot table.
     */
    protected <R extends Model<R>> List<R> belongsToMany(
            Class<R> relatedClass, String pivotTable,
            String foreignPivotKey, String relatedPivotKey) {
        Object pkValue = getPkValue();
        String relatedTable = resolveTable(relatedClass);
        Field  relatedPk    = resolvePkField(relatedClass);
        String relatedPkCol = (relatedPk != null && relatedPk.isAnnotationPresent(PrimaryKey.class))
            ? relatedPk.getAnnotation(PrimaryKey.class).value() : "id";

        return query(relatedClass)
            .join(pivotTable,
                  relatedTable + "." + relatedPkCol, "=",
                  pivotTable + "." + relatedPivotKey)
            .where(pivotTable + "." + foreignPivotKey, pkValue)
            .get();
    }

    /**
     * Has-Many-Through: access distant relations through an intermediate model.
     *
     * Example: A Country has many Posts THROUGH Users.
     * <pre>
     *   public List&lt;Post&gt; posts() {
     *       return hasManyThrough(Post.class, User.class,
     *           "country_id",  // FK on intermediate table (users) pointing to this model
     *           "user_id"      // FK on final table (posts) pointing to intermediate model
     *       );
     *   }
     * </pre>
     *
     * @param finalClass         the distant model class
     * @param intermediateClass  the intermediate model class
     * @param firstKey           FK on intermediate table pointing to this model's PK
     * @param secondKey          FK on final table pointing to intermediate model's PK
     */
    protected <R extends Model<R>, I extends Model<I>> List<R> hasManyThrough(
            Class<R> finalClass, Class<I> intermediateClass,
            String firstKey, String secondKey) {
        Object pkValue = getPkValue();
        String finalTable        = resolveTable(finalClass);
        String intermediateTable = resolveTable(intermediateClass);

        Field  interPk    = resolvePkField(intermediateClass);
        String interPkCol = (interPk != null && interPk.isAnnotationPresent(PrimaryKey.class))
            ? interPk.getAnnotation(PrimaryKey.class).value() : "id";

        return query(finalClass)
            .join(intermediateTable,
                  finalTable + "." + secondKey, "=",
                  intermediateTable + "." + interPkCol)
            .where(intermediateTable + "." + firstKey, pkValue)
            .get();
    }

    /**
     * Has-One-Through: access a single distant relation through an intermediate model.
     */
    protected <R extends Model<R>, I extends Model<I>> R hasOneThrough(
            Class<R> finalClass, Class<I> intermediateClass,
            String firstKey, String secondKey) {
        List<R> results = hasManyThrough(finalClass, intermediateClass, firstKey, secondKey);
        return results.isEmpty() ? null : results.get(0);
    }

    // ── Relation cache ───────────────────────────────────────────────────────

    public void setRelation(String name, Object value) {
        if (relations == null) relations = new LinkedHashMap<>();
        relations.put(name, value);
    }

    public <R> R getRelation(String name) {
        if (relations == null) return null;
        return (R) relations.get(name);
    }

    public boolean relationLoaded(String name) {
        return relations != null && relations.containsKey(name);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // SERIALIZATION
    // ═══════════════════════════════════════════════════════════════════════

    /** Serialize this model to a JSON string (respects @Hidden). */
    public String toJson() {
        return mapToJson(toMap());
    }

    private static String mapToJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (var entry : map.entrySet()) {
            if (!first) sb.append(", ");
            first = false;
            sb.append("\"").append(escapeJson(entry.getKey())).append("\": ");
            sb.append(valueToJson(entry.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }

    private static String valueToJson(Object val) {
        if (val == null)           return "null";
        if (val instanceof Number)  return val.toString();
        if (val instanceof Boolean) return val.toString();
        if (val instanceof List<?> list) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(valueToJson(list.get(i)));
            }
            sb.append("]");
            return sb.toString();
        }
        if (val instanceof Map<?,?> m) {
            Map<String, Object> typed = new LinkedHashMap<>();
            m.forEach((k, v) -> typed.put(String.valueOf(k), v));
            return mapToJson(typed);
        }
        if (val instanceof Model<?> model) {
            return model.toJson();
        }
        return "\"" + escapeJson(val.toString()) + "\"";
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ROW MAPPER
    // ═══════════════════════════════════════════════════════════════════════

    public static <M extends Model<M>> M mapRow(ResultSet rs, Class<M> clazz) {
        try {
            M instance = clazz.getDeclaredConstructor().newInstance();
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= cols; i++) {
                row.put(meta.getColumnLabel(i).toLowerCase(), rs.getObject(i));
            }

            for (Field f : getMappableFields(clazz)) {
                f.setAccessible(true);
                String col = resolveColumn(f).toLowerCase();
                if (row.containsKey(col)) {
                    setFieldValue(f, instance, row.get(col));
                }
            }

            // ── Capture *_count columns from withCount() ─────────────────
            for (var entry : row.entrySet()) {
                String key = entry.getKey();
                if (key.endsWith("_count") && entry.getValue() instanceof Number n) {
                    String relation = key.substring(0, key.length() - 6); // strip "_count"
                    instance.setCount(relation, n.longValue());
                }
            }

            // Mark as persisted and snapshot original values
            Field persistedField = Model.class.getDeclaredField("persisted");
            persistedField.setAccessible(true);
            persistedField.set(instance, true);

            instance.snapshotOriginal();

            return instance;
        } catch (Exception e) {
            throw new EloquentException("Row mapping failed for "
                + clazz.getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // UTILITIES
    // ═══════════════════════════════════════════════════════════════════════

    private static void setFieldValue(Field f, Object target, Object value) throws IllegalAccessException {
        if (value == null) { f.set(target, null); return; }
        Class<?> type = f.getType();

        if (type == int.class || type == Integer.class)
            f.set(target, ((Number) value).intValue());
        else if (type == long.class || type == Long.class)
            f.set(target, ((Number) value).longValue());
        else if (type == double.class || type == Double.class)
            f.set(target, ((Number) value).doubleValue());
        else if (type == float.class || type == Float.class)
            f.set(target, ((Number) value).floatValue());
        else if (type == boolean.class || type == Boolean.class)
            f.set(target, value instanceof Boolean b ? b : ((Number) value).intValue() != 0);
        else if (type == LocalDate.class) {
            if (value instanceof java.sql.Date d) f.set(target, d.toLocalDate());
            else if (value instanceof String s && !s.isEmpty()) f.set(target, LocalDate.parse(s.split(" ")[0]));
            else if (value instanceof Long l) f.set(target, new Timestamp(l).toLocalDateTime().toLocalDate());
            else f.set(target, value);
        }
        else if (type == LocalDateTime.class) {
            if (value instanceof Timestamp ts) f.set(target, ts.toLocalDateTime());
            else if (value instanceof String s && !s.isEmpty()) f.set(target, LocalDateTime.parse(s.replace(" ", "T")));
            else if (value instanceof Long l) f.set(target, new java.sql.Timestamp(l).toLocalDateTime());
            else f.set(target, value);
        }
        else if (type == String.class)
            f.set(target, value.toString());
        else
            f.set(target, value);
    }

    static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }
        return fields;
    }

    static String camelToSnake(String name) {
        return name.replaceAll("([A-Z])", "_$1")
                   .toLowerCase()
                   .replaceAll("^_", "");
    }

    // ── Dirty tracking helpers ───────────────────────────────────────────────

    /** Take a snapshot of the current field values into `original`. */
    void snapshotOriginal() {
        if (original == null) original = new LinkedHashMap<>();
        original.clear();
        for (Field f : getMappableFields(getClass())) {
            f.setAccessible(true);
            try { original.put(resolveColumn(f), f.get(this)); }
            catch (IllegalAccessException ignored) {}
        }
    }

    // ── Relationship helpers ─────────────────────────────────────────────────

    private Object getPkValue() {
        Class<T> clazz = (Class<T>) getClass();
        Field pk = resolvePkField(clazz);
        if (pk == null)
            throw new EloquentException("No primary key found on " + clazz.getSimpleName());
        pk.setAccessible(true);
        try { return pk.get(this); }
        catch (IllegalAccessException e) { throw new EloquentException("Cannot access PK field", e); }
    }

    /** Resolve PK column name for this instance. */
    private String resolvePkCol() {
        Class<T> clazz = (Class<T>) getClass();
        Field pk = resolvePkField(clazz);
        return (pk != null && pk.isAnnotationPresent(PrimaryKey.class))
            ? pk.getAnnotation(PrimaryKey.class).value() : "id";
    }

    /** Infer FK column name from this model's class: User → "user_id" */
    private String inferForeignKey() {
        return camelToSnake(getClass().getSimpleName()) + "_id";
    }

    /** Get a field's value by its DB column name on this instance. */
    private Object getFieldValueByColumn(String column) {
        for (Field f : getAllFields(getClass())) {
            int mod = f.getModifiers();
            if (Modifier.isStatic(mod) || Modifier.isTransient(mod)) continue;
            if (resolveColumn(f).equals(column)) {
                f.setAccessible(true);
                try { return f.get(this); }
                catch (IllegalAccessException e) { break; }
            }
        }
        return null;
    }

    /** Set a field's value on an instance by its DB column name. */
    private static <M> void setFieldByColumn(Class<M> clazz, M instance,
                                              String column, Object value) {
        for (Field f : getAllFields(clazz)) {
            int mod = f.getModifiers();
            if (Modifier.isStatic(mod) || Modifier.isTransient(mod)) continue;
            if (resolveColumn(f).equals(column)) {
                f.setAccessible(true);
                try { setFieldValue(f, instance, value); }
                catch (IllegalAccessException e) {
                    throw new EloquentException("Cannot set field for column: " + column, e);
                }
                return;
            }
        }
    }

    /** Update a local numeric field after increment/decrement. */
    private void updateLocalNumericField(String column, Number amount, boolean add) {
        for (Field f : getAllFields(getClass())) {
            int mod = f.getModifiers();
            if (Modifier.isStatic(mod) || Modifier.isTransient(mod)) continue;
            if (resolveColumn(f).equals(column)) {
                f.setAccessible(true);
                try {
                    Object current = f.get(this);
                    if (current == null) return;
                    if (current instanceof Integer i)
                        f.set(this, add ? i + amount.intValue() : i - amount.intValue());
                    else if (current instanceof Long l)
                        f.set(this, add ? l + amount.longValue() : l - amount.longValue());
                    else if (current instanceof Double d)
                        f.set(this, add ? d + amount.doubleValue() : d - amount.doubleValue());
                    else if (current instanceof Float fl)
                        f.set(this, add ? fl + amount.floatValue() : fl - amount.floatValue());
                } catch (IllegalAccessException ignored) {}
                break;
            }
        }
    }
}
