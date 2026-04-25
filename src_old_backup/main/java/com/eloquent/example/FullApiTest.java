package com.eloquent.example;

import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;
import com.eloquent.schema.Schema;
import com.eloquent.pagination.Paginator;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class FullApiTest {

    public static void main(String[] args) throws Exception {
        System.out.println("🚀 Iniciando prueba general de JavaEloquent ORM...");

        // 1. Crear BD si no existe usando JDBC directo (pre-requisito de MySQL)
        try (java.sql.Connection conn = java.sql.DriverManager.getConnection("jdbc:mysql://localhost:3306/?allowPublicKeyRetrieval=true&useSSL=false", "root", "")) {
            conn.createStatement().execute("CREATE DATABASE IF NOT EXISTS test_orm_java");
        }

        // 2. Configurar Base de Datos a MySQL
        DB.configure(DatabaseConfig.mysql("localhost", 3306, "test_orm_java", "root", ""));
        
        System.out.println("📦 Creando esquemas...");
        createSchemas();

        System.out.println("🌐 Descargando datos de API Pública (JSONPlaceholder)...");
        loadDataFromApi();

        System.out.println("\n🧪 Ejecutando suite de pruebas de ORM...");
        runTests();

        System.out.println("\n✅ ¡Todas las pruebas finalizaron con éxito (OK)!");
        DB.close();
    }

    private static void createSchemas() {
        // Limpiamos tablas si existen
        DB.rawExec("DROP TABLE IF EXISTS users");
        DB.rawExec("DROP TABLE IF EXISTS posts");
        DB.rawExec("DROP TABLE IF EXISTS comments");
        DB.rawExec("DROP TABLE IF EXISTS tags");
        DB.rawExec("DROP TABLE IF EXISTS post_tag");
        DB.rawExec("DROP TABLE IF EXISTS profiles");
        DB.rawExec("DROP TABLE IF EXISTS event_test");

        Schema.create("users", table -> {
            table.id();
            table.string("name");
            table.string("email");
            table.integer("age");
            table.boolean_("active").defaultValue(true);
            table.string("password").nullable();
            table.timestamps();
            table.softDeletes();
        });

        Schema.create("posts", table -> {
            table.id();
            table.integer("user_id");
            table.string("title");
            table.text("body");
            table.boolean_("published").defaultValue(true);
            table.timestamps();
        });

        Schema.create("comments", table -> {
            table.id();
            table.integer("post_id");
            table.string("author");
            table.text("body");
            table.timestamps();
        });

        Schema.create("tags", table -> {
            table.id();
            table.string("name");
        });

        Schema.create("post_tag", table -> {
            table.id();
            table.integer("post_id");
            table.integer("tag_id");
        });

        Schema.create("profiles", table -> {
            table.id();
            table.integer("user_id");
            table.string("bio");
            table.string("website");
        });

        Schema.create("event_test", table -> {
            table.id();
            table.string("name").nullable();
            table.string("slug").nullable();
        });
    }

    private static void loadDataFromApi() throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        // Cargar Users (10)
        String usersJson = fetchApi(client, "https://jsonplaceholder.typicode.com/users");
        JSONArray userArray = new JSONArray(usersJson);
        List<Map<String, Object>> usersToInsert = new ArrayList<>();
        
        for (int i = 0; i < userArray.length(); i++) {
             JSONObject u = userArray.getJSONObject(i);
             Map<String, Object> map = new HashMap<>();
             map.put("id", u.getInt("id"));
             map.put("name", u.getString("name"));
             map.put("email", u.getString("email"));
             map.put("age", 20 + (int)(Math.random() * 30));
             map.put("active", true);
             usersToInsert.add(map);
        }
        User.insertMany(usersToInsert); // Bulk Insert

        // Cargar Posts (100)
        String postsJson = fetchApi(client, "https://jsonplaceholder.typicode.com/posts");
        JSONArray postArray = new JSONArray(postsJson);
        List<Map<String, Object>> postsToInsert = new ArrayList<>();
        
        for (int i = 0; i < postArray.length(); i++) {
             JSONObject p = postArray.getJSONObject(i);
             Map<String, Object> map = new HashMap<>();
             map.put("id", p.getInt("id"));
             map.put("user_id", p.getInt("userId"));
             map.put("title", p.getString("title"));
             map.put("body", p.getString("body"));
             postsToInsert.add(map);
        }
        Post.insertMany(postsToInsert);

        // Cargar Comments (500)
        String commentsJson = fetchApi(client, "https://jsonplaceholder.typicode.com/comments");
        JSONArray commentArray = new JSONArray(commentsJson);
        List<Map<String, Object>> commentsToInsert = new ArrayList<>();
        
        for (int i = 0; i < commentArray.length(); i++) {
             JSONObject c = commentArray.getJSONObject(i);
             Map<String, Object> map = new HashMap<>();
             map.put("id", c.getInt("id"));
             map.put("post_id", c.getInt("postId"));
             map.put("author", c.getString("email"));
             map.put("body", c.getString("body"));
             commentsToInsert.add(map);
        }
        Comment.insertMany(commentsToInsert);

        System.out.println("  -> " + User.count() + " Users insertados.");
        System.out.println("  -> " + Post.count() + " Posts insertados.");
        System.out.println("  -> " + Comment.count() + " Comments insertados.");

        // Generar otros datos
        Profile.create(Map.of("user_id", 1, "bio", "Programador Java", "website", "https://github.com"));
        Tag javaTag = Tag.create(Map.of("name", "Java"));
        Tag ormTag = Tag.create(Map.of("name", "ORM"));
        
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 1, javaTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 1, ormTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 2, javaTag.id);
    }

    private static String fetchApi(HttpClient client, String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static void runTests() {
        assertOk("all()", User.all().size() == 10);
        assertOk("count()", Comment.count() == 500);
        assertOk("find()", Post.find(1).id == 1);
        
        // Relaciones
        User user1 = User.find(1);
        assertOk("hasMany()", user1.posts().size() > 0);
        assertOk("hasOne()", user1.profile().userId == 1);

        Post post1 = Post.find(1);
        assertOk("belongsTo()", post1.user().id == 1);
        assertOk("belongsToMany() limit tags", post1.tags().size() == 2);

        // HasManyThrough
        assertOk("hasManyThrough() User -> Comments", user1.comments().size() > 0);

        // Queries Complejas
        assertOk("whereLike()", User.query().whereLike("email", "%.biz").get().size() > 0);
        assertOk("whereGroup()", User.query().whereGroup(q -> q.where("age", ">", 10).orWhere("active", false)).get().size() == 10);
        
        // Paginators
        Paginator<Post> page = Post.paginate(2, 10);
        assertOk("paginate()", page.getData().size() == 10 && page.getCurrentPage() == 2);

        // Terminales nuevos
        assertOk("exists()", User.query().where("id", 1).exists());
        assertOk("doesntExist()", User.query().where("id", 999).doesntExist());
        assertOk("value()", User.query().where("id", 1).value("name").toString().length() > 0);
        assertOk("pluck() map", User.query().whereIn("id", List.of(1,2)).pluck("name", "id").size() == 2);

        // Increment / Decrement
        user1.age = 30;
        user1.save();
        user1.increment("age", 5);
        assertOk("increment()", User.find(1).age == 35);

        // Lifecycle Events
        EventModel.resetLog();
        EventModel ev = EventModel.create(Map.of("name", "ORM Test"));
        assertOk("Lifecycle Events (Insert)", EventModel.eventLog.containsAll(List.of("saving", "creating", "created", "saved")));
        assertOk("Event slug generation", "orm-test".equals(ev.slug));
        
        EventModel.resetLog();
        ev.name = "ORM Update";
        ev.save();
        assertOk("Lifecycle Events (Update)", EventModel.eventLog.containsAll(List.of("saving", "updating", "updated", "saved")));
        
        EventModel.resetLog();
        ev.delete();
        assertOk("Lifecycle Events (Delete)", EventModel.eventLog.containsAll(List.of("deleting", "deleted")));

        // withCount
        User uCount = User.query().where("id", 1).withCount("posts", "user_id").first();
        assertOk("withCount()", uCount.getCount("posts") >= 10);

        // SoftDeletes
        User user2 = User.find(2);
        user2.softDelete();
        assertOk("softDelete() deletes logically", User.find(2) == null);
        assertOk("trashed() flag", User.withTrashed().where("id", 2).first().trashed());
        user2.restore();
        assertOk("restore()", User.find(2) != null);
    }

    private static void assertOk(String testName, boolean condition) {
        if (condition) {
            System.out.println("  ✅ OK: " + testName);
        } else {
            System.err.println("  ❌ FAIL: " + testName);
            System.exit(1);
        }
    }
}
