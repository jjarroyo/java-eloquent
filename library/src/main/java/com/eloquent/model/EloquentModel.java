package com.eloquent.model;

import com.eloquent.builder.QueryBuilder;
import com.eloquent.pagination.Paginator;

import java.util.List;
import java.util.Map;

/**
 * Extend this class in your models.
 *
 * Because Java static methods don't inherit polymorphically,
 * each model must declare its own static helpers — but thanks to the
 * protected statics on Model&lt;T&gt;, they're one-liners.
 *
 * Example:
 *
 * <pre>
 * {@literal @}Table("users")
 * public class User extends EloquentModel&lt;User&gt; {
 *
 *     {@literal @}PrimaryKey
 *     public Long   id;
 *     public String name;
 *     public String email;
 *     public int    age;
 *
 *     // ── Static API (one-liners that delegate to Model&lt;T&gt;) ──
 *
 *     public static List&lt;User&gt;         all()                                        { return all(User.class); }
 *     public static User               find(Object id)                              { return find(User.class, id); }
 *     public static User               findOrFail(Object id)                        { return findOrFail(User.class, id); }
 *     public static User               first()                                      { return first(User.class); }
 *     public static User               last()                                       { return last(User.class); }
 *     public static long               count()                                      { return count(User.class); }
 *     public static QueryBuilder&lt;User&gt; query()                                      { return query(User.class); }
 *     public static QueryBuilder&lt;User&gt; where(String col, Object val)                { return where(User.class, col, val); }
 *     public static QueryBuilder&lt;User&gt; where(String col, String op, Object val)     { return where(User.class, col, op, val); }
 *     public static Paginator&lt;User&gt;    paginate(int page, int perPage)              { return paginate(User.class, page, perPage); }
 *     public static List&lt;User&gt;         raw(String sql, Object... p)                 { return raw(User.class, sql, p); }
 *     public static boolean            destroy(Object id)                           { return destroy(User.class, id); }
 *
 *     // ── Factory methods ──
 *
 *     public static User create(Map&lt;String, Object&gt; attrs)                           { return create(User.class, attrs); }
 *     public static User firstOrCreate(Map&lt;String, Object&gt; s, Map&lt;String, Object&gt; a) { return firstOrCreate(User.class, s, a); }
 *     public static User updateOrCreate(Map&lt;String, Object&gt; s, Map&lt;String, Object&gt; v){ return updateOrCreate(User.class, s, v); }
 *
 *     // ── Relationships (instance methods) ──
 *
 *     public List&lt;Post&gt; posts()    { return hasMany(Post.class, "user_id"); }
 *     public Profile    profile()  { return hasOne(Profile.class, "user_id"); }
 * }
 * </pre>
 *
 * @param <T> the concrete model type
 */
public abstract class EloquentModel<T extends EloquentModel<T>> extends Model<T> {
    // All the heavy lifting lives in Model<T>.
    // This class exists purely as a named, clean entry point for developers.
}
