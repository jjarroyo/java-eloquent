package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;
import com.eloquent.pagination.Paginator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Table("posts")
public class Post extends EloquentModel<Post> {

    @PrimaryKey("id")
    public Long id;

    @Column("user_id")
    public Long userId;

    public String title;
    public String body;
    public boolean published;

    @Column("created_at")
    public LocalDateTime createdAt;

    // ── Static API ──
    public static List<Post>         all()                                      { return all(Post.class); }
    public static Post              find(Object id)                            { return find(Post.class, id); }
    public static Post              findOrFail(Object id)                      { return findOrFail(Post.class, id); }
    public static long              count()                                    { return count(Post.class); }
    public static QueryBuilder<Post> query()                                   { return query(Post.class); }
    public static QueryBuilder<Post> where(String col, Object val)             { return where(Post.class, col, val); }
    public static QueryBuilder<Post> where(String col, String op, Object val)  { return where(Post.class, col, op, val); }
    public static Post              create(Map<String, Object> attrs)          { return create(Post.class, attrs); }
    public static int               insertMany(List<Map<String, Object>> rows) { return insertMany(Post.class, rows); }
    public static boolean           destroy(Object id)                         { return destroy(Post.class, id); }
    public static Paginator<Post>   paginate(int page, int perPage)            { return paginate(Post.class, page, perPage); }

    // ── Relationships ──
    public User user()               { return belongsTo(User.class, "user_id"); }
    public List<Comment> comments()  { return hasMany(Comment.class, "post_id"); }
    public List<Tag> tags()          { return belongsToMany(Tag.class, "post_tag", "post_id", "tag_id"); }
}
