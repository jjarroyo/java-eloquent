package com.eloquent.builder;

import com.eloquent.annotations.PrimaryKey;
import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseDriver;
import com.eloquent.exceptions.EloquentException;
import com.eloquent.pagination.Paginator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Fluent SQL query builder.
 * Obtained via Model.where(), Model.query(), etc.
 *
 * @param <T> the model type
 */
public class QueryBuilder<T> {

    // ── State ───────────────────────────────────────────────────────────────

    private final Class<T>      modelClass;
    private final String        tableName;
    private final Function<ResultSet, T> mapper;

    private final List<String>  wheres     = new ArrayList<>();
    private final List<Object>  bindings   = new ArrayList<>();
    private final List<String>  orderClauses = new ArrayList<>();
    private final List<String>  joins      = new ArrayList<>();
    private final List<String>  groupByCols = new ArrayList<>();
    private final List<String>  havings    = new ArrayList<>();
    private final List<Object>  havingBindings = new ArrayList<>();
    private       Integer       limitVal   = null;
    private       Integer       offsetVal  = null;
    private       String        selectCols = "*";
    private       boolean       distinctFlag = false;
    private final List<String>  eagerLoad  = new ArrayList<>();
    private final List<String>  extraSelects = new ArrayList<>();

    // ── Constructor ─────────────────────────────────────────────────────────

