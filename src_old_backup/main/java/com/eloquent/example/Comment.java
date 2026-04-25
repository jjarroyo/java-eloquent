package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Table("comments")
public class Comment extends EloquentModel<Comment> {

    @PrimaryKey("id")
    public Long id;

    @Column("post_id")
    public Long postId;

    public String author;
    public String body;

    @Column("created_at")
    public LocalDateTime createdAt;

    // ── Static API ──
    public static List<Comment>         all()                                      { return all(Comment.class); }
    public static Comment              find(Object id)                            { return find(Comment.class, id); }
    public static long                 count()                                    { return count(Comment.class); }
    public static QueryBuilder<Comment> query()                                   { return query(Comment.class); }
    public static QueryBuilder<Comment> where(String col, Object val)             { return where(Comment.class, col, val); }
    public static Comment              create(Map<String, Object> attrs)          { return create(Comment.class, attrs); }
    public static int                  insertMany(List<Map<String, Object>> rows) { return insertMany(Comment.class, rows); }

    // ── Relationships ──
    public Post post() { return belongsTo(Post.class, "post_id"); }
}
