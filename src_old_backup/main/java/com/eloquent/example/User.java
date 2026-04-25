package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;
import com.eloquent.pagination.Paginator;
import com.eloquent.traits.HasTimestamps;
import com.eloquent.traits.SoftDeletes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Example model — mirrors how a Laravel Eloquent model looks and feels.
 */
@Table("users")
public class User extends EloquentModel<User> implements SoftDeletes, HasTimestamps {

    @PrimaryKey("id")
    public Long          id;

    public String        name;
    public String        email;
    public int           age;
    public boolean       active;

    @Hidden
    public String        password;

    @Column("created_at")
    public LocalDateTime createdAt;

    @Column("updated_at")
    public LocalDateTime updatedAt;

    @Column("deleted_at")
    public LocalDateTime deletedAt;

    // ── Static API ──

    public static List<User>         all()                                      { return all(User.class); }
    public static User               find(Object id)                            { return find(User.class, id); }
    public static User               findOrFail(Object id)                      { return findOrFail(User.class, id); }
    public static User               first()                                    { return first(User.class); }
    public static User               last()                                     { return last(User.class); }
    public static long               count()                                    { return count(User.class); }
    public static QueryBuilder<User> query()                                    { return query(User.class); }
    public static QueryBuilder<User> where(String col, Object val)              { return where(User.class, col, val); }
    public static QueryBuilder<User> where(String col, String op, Object val)   { return where(User.class, col, op, val); }
    public static Paginator<User>    paginate(int page, int perPage)             { return paginate(User.class, page, perPage); }
    public static List<User>         raw(String sql, Object... p)                { return raw(User.class, sql, p); }
    public static boolean            destroy(Object id)                          { return destroy(User.class, id); }

    // ── Factory methods ──

    public static User create(Map<String, Object> attrs)                            { return create(User.class, attrs); }
    public static User firstOrCreate(Map<String, Object> s)                         { return firstOrCreate(User.class, s); }
    public static User firstOrCreate(Map<String, Object> s, Map<String, Object> a)  { return firstOrCreate(User.class, s, a); }
    public static User updateOrCreate(Map<String, Object> s, Map<String, Object> v) { return updateOrCreate(User.class, s, v); }

    // ── Bulk methods ──

    public static int  insertMany(List<Map<String, Object>> rows) { return insertMany(User.class, rows); }
    public static void truncate()                                 { truncate(User.class); }

    // ── SoftDeletes ──

    public void softDelete()  { softDelete((User) this); }
    public void restore()     { restore((User) this); }
    public boolean trashed()  { return deletedAt != null; }

    public static QueryBuilder<User> withTrashed()  { return SoftDeletes.withTrashed(User.class); }
    public static QueryBuilder<User> onlyTrashed()  { return SoftDeletes.onlyTrashed(User.class); }

    // ── HasTimestamps ──

    @Override
    public void save() {
        touchTimestamps(this);
        super.save();
    }

    // ── Relationships ──

    public List<Post> posts()       { return hasMany(Post.class, "user_id"); }
    public Profile    profile()     { return hasOne(Profile.class, "user_id"); }

    /** Has-many-through: User → Posts → Comments */
    public List<Comment> comments() {
        return hasManyThrough(Comment.class, Post.class, "user_id", "post_id");
    }
}
