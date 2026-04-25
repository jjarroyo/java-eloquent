package com.eloquent.demo.models;

import com.eloquent.annotations.*;
import com.eloquent.model.EloquentModel;
import com.eloquent.traits.HasTimestamps;
import com.eloquent.traits.SoftDeletes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User model — CLEAN version.
 * No static boilerplate. All queries are called on a new instance.
 * Example: new User().all() or new User().find(1)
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

    // ── SoftDeletes ──
    public void softDelete()                     { softDelete((User) this); }
    public void restore()                        { restore((User) this); }
    public boolean trashed()                     { return deletedAt != null; }

    // ── HasTimestamps ──
    @Override
    public void save() {
        touchTimestamps(this);
        super.save();
    }

    // ── Relationships ──
    public List<Post> posts()       { return hasMany(Post.class, "user_id"); }
    public Profile    profile()     { return hasOne(Profile.class, "user_id"); }
    public List<Comment> comments() { return hasManyThrough(Comment.class, Post.class, "user_id", "post_id"); }
}
