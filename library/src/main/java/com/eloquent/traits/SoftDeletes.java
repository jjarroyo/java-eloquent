package com.eloquent.traits;

import com.eloquent.builder.QueryBuilder;
import com.eloquent.connection.DB;
import com.eloquent.exceptions.EloquentException;
import com.eloquent.model.Model;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Mixin for soft-delete behavior.
 *
 * Your table must have a {@code deleted_at DATETIME} column.
 * Implement this interface in your model to get softDelete() and restore() methods.
 *
 * <pre>
 * public class Post extends EloquentModel&lt;Post&gt; implements SoftDeletes {
 *     public Long          id;
 *     public String        title;
 *     public LocalDateTime deletedAt;
 *     ...
 *     // Use withTrashed() / onlyTrashed() via QueryBuilder
 *     public static QueryBuilder&lt;Post&gt; withTrashed()  { return SoftDeletes.withTrashed(Post.class); }
 *     public static QueryBuilder&lt;Post&gt; onlyTrashed()  { return SoftDeletes.onlyTrashed(Post.class); }
 * }
 * </pre>
 *
 * NOTE: Standard where() queries do NOT exclude soft-deleted rows automatically —
 * add .where("deleted_at", null) or use withTrashed()/onlyTrashed() helpers.
 * If you want automatic exclusion, override query() in your model:
 * <pre>
 *     public static QueryBuilder&lt;Post&gt; query() {
 *         return query(Post.class).whereNull("deleted_at");
 *     }
 * </pre>
 */
public interface SoftDeletes {

    /** Soft-delete this instance by setting deleted_at = NOW(). */
    default <T extends Model<T>> void softDelete(T model) {
        String table = Model.resolveTable((Class<T>) model.getClass());
        Field  pk    = Model.resolvePkField((Class<T>) model.getClass());
        if (pk == null) throw new EloquentException("softDelete: no PK found");

        try {
            pk.setAccessible(true);
            Object pkVal = pk.get(model);
            String pkCol = pk.isAnnotationPresent(com.eloquent.annotations.PrimaryKey.class)
                ? pk.getAnnotation(com.eloquent.annotations.PrimaryKey.class).value() : "id";

            LocalDateTime now = LocalDateTime.now();
            String sql = "UPDATE " + table + " SET deleted_at = ? WHERE " + pkCol + " = ?";
            try (PreparedStatement ps = DB.connection().prepareStatement(sql)) {
                ps.setString(1, now.toString());
                ps.setObject(2, pkVal);
                ps.executeUpdate();
            }

            // Update local field
            setDeletedAt(model, now);

        } catch (SQLException | IllegalAccessException e) {
            throw new EloquentException("softDelete failed: " + e.getMessage(), e);
        }
    }

    /** Restore a soft-deleted instance by setting deleted_at = NULL. */
    default <T extends Model<T>> void restore(T model) {
        String table = Model.resolveTable((Class<T>) model.getClass());
        Field  pk    = Model.resolvePkField((Class<T>) model.getClass());
        if (pk == null) throw new EloquentException("restore: no PK found");

        try {
            pk.setAccessible(true);
            Object pkVal = pk.get(model);
            String pkCol = pk.isAnnotationPresent(com.eloquent.annotations.PrimaryKey.class)
                ? pk.getAnnotation(com.eloquent.annotations.PrimaryKey.class).value() : "id";

            String sql = "UPDATE " + table + " SET deleted_at = NULL WHERE " + pkCol + " = ?";
            try (PreparedStatement ps = DB.connection().prepareStatement(sql)) {
                QueryBuilder.bindParams(ps, Arrays.asList(pkVal));
                ps.executeUpdate();
            }

            setDeletedAt(model, null);

        } catch (SQLException | IllegalAccessException e) {
            throw new EloquentException("restore failed: " + e.getMessage(), e);
        }
    }

    // ── Instance helpers for QueryBuilder (New Syntax) ──────────────────────

    /** Returns a QueryBuilder that INCLUDES soft-deleted rows. */
    @SuppressWarnings("unchecked")
    default <T extends Model<T>> QueryBuilder<T> withTrashed() {
        return SoftDeletes.withTrashed((Class<T>) getClass());
    }

    /** Returns a QueryBuilder that shows ONLY soft-deleted rows. */
    @SuppressWarnings("unchecked")
    default <T extends Model<T>> QueryBuilder<T> onlyTrashed() {
        return SoftDeletes.onlyTrashed((Class<T>) getClass());
    }

    // ── Static helpers for QueryBuilder ──────────────────────────────────────

    /** Returns a QueryBuilder that INCLUDES soft-deleted rows (no filter). */
    static <M extends Model<M>> QueryBuilder<M> withTrashed(Class<M> clazz) {
        return Model.buildQueryWithoutScope(clazz);
    }

    /** Returns a QueryBuilder that shows ONLY soft-deleted rows. */
    static <M extends Model<M>> QueryBuilder<M> onlyTrashed(Class<M> clazz) {
        return withTrashed(clazz).whereNotNull("deleted_at");
    }

    // ── Internal ─────────────────────────────────────────────────────────────

    private static void setDeletedAt(Object model, LocalDateTime value) {
        try {
            Class<?> c = model.getClass();
            while (c != null && c != Object.class) {
                try {
                    var f = c.getDeclaredField("deletedAt");
                    f.setAccessible(true);
                    f.set(model, value);
                    return;
                } catch (NoSuchFieldException e) { c = c.getSuperclass(); }
            }
        } catch (IllegalAccessException ignored) {}
    }
}
