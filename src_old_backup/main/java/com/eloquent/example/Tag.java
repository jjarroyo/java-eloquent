package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;

import java.util.List;
import java.util.Map;

@Table("tags")
public class Tag extends EloquentModel<Tag> {

    @PrimaryKey("id")
    public Long id;

    public String name;

    // ── Static API ──
    public static List<Tag>         all()                             { return all(Tag.class); }
    public static Tag              find(Object id)                   { return find(Tag.class, id); }
    public static long             count()                           { return count(Tag.class); }
    public static QueryBuilder<Tag> query()                          { return query(Tag.class); }
    public static Tag              create(Map<String, Object> attrs) { return create(Tag.class, attrs); }

    // ── Relationships ──
    public List<Post> posts() { return belongsToMany(Post.class, "post_tag", "tag_id", "post_id"); }
}
