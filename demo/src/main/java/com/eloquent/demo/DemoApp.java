package com.eloquent.demo;

import com.eloquent.connection.DB;
import com.eloquent.connection.DatabaseConfig;
import com.eloquent.demo.models.*;
import com.eloquent.demo.tabs.*;
import com.eloquent.schema.Schema;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.*;

/**
 * JavaEloquent ORM — Interactive Visual Demo
 *
 * This version uses the new INSTANCE-BASED query syntax (new Model().all())
 * which allows models to be clean POJOs without static boilerplate.
 */
public class DemoApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        initDatabase();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        root.setTop(createHeader());

        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("tab-pane");
        tabPane.getTabs().addAll(
            CrudTab.create(),
            QueriesTab.create(),
            RelationsTab.create(),
            PaginationTab.create(),
            LifecycleTab.create(),
            UtilsTab.create()
        );
        root.setCenter(tabPane);
        root.setBottom(createStatusBar());

        Scene scene = new Scene(root, 1000, 720);
        scene.getStylesheets().add(
            getClass().getResource("/styles/demo.css").toExternalForm()
        );

        primaryStage.setTitle("JavaEloquent ORM — Interactive Demo");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    @Override
    public void stop() { DB.close(); }

    private HBox createHeader() {
        HBox header = new HBox(14);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label title = new Label("🔷  JavaEloquent ORM");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("Interactive Demo — Laravel-style ORM for Java");
        subtitle.getStyleClass().add("header-subtitle");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label("SQLite In-Memory");
        badge.getStyleClass().add("header-badge");

        Label version = new Label("v1.0.0");
        version.getStyleClass().add("header-subtitle");

        header.getChildren().addAll(titleBox, spacer, badge, version);
        return header;
    }

    private HBox createStatusBar() {
        HBox statusBar = new HBox(20);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);

        long users    = new User().count();
        long posts    = new Post().count();
        long comments = new Comment().count();

        Label status = new Label(
            "📊 Datos cargados: " + users + " Users  |  " + posts + " Posts  |  " + comments + " Comments  |  Base de datos: SQLite :memory:"
        );
        status.getStyleClass().add("status-text");
        statusBar.getChildren().add(status);
        return statusBar;
    }

    private void initDatabase() {
        DB.configure(DatabaseConfig.sqlite(":memory:"));
        createSchemas();
        loadSampleData();
    }

    private void createSchemas() {
        Schema.create("users", table -> {
            table.id(); table.string("name"); table.string("email");
            table.integer("age"); table.boolean_("active").defaultValue(true);
            table.string("password").nullable(); table.timestamps(); table.softDeletes();
        });
        Schema.create("posts", table -> {
            table.id(); table.integer("user_id"); table.string("title");
            table.text("body"); table.boolean_("published").defaultValue(true); table.timestamps();
        });
        Schema.create("comments", table -> {
            table.id(); table.integer("post_id"); table.string("author");
            table.text("body"); table.timestamps();
        });
        Schema.create("tags", table -> { table.id(); table.string("name"); });
        Schema.create("post_tag", table -> { table.id(); table.integer("post_id"); table.integer("tag_id"); });
        Schema.create("profiles", table -> {
            table.id(); table.integer("user_id"); table.string("bio"); table.string("website");
        });
        Schema.create("event_test", table -> {
            table.id(); table.string("name").nullable(); table.string("slug").nullable();
        });
    }

    private void loadSampleData() {
        // Users
        new User().insertMany(List.of(
            Map.of("name", "Alice Johnson",  "email", "alice@example.com",  "age", 28, "active", true),
            Map.of("name", "Bob Smith",      "email", "bob@example.com",    "age", 35, "active", true),
            Map.of("name", "Carlos García",  "email", "carlos@example.com", "age", 22, "active", true),
            Map.of("name", "Diana López",    "email", "diana@example.com",  "age", 31, "active", false),
            Map.of("name", "Eve Williams",   "email", "eve@example.com",    "age", 27, "active", true),
            Map.of("name", "Frank Brown",    "email", "frank@example.com",  "age", 42, "active", true),
            Map.of("name", "Grace Chen",     "email", "grace@example.com",  "age", 19, "active", false),
            Map.of("name", "Henry Davis",    "email", "henry@example.com",  "age", 38, "active", true),
            Map.of("name", "Iris Kim",       "email", "iris@example.com",   "age", 25, "active", true),
            Map.of("name", "Jack Wilson",    "email", "jack@example.com",   "age", 33, "active", true)
        ));

        // Posts
        String[] titles = { "Getting Started with JavaEloquent", "Advanced Query Building",
            "Understanding Relationships", "Pagination Made Easy", "Lifecycle Hooks Deep Dive",
            "Schema Builder Guide", "Soft Deletes Tutorial", "Bulk Operations Performance",
            "Migration from Hibernate", "JavaEloquent vs JPA", "Building REST APIs",
            "Testing with ORM", "Custom Query Scopes", "Database Optimization Tips",
            "Working with Timestamps", "Many-to-Many Relations", "Error Handling Best Practices",
            "Deploy to Production", "Contributing to JavaEloquent", "Roadmap and Future" };
        List<Map<String, Object>> postList = new ArrayList<>();
        for (int i = 0; i < titles.length; i++)
            postList.add(Map.of("user_id", (i % 10) + 1, "title", titles[i],
                "body", "Content for: " + titles[i], "published", true));
        new Post().insertMany(postList);

        // Comments
        String[] authors = {"reader1@mail.com", "dev@mail.com", "java_fan@mail.com", "ormuser@mail.com", "coder@mail.com"};
        List<Map<String, Object>> commentList = new ArrayList<>();
        for (int i = 0; i < 30; i++)
            commentList.add(Map.of("post_id", (i % 20) + 1, "author", authors[i % 5], "body", "Comment #" + (i + 1)));
        new Comment().insertMany(commentList);

        // Profiles
        new Profile().create(Map.of("user_id", 1, "bio", "Full-stack Java Developer", "website", "https://github.com/alice"));
        new Profile().create(Map.of("user_id", 2, "bio", "Backend Engineer", "website", "https://bobsmith.dev"));
        new Profile().create(Map.of("user_id", 3, "bio", "Open Source Contributor", "website", "https://carlos.dev"));

        // Tags & Pivot
        Tag javaTag = new Tag().create(Map.of("name", "Java"));
        Tag ormTag  = new Tag().create(Map.of("name", "ORM"));
        Tag sqlTag  = new Tag().create(Map.of("name", "SQL"));
        Tag tutTag  = new Tag().create(Map.of("name", "Tutorial"));

        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 1, javaTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 1, ormTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 2, javaTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 2, sqlTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 3, ormTag.id);
        DB.rawExec("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 3, tutTag.id);
    }

    public static void main(String[] args) { launch(args); }
}
