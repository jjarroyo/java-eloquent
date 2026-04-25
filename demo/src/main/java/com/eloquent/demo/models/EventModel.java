package com.eloquent.demo.models;

import com.eloquent.annotations.*;
import com.eloquent.model.EloquentModel;
import java.util.ArrayList;
import java.util.List;

@Table("event_test")
public class EventModel extends EloquentModel<EventModel> {
    @PrimaryKey("id")
    public Long id;
    public String name;
    public String slug;

    public static List<String> eventLog = new ArrayList<>();
    public static void resetLog() { eventLog.clear(); }

    @Override protected void onCreating()  { eventLog.add("creating"); if (name != null) slug = name.toLowerCase().replace(" ", "-"); }
    @Override protected void onCreated()   { eventLog.add("created"); }
    @Override protected void onUpdating()  { eventLog.add("updating"); }
    @Override protected void onUpdated()   { eventLog.add("updated"); }
    @Override protected void onSaving()    { eventLog.add("saving"); }
    @Override protected void onSaved()     { eventLog.add("saved"); }
    @Override protected void onDeleting()  { eventLog.add("deleting"); }
    @Override protected void onDeleted()   { eventLog.add("deleted"); }
}
