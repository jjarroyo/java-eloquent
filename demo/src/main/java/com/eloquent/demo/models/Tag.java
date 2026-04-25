package com.eloquent.demo.models;

import com.eloquent.annotations.*;
import com.eloquent.model.EloquentModel;
import java.util.List;

@Table("tags")
public class Tag extends EloquentModel<Tag> {
    @PrimaryKey("id")
    public Long id;
    public String name;

    public List<Post> posts() { return belongsToMany(Post.class, "post_tag", "tag_id", "post_id"); }
}
