package com.eloquent.demo.models;

import com.eloquent.annotations.*;
import com.eloquent.model.EloquentModel;
import java.time.LocalDateTime;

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

    public Post post() { return belongsTo(Post.class, "post_id"); }
}
