package com.eloquent.demo.models;

import com.eloquent.annotations.*;
import com.eloquent.model.EloquentModel;
import java.time.LocalDateTime;
import java.util.List;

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

    public User user()               { return belongsTo(User.class, "user_id"); }
    public List<Comment> comments()  { return hasMany(Comment.class, "post_id"); }
    public List<Tag> tags()          { return belongsToMany(Tag.class, "post_tag", "post_id", "tag_id"); }
}
