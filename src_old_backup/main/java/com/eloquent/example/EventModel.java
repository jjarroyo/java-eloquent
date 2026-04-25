package com.eloquent.example;

import com.eloquent.annotations.*;
import com.eloquent.builder.QueryBuilder;
import com.eloquent.model.EloquentModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Test model specifically for verifying lifecycle event hooks.
 */
@Table("event_test")
public class EventModel extends EloquentModel<EventModel> {

    @PrimaryKey("id")
    public Long id;

    public String name;
    public String slug;

    /** Tracks the order and names of lifecycle events fired. */
    public static List<String> eventLog = new ArrayList<>();

    public static void resetLog() { eventLog.clear(); }

    // ── Lifecycle hooks ──

    @Override protected void onCreating()  { eventLog.add("creating"); if (name != null) slug = name.toLowerCase().replace(" ", "-"); }
    @Override protected void onCreated()   { eventLog.add("created"); }
    @Override protected void onUpdating()  { eventLog.add("updating"); }
    @Override protected void onUpdated()   { eventLog.add("updated"); }
    @Override protected void onSaving()    { eventLog.add("saving"); }
    @Override protected void onSaved()     { eventLog.add("saved"); }
    @Override protected void onDeleting()  { eventLog.add("deleting"); }
    @Override protected void onDeleted()   { eventLog.add("deleted"); }

    // ── Static API ──

    public static QueryBuilder<EventModel> query()                          { return query(EventModel.class); }
    public static EventModel              find(Object id)                   { return find(EventModel.class, id); }
    public static EventModel              create(Map<String, Object> attrs) { return create(EventModel.class, attrs); }
}
