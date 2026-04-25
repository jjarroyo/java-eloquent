package com.eloquent.traits;

import java.time.LocalDateTime;

/**
 * Mixin for models that have created_at / updated_at.
 *
 * Usage: implement this interface in your model, then call
 * touchTimestamps() before save() — or override save().
 *
 * <pre>
 * public class User extends EloquentModel&lt;User&gt; implements HasTimestamps {
 *     public LocalDateTime createdAt;
 *     public LocalDateTime updatedAt;
 *
 *     {@literal @}Override
 *     public void save() {
 *         touchTimestamps(this);
 *         super.save();
 *     }
 * }
 * </pre>
 */
public interface HasTimestamps {

    /**
     * Sets createdAt (if null) and updatedAt (always) on the given model instance.
     * Uses reflection to find fields named "createdAt" / "updatedAt".
     */
    default void touchTimestamps(Object model) {
        try {
            Class<?> clazz = model.getClass();
            LocalDateTime now = LocalDateTime.now();

            trySet(clazz, model, "createdAt", now, false);   // only if null
            trySet(clazz, model, "updatedAt", now, true);    // always
        } catch (Exception ignored) {}
    }

    private static void trySet(Class<?> clazz, Object obj,
                                String fieldName, LocalDateTime value,
                                boolean force) throws Exception {
        var field = findField(clazz, fieldName);
        if (field == null) return;
        field.setAccessible(true);
        if (force || field.get(obj) == null) {
            field.set(obj, value);
        }
    }

    private static java.lang.reflect.Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            try { return c.getDeclaredField(name); } catch (NoSuchFieldException e) { c = c.getSuperclass(); }
        }
        return null;
    }
}
