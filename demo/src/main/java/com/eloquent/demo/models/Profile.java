package com.eloquent.demo.models;

import com.eloquent.annotations.*;
import com.eloquent.model.EloquentModel;

@Table("profiles")
public class Profile extends EloquentModel<Profile> {
    @PrimaryKey("id")
    public Long id;
    @Column("user_id")
    public Long userId;
    public String bio;
    public String website;

    public User user() { return belongsTo(User.class, "user_id"); }
}