    public QueryBuilder(Class<T> modelClass, String tableName,
                        Function<ResultSet, T> mapper) {
        this.modelClass = modelClass;
        this.tableName  = tableName;
        this.mapper     = mapper;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // WHERE CLAUSES
    // ═════════════════════════════════════════════════════════════════════════

    /** where("column", value)  →  column = ? */
    public QueryBuilder<T> where(String column, Object value) {
        return where(column, "=", value);
    }

    /** where("column", ">", value)  →  column > ? */
    public QueryBuilder<T> where(String column, String operator, Object value) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " " + operator + " ?");
        bindings.add(value);
        return this;
    }

    /** orWhere("column", value) */
    public QueryBuilder<T> orWhere(String column, Object value) {
        return orWhere(column, "=", value);
    }

    public QueryBuilder<T> orWhere(String column, String operator, Object value) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " " + operator + " ?");
        bindings.add(value);
        return this;
    }

    /** whereNull("column") */
    public QueryBuilder<T> whereNull(String column) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " IS NULL");
        return this;
    }

    /** whereNotNull("column") */
    public QueryBuilder<T> whereNotNull(String column) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " IS NOT NULL");
        return this;
    }

    /** whereIn("column", list) */
    public QueryBuilder<T> whereIn(String column, List<?> values) {
        if (values == null || values.isEmpty()) {
            wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + "1=0"); // nothing matches
            return this;
        }
        String placeholders = String.join(", ", Collections.nCopies(values.size(), "?"));
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " IN (" + placeholders + ")");
        bindings.addAll(values);
        return this;
    }

    /** whereNotIn("column", list) */
    public QueryBuilder<T> whereNotIn(String column, List<?> values) {
        if (values == null || values.isEmpty()) {
            return this; // no restriction needed
        }
        String placeholders = String.join(", ", Collections.nCopies(values.size(), "?"));
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " NOT IN (" + placeholders + ")");
        bindings.addAll(values);
        return this;
    }

    /** whereBetween("column", min, max) */
    public QueryBuilder<T> whereBetween(String column, Object min, Object max) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " BETWEEN ? AND ?");
        bindings.add(min);
        bindings.add(max);
        return this;
    }

    /** whereNotBetween("column", min, max) */
    public QueryBuilder<T> whereNotBetween(String column, Object min, Object max) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " NOT BETWEEN ? AND ?");
        bindings.add(min);
        bindings.add(max);
        return this;
    }

    /** whereColumn("col1", "=", "col2") — compare two columns */
    public QueryBuilder<T> whereColumn(String col1, String operator, String col2) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + col1 + " " + operator + " " + col2);
        return this;
    }

    /** whereColumn("col1", "col2") — defaults to = */
    public QueryBuilder<T> whereColumn(String col1, String col2) {
        return whereColumn(col1, "=", col2);
    }

    /**
     * whereRaw — inject a raw SQL fragment into WHERE.
     * Example: .whereRaw("age > ? AND score > ?", 18, 80)
     */
    public QueryBuilder<T> whereRaw(String sql, Object... params) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + "(" + sql + ")");
        bindings.addAll(Arrays.asList(params));
        return this;
    }

    // ── LIKE ─────────────────────────────────────────────────────────────────

    /** whereLike("column", "%pattern%") — LIKE search */
    public QueryBuilder<T> whereLike(String column, String pattern) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " LIKE ?");
        bindings.add(pattern);
        return this;
    }

    /** whereNotLike("column", "%pattern%") */
    public QueryBuilder<T> whereNotLike(String column, String pattern) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + column + " NOT LIKE ?");
        bindings.add(pattern);
        return this;
    }

    /** orWhereLike("column", "%pattern%") */
    public QueryBuilder<T> orWhereLike(String column, String pattern) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " LIKE ?");
        bindings.add(pattern);
        return this;
    }

    /** orWhereNotLike("column", "%pattern%") */
    public QueryBuilder<T> orWhereNotLike(String column, String pattern) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " NOT LIKE ?");
        bindings.add(pattern);
        return this;
    }

    // ── OR Variants ──────────────────────────────────────────────────────────

    /** orWhereIn("column", list) */
    public QueryBuilder<T> orWhereIn(String column, List<?> values) {
        if (values == null || values.isEmpty()) {
            wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + "1=0");
            return this;
        }
        String placeholders = String.join(", ", Collections.nCopies(values.size(), "?"));
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " IN (" + placeholders + ")");
        bindings.addAll(values);
        return this;
    }

    /** orWhereNull("column") */
    public QueryBuilder<T> orWhereNull(String column) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " IS NULL");
        return this;
    }

    /** orWhereNotNull("column") */
    public QueryBuilder<T> orWhereNotNull(String column) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " IS NOT NULL");
        return this;
    }

    /** orWhereBetween("column", min, max) */
    public QueryBuilder<T> orWhereBetween(String column, Object min, Object max) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + column + " BETWEEN ? AND ?");
        bindings.add(min);
        bindings.add(max);
        return this;
    }

    // ── Grouped WHERE (parenthesized sub-conditions) ─────────────────────────

    /**
     * Group WHERE conditions inside parentheses.
     * Useful for complex logic like: WHERE active = ? AND (role = ? OR role = ?)
     *
     * Example: User.where("active", true)
     *               .whereGroup(q -> q.where("role", "admin").orWhere("role", "mod"))
     *               .get();
     * → WHERE active = ? AND (role = ? OR role = ?)
     */
    public QueryBuilder<T> whereGroup(Consumer<QueryBuilder<T>> callback) {
        QueryBuilder<T> sub = new QueryBuilder<>(modelClass, tableName, mapper);
        callback.accept(sub);
        String subWhere = sub.buildWhere();
        if (subWhere.startsWith("WHERE ")) {
            subWhere = subWhere.substring(6);
        }
        if (!subWhere.isEmpty()) {
            wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + "(" + subWhere + ")");
            bindings.addAll(sub.bindings);
        }
        return this;
    }

    /**
     * OR-grouped WHERE conditions inside parentheses.
     *
     * Example: .orWhereGroup(q -> q.where("a", 1).where("b", 2))
     * → OR (a = ? AND b = ?)
     */
    public QueryBuilder<T> orWhereGroup(Consumer<QueryBuilder<T>> callback) {
        QueryBuilder<T> sub = new QueryBuilder<>(modelClass, tableName, mapper);
        callback.accept(sub);
        String subWhere = sub.buildWhere();
        if (subWhere.startsWith("WHERE ")) {
            subWhere = subWhere.substring(6);
        }
        if (!subWhere.isEmpty()) {
            wheres.add((wheres.isEmpty() ? "WHERE " : "OR ") + "(" + subWhere + ")");
            bindings.addAll(sub.bindings);
        }
        return this;
    }

    // ── Date WHERE helpers ───────────────────────────────────────────────────

    /**
     * Filter by the DATE part of a datetime column.
     * Auto-adapts SQL to the configured database driver.
     *
     * Example: Order.query().whereDate("created_at", "2026-04-18").get();
     */
    public QueryBuilder<T> whereDate(String column, Object value) {
        String expr = wrapDateFunction("date", column);
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + expr + " = ?");
        bindings.add(value.toString());
        return this;
    }

    /**
     * Filter by the YEAR part of a datetime column.
     *
     * Example: Order.query().whereYear("created_at", 2026).get();
     */
    public QueryBuilder<T> whereYear(String column, Object value) {
        String expr = wrapDateFunction("year", column);
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + expr + " = ?");
        bindings.add(value);
        return this;
    }

    /**
     * Filter by the MONTH part of a datetime column.
     *
     * Example: Order.query().whereMonth("created_at", 4).get();
     */
    public QueryBuilder<T> whereMonth(String column, Object value) {
        String expr = wrapDateFunction("month", column);
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + expr + " = ?");
        bindings.add(value);
        return this;
    }

    /**
     * Filter by the DAY part of a datetime column.
     *
     * Example: Order.query().whereDay("created_at", 18).get();
     */
    public QueryBuilder<T> whereDay(String column, Object value) {
        String expr = wrapDateFunction("day", column);
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + expr + " = ?");
        bindings.add(value);
        return this;
    }

    // ── Subquery WHERE ───────────────────────────────────────────────────────

    /**
     * WHERE EXISTS (subquery).
     *
     * Example: User.query()
     *              .whereExists("SELECT 1 FROM orders WHERE orders.user_id = users.id")
     *              .get();
     */
    public QueryBuilder<T> whereExists(String subquery, Object... params) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + "EXISTS (" + subquery + ")");
        bindings.addAll(Arrays.asList(params));
        return this;
    }

    /**
     * WHERE NOT EXISTS (subquery).
     */
    public QueryBuilder<T> whereNotExists(String subquery, Object... params) {
        wheres.add((wheres.isEmpty() ? "WHERE " : "AND ") + "NOT EXISTS (" + subquery + ")");
        bindings.addAll(Arrays.asList(params));
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // JOINS
    // ═════════════════════════════════════════════════════════════════════════

    /** INNER JOIN table ON col1 op col2 */
    public QueryBuilder<T> join(String table, String col1, String operator, String col2) {
        joins.add("INNER JOIN " + table + " ON " + col1 + " " + operator + " " + col2);
        return this;
    }

    /** LEFT JOIN table ON col1 op col2 */
    public QueryBuilder<T> leftJoin(String table, String col1, String operator, String col2) {
        joins.add("LEFT JOIN " + table + " ON " + col1 + " " + operator + " " + col2);
        return this;
    }

    /** RIGHT JOIN table ON col1 op col2 */
    public QueryBuilder<T> rightJoin(String table, String col1, String operator, String col2) {
        joins.add("RIGHT JOIN " + table + " ON " + col1 + " " + operator + " " + col2);
        return this;
    }

    /** CROSS JOIN table */
    public QueryBuilder<T> crossJoin(String table) {
        joins.add("CROSS JOIN " + table);
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // GROUP BY / HAVING
    // ═════════════════════════════════════════════════════════════════════════

    /** GROUP BY column(s) */
    public QueryBuilder<T> groupBy(String... columns) {
        groupByCols.addAll(Arrays.asList(columns));
        return this;
    }

    /** having("column", ">", value) */
    public QueryBuilder<T> having(String column, String operator, Object value) {
        havings.add((havings.isEmpty() ? "HAVING " : "AND ") + column + " " + operator + " ?");
        havingBindings.add(value);
        return this;
    }

    /** having("column", value) — defaults to = */
    public QueryBuilder<T> having(String column, Object value) {
        return having(column, "=", value);
    }

    /**
     * havingRaw — inject a raw SQL fragment into HAVING.
     * Example: .havingRaw("COUNT(*) > ?", 5)
     */
    public QueryBuilder<T> havingRaw(String sql, Object... params) {
        havings.add((havings.isEmpty() ? "HAVING " : "AND ") + "(" + sql + ")");
        havingBindings.addAll(Arrays.asList(params));
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // ORDER / LIMIT / OFFSET / SELECT / DISTINCT
    // ═════════════════════════════════════════════════════════════════════════

    /** ORDER BY column ASC. Can be called multiple times for multi-column sort. */
    public QueryBuilder<T> orderBy(String column) {
        orderClauses.add(column + " ASC");
        return this;
    }

    /** ORDER BY column DESC. Can be called multiple times for multi-column sort. */
    public QueryBuilder<T> orderByDesc(String column) {
        orderClauses.add(column + " DESC");
        return this;
    }

    /** ORDER BY with explicit direction string. */
    public QueryBuilder<T> orderBy(String column, String direction) {
        String dir = direction.trim().toUpperCase();
        if (!dir.equals("ASC") && !dir.equals("DESC")) {
            throw new EloquentException("Invalid order direction: " + direction + ". Use ASC or DESC.");
        }
        orderClauses.add(column + " " + dir);
        return this;
    }

    public QueryBuilder<T> limit(int n) {
        this.limitVal = n;
        return this;
    }

    public QueryBuilder<T> offset(int n) {
        this.offsetVal = n;
        return this;
    }

    public QueryBuilder<T> select(String... columns) {
        this.selectCols = String.join(", ", columns);
        return this;
    }

    /** SELECT DISTINCT ... */
    public QueryBuilder<T> distinct() {
        this.distinctFlag = true;
        return this;
    }

    /** selectRaw — use a raw expression as the SELECT clause. */
    public QueryBuilder<T> selectRaw(String expression) {
        this.selectCols = expression;
        return this;
    }

    /** orderByRaw — raw ORDER BY expression. */
    public QueryBuilder<T> orderByRaw(String expression) {
        orderClauses.add(expression);
        return this;
    }

    /** ORDER BY created_at DESC — shorthand. */
    public QueryBuilder<T> latest() { return latest("created_at"); }
    public QueryBuilder<T> latest(String column) { return orderByDesc(column); }

    /** ORDER BY created_at ASC — shorthand. */
    public QueryBuilder<T> oldest() { return oldest("created_at"); }
    public QueryBuilder<T> oldest(String column) { return orderBy(column); }

    /** ORDER BY RANDOM() — works on SQLite, MySQL, PostgreSQL. */
    public QueryBuilder<T> inRandomOrder() {
        try {
            DatabaseDriver driver = DB.getDriver();
            if (driver == DatabaseDriver.MYSQL) {
                orderClauses.add("RAND()");
            } else {
                orderClauses.add("RANDOM()");
            }
        } catch (Exception e) {
            orderClauses.add("RANDOM()");
        }
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // CONDITIONAL BUILDING
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Conditionally apply a query modification.
     * Only calls the callback if the condition is true.
     *
     * Example: User.query().when(isActive, q -> q.where("active", true)).get()
     */
    public QueryBuilder<T> when(boolean condition, Consumer<QueryBuilder<T>> callback) {
        if (condition) callback.accept(this);
        return this;
    }

    /**
     * Conditionally apply one of two callbacks.
     *
     * Example: .when(isAdmin, q -> q.where("role","admin"), q -> q.where("role","user"))
     */
    public QueryBuilder<T> when(boolean condition,
                                 Consumer<QueryBuilder<T>> ifTrue,
                                 Consumer<QueryBuilder<T>> ifFalse) {
        if (condition) ifTrue.accept(this);
        else ifFalse.accept(this);
        return this;
    }

    /**
     * Inspect the query without modifying it.
     * Useful for debugging mid-chain.
     *
     * Example: User.query()
     *              .where("active", true)
     *              .tap(q -> System.out.println("SQL: " + q.toSql()))
     *              .orderBy("name")
     *              .get();
     */
    public QueryBuilder<T> tap(Consumer<QueryBuilder<T>> callback) {
        callback.accept(this);
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // EAGER LOADING
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Eager-load relationships after the main query.
     * Calls the named method on each result and caches the return value.
     *
     * Example: User.query().with("posts", "profile").get()
     */
    public QueryBuilder<T> with(String... relations) {
        eagerLoad.addAll(Arrays.asList(relations));
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // WITH COUNT — Subquery counts for related tables
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Add a COUNT subquery for a related table.
     * The count will be available via model.getCount("relatedTable").
     *
     * Example: User.query().withCount("posts", "user_id").get();
     * → SELECT users.*, (SELECT COUNT(*) FROM posts WHERE posts.user_id = users.id) AS posts_count FROM users
     *
     * @param relatedTable  name of the related table
     * @param foreignKey    FK column on the related table pointing to this model
     */
    public QueryBuilder<T> withCount(String relatedTable, String foreignKey) {
        return withCount(relatedTable, foreignKey, relatedTable + "_count");
    }

    /**
     * Add a COUNT subquery with a custom alias.
     *
     * Example: User.query().withCount("posts", "user_id", "total_posts").get();
     *
     * @param relatedTable  name of the related table
     * @param foreignKey    FK column on the related table
     * @param alias         column alias for the count (default: relatedTable + "_count")
     */
    public QueryBuilder<T> withCount(String relatedTable, String foreignKey, String alias) {
        String pkCol = resolveModelPk();
        String subquery = "(SELECT COUNT(*) FROM " + relatedTable
            + " WHERE " + relatedTable + "." + foreignKey + " = " + tableName + "." + pkCol
            + ") AS " + alias;
        extraSelects.add(subquery);
        return this;
    }

    /**
     * Add a COUNT subquery with a WHERE condition on the related table.
     *
     * Example: User.query()
     *              .withCountWhere("posts", "user_id", "published = 1", "published_posts")
     *              .get();
     *
     * @param relatedTable  name of the related table
     * @param foreignKey    FK column on the related table
     * @param condition     extra WHERE condition on the related table
     * @param alias         column alias for the count
     */
    public QueryBuilder<T> withCountWhere(String relatedTable, String foreignKey,
                                           String condition, String alias) {
        String pkCol = resolveModelPk();
        String subquery = "(SELECT COUNT(*) FROM " + relatedTable
            + " WHERE " + relatedTable + "." + foreignKey + " = " + tableName + "." + pkCol
            + " AND " + condition
            + ") AS " + alias;
        extraSelects.add(subquery);
        return this;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RELATION EXISTENCE (has, whereHas)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Filter results to only include rows that have at least one related record.
     *
     * Example: User.query().has("posts", "user_id").get();
     *
     * @param relatedTable name of the related table
     * @param foreignKey   foreign key on the related table
     */
    public QueryBuilder<T> has(String relatedTable, String foreignKey) {
        String pkCol = resolveModelPk();
        String subquery = "SELECT 1 FROM " + relatedTable + " WHERE " + relatedTable + "." + foreignKey + " = " + tableName + "." + pkCol;
        return whereExists(subquery);
    }

    /**
     * Opposite of has(). Filter out rows that have related records.
     *
     * Example: User.query().doesntHave("posts", "user_id").get();
     */
    public QueryBuilder<T> doesntHave(String relatedTable, String foreignKey) {
        String pkCol = resolveModelPk();
        String subquery = "SELECT 1 FROM " + relatedTable + " WHERE " + relatedTable + "." + foreignKey + " = " + tableName + "." + pkCol;
        return whereNotExists(subquery);
    }

    /**
     * Filter results by the existence of a relationship with additional query constraints.
     *
     * Example: User.query().whereHas("posts", "user_id", q -> q.where("published", true)).get();
     */
    public QueryBuilder<T> whereHas(String relatedTable, String foreignKey, Consumer<QueryBuilder<?>> callback) {
        String pkCol = resolveModelPk();
        
        QueryBuilder<?> subQb = new QueryBuilder<Object>(Object.class, relatedTable, rs -> null);
        callback.accept(subQb);
        
        String conditions = subQb.buildWhere().trim();
        if (conditions.startsWith("WHERE ")) {
            conditions = conditions.substring(6);
        }
        
        String subquery = "SELECT 1 FROM " + relatedTable + " WHERE " + relatedTable + "." + foreignKey + " = " + tableName + "." + pkCol;
        if (!conditions.isEmpty()) {
            subquery += " AND " + conditions;
        }
        
        return whereExists(subquery, subQb.getBindings().toArray());
    }

    /**
     * Opposite of whereHas() with additional constraints.
     */
    public QueryBuilder<T> whereDoesntHave(String relatedTable, String foreignKey, Consumer<QueryBuilder<?>> callback) {
        String pkCol = resolveModelPk();
        
        QueryBuilder<?> subQb = new QueryBuilder<Object>(Object.class, relatedTable, rs -> null);
        callback.accept(subQb);
        
        String conditions = subQb.buildWhere().trim();
        if (conditions.startsWith("WHERE ")) {
            conditions = conditions.substring(6);
        }
        
        String subquery = "SELECT 1 FROM " + relatedTable + " WHERE " + relatedTable + "." + foreignKey + " = " + tableName + "." + pkCol;
        if (!conditions.isEmpty()) {
            subquery += " AND " + conditions;
        }
        
        return whereNotExists(subquery, subQb.getBindings().toArray());
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TERMINAL METHODS — SELECT
    // ═════════════════════════════════════════════════════════════════════════

    /** Execute and return all matching rows. Eager-loads relations if with() was called. */
    public List<T> get() {
        String sql = buildSelect();
        List<T> results = executeSelect(sql, allBindings());
        if (!eagerLoad.isEmpty()) {
            eagerLoadRelations(results);
        }
        return results;
    }

    /** Return only the first result, or null. */
    public T first() {
        limit(1);
        List<T> results = get();
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Return the first result or throw an exception if none found.
     *
     * Example: User user = User.where("email", "x@y.com").firstOrFail();
     * @throws EloquentException if no rows match
     */
    public T firstOrFail() {
        T result = first();
        if (result == null) {
            throw new EloquentException(
                modelClass.getSimpleName() + " not found for query: " + toSql());
        }
        return result;
    }

    /**
     * Return exactly one result. Throws if 0 or more than 1 row matches.
     *
     * Example: User admin = User.where("role", "admin").sole();
     * @throws EloquentException if 0 or 2+ rows match
     */
    public T sole() {
        limit(2); // fetch at most 2 to detect duplicates
        List<T> results = get();
        if (results.isEmpty()) {
            throw new EloquentException(
                modelClass.getSimpleName() + " not found for query: " + toSql());
        }
        if (results.size() > 1) {
            throw new EloquentException(
                "Expected exactly 1 " + modelClass.getSimpleName()
                + " but found multiple for query: " + toSql());
        }
        return results.get(0);
    }

    /** Return only the last result (reverses order or uses DESC on PK). */
    public T last() {
        if (orderClauses.isEmpty()) {
            orderClauses.add("id DESC");
        } else {
            // Reverse all existing order clauses
            List<String> reversed = new ArrayList<>();
            for (String clause : orderClauses) {
                if (clause.endsWith(" ASC")) {
                    reversed.add(clause.replace(" ASC", " DESC"));
                } else if (clause.endsWith(" DESC")) {
                    reversed.add(clause.replace(" DESC", " ASC"));
                } else {
                    reversed.add(clause + " DESC");
                }
            }
            orderClauses.clear();
            orderClauses.addAll(reversed);
        }
        return first();
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TERMINAL METHODS — AGGREGATES
    // ═════════════════════════════════════════════════════════════════════════

    /** Count matching rows. */
    public long count() {
        return aggregateLong("COUNT(*)");
    }

    /** SUM of a column. */
    public double sum(String column) {
        return aggregateDouble("COALESCE(SUM(" + column + "), 0)");
    }

    /** AVG of a column. */
    public double avg(String column) {
        return aggregateDouble("COALESCE(AVG(" + column + "), 0)");
    }

    /** MIN of a column. Returns null if no rows match. */
    public Object min(String column) {
        return aggregateObject("MIN(" + column + ")");
    }

    /** MAX of a column. Returns null if no rows match. */
    public Object max(String column) {
        return aggregateObject("MAX(" + column + ")");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TERMINAL METHODS — UTIL
    // ═════════════════════════════════════════════════════════════════════════

    /** Paginate results. page is 1-indexed. */
    public Paginator<T> paginate(int page, int perPage) {
        long total  = count();
        int  offset = (page - 1) * perPage;
        limit(perPage).offset(offset);
        List<T> data = get();
        return new Paginator<>(data, page, perPage, total);
    }

    /** Check if any row matches. */
    public boolean exists() {
        return count() > 0;
    }

    /** Check if NO rows match. Opposite of exists(). */
    public boolean doesntExist() {
        return count() == 0;
    }

    /**
     * Retrieve a single column value from the first matching row.
     * Returns null if no row matches.
     *
     * Example: String email = User.where("name", "Jorge").value("email");
     */
    public Object value(String column) {
        String sql = "SELECT " + column + " FROM " + tableName + " "
                   + buildJoins() + " " + buildWhere()
                   + buildGroupBy() + buildHaving()
                   + buildOrderBy() + " LIMIT 1";
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, allBindings());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getObject(1) : null;
        } catch (SQLException e) {
            throw new EloquentException("value() failed: " + e.getMessage(), e);
        }
    }

    /**
     * Pluck a single column from all matching rows.
     * Returns a list of values (Strings, Numbers, etc.).
     */
    public List<Object> pluck(String column) {
        String sql = "SELECT " + column + " FROM " + tableName + " "
                   + buildJoins() + " " + buildWhere()
                   + buildGroupBy() + buildHaving()
                   + buildOrderBy() + buildLimitOffset();
        List<Object> allParams = allBindings();
        List<Object> result = new ArrayList<>();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, allParams);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(rs.getObject(1));
            }
        } catch (SQLException e) {
            throw new EloquentException("pluck() failed: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * Pluck two columns as a Map (key → value).
     *
     * Example: Map<Object,Object> names = User.query().pluck("name", "id");
     *          → {1: "Jorge", 2: "Ana", 3: "Carlos"}
     *
     * @param valueColumn column to use as the Map value
     * @param keyColumn   column to use as the Map key
     */
    public Map<Object, Object> pluck(String valueColumn, String keyColumn) {
        String sql = "SELECT " + keyColumn + ", " + valueColumn + " FROM " + tableName + " "
                   + buildJoins() + " " + buildWhere()
                   + buildGroupBy() + buildHaving()
                   + buildOrderBy() + buildLimitOffset();
        Map<Object, Object> result = new LinkedHashMap<>();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, allBindings());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.put(rs.getObject(1), rs.getObject(2));
            }
        } catch (SQLException e) {
            throw new EloquentException("pluck(v,k) failed: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * Process results in chunks. Useful for large datasets.
     */
    public void chunk(int size, Consumer<List<T>> callback) {
        int page = 0;
        while (true) {
            // Clone current state for each chunk query
            int currentOffset = page * size;
            String sql = buildSelectWithOverrides(size, currentOffset);
            List<T> chunk = executeSelect(sql, allBindings());
            if (chunk.isEmpty()) break;
            callback.accept(chunk);
            if (chunk.size() < size) break;
            page++;
        }
    }

    /**
     * Process results one by one in chunks. Like chunk() but invokes
     * the callback for each individual model.
     *
     * Example: User.query().each(100, user -> System.out.println(user.name));
     *
     * @param chunkSize  how many rows to fetch per batch
     * @param callback   action to perform on each model
     */
    public void each(int chunkSize, Consumer<T> callback) {
        chunk(chunkSize, batch -> {
            for (T item : batch) {
                callback.accept(item);
            }
        });
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TERMINAL METHODS — MASS UPDATE / DELETE
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Mass UPDATE matching rows.
     *
     * Example: User.where("active", false).update(Map.of("status", "archived"))
     *
     * @param values column→value pairs to set
     * @return number of affected rows
     */
    public int update(Map<String, Object> values) {
        if (values == null || values.isEmpty()) {
            throw new EloquentException("update() requires at least one column-value pair.");
        }

        List<String> setClauses = new ArrayList<>();
        List<Object> updateBindings = new ArrayList<>();
        for (var entry : values.entrySet()) {
            setClauses.add(entry.getKey() + " = ?");
            updateBindings.add(entry.getValue());
        }

        String sql = "UPDATE " + tableName
                   + " SET " + String.join(", ", setClauses)
                   + " " + buildWhere();

        // Combine update values + where bindings
        updateBindings.addAll(bindings);

        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, updateBindings);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new EloquentException("Mass update failed: " + e.getMessage(), e);
        }
    }

    /**
     * Mass DELETE matching rows.
     *
     * Example: User.where("active", false).delete()
     *
     * @return number of affected rows
     */
    public int delete() {
        String sql = "DELETE FROM " + tableName + " " + buildWhere();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, bindings);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new EloquentException("Mass delete failed: " + e.getMessage(), e);
        }
    }

    /**
     * Mass INCREMENT a numeric column.
     * Example: User.where("active", true).increment("login_count")
     */
    public int increment(String column) { return increment(column, 1); }

    public int increment(String column, Number amount) {
        String sql = "UPDATE " + tableName + " SET " + column + " = " + column + " + ? " + buildWhere();
        List<Object> params = new ArrayList<>();
        params.add(amount);
        params.addAll(bindings);
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new EloquentException("increment failed: " + e.getMessage(), e);
        }
    }

    /**
     * Mass DECREMENT a numeric column.
     * Example: User.where("active", true).decrement("credits", 10)
     */
    public int decrement(String column) { return decrement(column, 1); }

    public int decrement(String column, Number amount) {
        String sql = "UPDATE " + tableName + " SET " + column + " = " + column + " - ? " + buildWhere();
        List<Object> params = new ArrayList<>();
        params.add(amount);
        params.addAll(bindings);
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new EloquentException("decrement failed: " + e.getMessage(), e);
        }
    }

    /**
     * Truncate (empty) the table. Uses TRUNCATE TABLE on MySQL/PostgreSQL,
     * DELETE FROM on SQLite.
     *
     * Example: User.query().truncate();
     */
    public void truncate() {
        try {
            DatabaseDriver driver = DB.getDriver();
            String sql = (driver == DatabaseDriver.SQLITE)
                ? "DELETE FROM " + tableName
                : "TRUNCATE TABLE " + tableName;
            DB.connection().createStatement().execute(sql);
        } catch (SQLException e) {
            throw new EloquentException("truncate failed: " + e.getMessage(), e);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // SQL BUILDING / DEBUG
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Return the generated SQL without executing the query.
     * Useful for debugging.
     *
     * Example: System.out.println(User.where("active", true).toSql());
     *          → "SELECT * FROM users WHERE active = ?"
     */
    public String toSql() {
        return buildSelect();
    }

    /**
     * Return the bindings (parameter values) for the current query.
     */
    public List<Object> getBindings() {
        return Collections.unmodifiableList(allBindings());
    }

    /**
     * Pretty-print SQL with bindings for debugging.
     *
     * Example: System.out.println(User.where("active", true).toSqlWithBindings());
     *          → "SELECT * FROM users WHERE active = ? [true]"
     */
    public String toSqlWithBindings() {
        return buildSelect() + " | bindings: " + allBindings();
    }

    public String buildSelect() {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        if (distinctFlag) sql.append("DISTINCT ");
        sql.append(selectCols);
        if (!extraSelects.isEmpty()) {
            sql.append(", ").append(String.join(", ", extraSelects));
        }
        sql.append(" FROM ").append(tableName).append(" ");

        sql.append(buildJoins()).append(" ");
        sql.append(buildWhere());
        sql.append(buildGroupBy());
        sql.append(buildHaving());
        sql.append(buildOrderBy());
        sql.append(buildLimitOffset());

        return sql.toString().trim();
    }

    /** Build a SELECT with overridden LIMIT/OFFSET (used by chunk). */
    private String buildSelectWithOverrides(int chunkLimit, int chunkOffset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        if (distinctFlag) sql.append("DISTINCT ");
        sql.append(selectCols);
        if (!extraSelects.isEmpty()) {
            sql.append(", ").append(String.join(", ", extraSelects));
        }
        sql.append(" FROM ").append(tableName).append(" ");

        sql.append(buildJoins()).append(" ");
        sql.append(buildWhere());
        sql.append(buildGroupBy());
        sql.append(buildHaving());
        sql.append(buildOrderBy());
        sql.append(" LIMIT ").append(chunkLimit);
        sql.append(" OFFSET ").append(chunkOffset);

        return sql.toString().trim();
    }

    public String buildWhere() {
        return String.join(" ", wheres);
    }

    private String buildJoins() {
        return String.join(" ", joins);
    }

    private String buildGroupBy() {
        if (groupByCols.isEmpty()) return "";
        return " GROUP BY " + String.join(", ", groupByCols);
    }

    private String buildHaving() {
        if (havings.isEmpty()) return "";
        return " " + String.join(" ", havings);
    }

    private String buildOrderBy() {
        if (orderClauses.isEmpty()) return "";
        return " ORDER BY " + String.join(", ", orderClauses);
    }

    private String buildLimitOffset() {
        StringBuilder sb = new StringBuilder();
        if (limitVal  != null) sb.append(" LIMIT ").append(limitVal);
        if (offsetVal != null) sb.append(" OFFSET ").append(offsetVal);
        return sb.toString();
    }

    /** All bindings combined: WHERE + HAVING */
    private List<Object> allBindings() {
        List<Object> all = new ArrayList<>(bindings);
        all.addAll(havingBindings);
        return all;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // INTERNAL HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private long aggregateLong(String expression) {
        String sql = "SELECT " + expression + " FROM " + tableName + " "
                   + buildJoins() + " " + buildWhere()
                   + buildGroupBy() + buildHaving();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, allBindings());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new EloquentException("Aggregate failed: " + e.getMessage(), e);
        }
    }

    private double aggregateDouble(String expression) {
        String sql = "SELECT " + expression + " FROM " + tableName + " "
                   + buildJoins() + " " + buildWhere()
                   + buildGroupBy() + buildHaving();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, allBindings());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) {
            throw new EloquentException("Aggregate failed: " + e.getMessage(), e);
        }
    }

    private Object aggregateObject(String expression) {
        String sql = "SELECT " + expression + " FROM " + tableName + " "
                   + buildJoins() + " " + buildWhere()
                   + buildGroupBy() + buildHaving();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql.trim())) {
            bindParams(ps, allBindings());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getObject(1) : null;
        } catch (SQLException e) {
            throw new EloquentException("Aggregate failed: " + e.getMessage(), e);
        }
    }

    public List<T> executeSelect(String sql, List<Object> params) {
        List<T> results = new ArrayList<>();
        try (PreparedStatement ps = DB.connection().prepareStatement(sql)) {
            bindParams(ps, params);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                results.add(mapper.apply(rs));
            }
        } catch (SQLException e) {
            throw new EloquentException("Query failed: " + sql + " | " + e.getMessage(), e);
        }
        return results;
    }

    public static void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object val = params.get(i);
            if (val == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (val instanceof Boolean b) {
                ps.setBoolean(i + 1, b);
            } else if (val instanceof Integer n) {
                ps.setInt(i + 1, n);
            } else if (val instanceof Long l) {
                ps.setLong(i + 1, l);
            } else if (val instanceof Double d) {
                ps.setDouble(i + 1, d);
            } else if (val instanceof Float f) {
                ps.setFloat(i + 1, f);
            } else if (val instanceof java.math.BigDecimal bd) {
                ps.setBigDecimal(i + 1, bd);
            } else if (val instanceof java.time.LocalDate ld) {
                ps.setDate(i + 1, java.sql.Date.valueOf(ld));
            } else if (val instanceof java.time.LocalDateTime ldt) {
                ps.setTimestamp(i + 1, java.sql.Timestamp.valueOf(ldt));
            } else {
                ps.setString(i + 1, val.toString());
            }
        }
    }

    /**
     * Resolve the PK column name from the model class annotations.
     * Falls back to "id" if no @PrimaryKey annotation is found.
     */
    private String resolveModelPk() {
        try {
            Class<?> c = modelClass;
            while (c != null && c != Object.class) {
                for (Field f : c.getDeclaredFields()) {
                    PrimaryKey pk = f.getAnnotation(PrimaryKey.class);
                    if (pk != null) return pk.value();
                }
                c = c.getSuperclass();
            }
        } catch (Exception ignored) {}
        return "id";
    }

    /**
     * Generate a driver-specific SQL expression for date parts.
     * Adapts automatically to SQLite, MySQL, and PostgreSQL.
     */
    private String wrapDateFunction(String part, String column) {
        try {
            DatabaseDriver d = DB.getDriver();
            return switch (part) {
                case "date" -> switch (d) {
                    case MYSQL    -> "DATE(" + column + ")";
                    case POSTGRES -> "CAST(" + column + " AS DATE)";
                    case SQLITE   -> "date(" + column + ")";
                };
                case "year" -> switch (d) {
                    case MYSQL    -> "YEAR(" + column + ")";
                    case POSTGRES -> "EXTRACT(YEAR FROM " + column + ")";
                    case SQLITE   -> "CAST(strftime('%Y', " + column + ") AS INTEGER)";
                };
                case "month" -> switch (d) {
                    case MYSQL    -> "MONTH(" + column + ")";
                    case POSTGRES -> "EXTRACT(MONTH FROM " + column + ")";
                    case SQLITE   -> "CAST(strftime('%m', " + column + ") AS INTEGER)";
                };
                case "day" -> switch (d) {
                    case MYSQL    -> "DAY(" + column + ")";
                    case POSTGRES -> "EXTRACT(DAY FROM " + column + ")";
                    case SQLITE   -> "CAST(strftime('%d', " + column + ") AS INTEGER)";
                };
                default -> column;
            };
        } catch (Exception e) {
            // Fallback to MySQL-style if driver detection fails
            return switch (part) {
                case "date"  -> "DATE(" + column + ")";
                case "year"  -> "YEAR(" + column + ")";
                case "month" -> "MONTH(" + column + ")";
                case "day"   -> "DAY(" + column + ")";
                default      -> column;
            };
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // EAGER LOADING — INTERNAL
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * For each eager-loaded relation name, find the public method on the model class,
     * invoke it on every result, and cache via setRelation().
     * This pre-loads the data so getRelation() returns it later without re-querying.
     */
    @SuppressWarnings("unchecked")
    private void eagerLoadRelations(List<T> results) {
        if (results.isEmpty()) return;
        for (String relation : eagerLoad) {
            try {
                Method method = modelClass.getMethod(relation);
                for (T model : results) {
                    Object related = method.invoke(model);
                    // Cast to Model and setRelation via reflection (since T may not be Model)
                    try {
                        Method setRel = model.getClass().getMethod("setRelation", String.class, Object.class);
                        setRel.invoke(model, relation, related);
                    } catch (NoSuchMethodException ignored) {
                        // Model doesn't have setRelation — skip caching
                    }
                }
            } catch (NoSuchMethodException e) {
                throw new EloquentException(
                    "Eager loading: method '" + relation + "()' not found on "
                    + modelClass.getSimpleName()
                    + ". Define a public method like: public List<?> " + relation + "() { return hasMany(...); }",
                    e);
            } catch (Exception e) {
                throw new EloquentException(
                    "Eager loading failed for '" + relation + "': " + e.getMessage(), e);
            }
        }
    }
}
