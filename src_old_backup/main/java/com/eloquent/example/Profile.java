package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;

import java.util.List;
import java.util.Map;

@Table("profiles")
public class Profile extends EloquentModel<Profile> {

    @PrimaryKey("id")
    public Long id;

    @Column("user_id")
    public Long userId;

    public String bio;
    public String website;

    // ── Static API ──
    public static List<Profile>         all()                             { return all(Profile.class); }
    public static Profile              find(Object id)                   { return find(Profile.class, id); }
    public static long                 count()                           { return count(Profile.class); }
    public static QueryBuilder<Profile> query()                          { return query(Profile.class); }
    public static Profile              create(Map<String, Object> attrs) { return create(Profile.class, attrs); }
    public static int                  insertMany(List<Map<String, Object>> rows) { return insertMany(Profile.class, rows); }

    // ── Relationships ──
    public User user() { return belongsTo(User.class, "user_id"); }
}
