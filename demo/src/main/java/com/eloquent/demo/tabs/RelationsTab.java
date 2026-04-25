package com.eloquent.demo.tabs;

import com.eloquent.demo.components.ResultDisplay;
import com.eloquent.demo.models.*;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

import java.util.*;

public class RelationsTab {

    public static Tab create() {
        Tab tab = new Tab("🔗 Relations");
        tab.setClosable(false);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20, 24, 20, 24));
        buildCards(content);

        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent;");
        tab.setContent(sp);
        return tab;
    }

    private static void buildCards(VBox content) {

        // ── hasMany() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("hasMany()",
                "Un User tiene muchos Posts. Obtiene todos los posts del usuario 1.",
                "User user = User.find(1);\nList<Post> posts = user.posts();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(1);
                    List<Post> posts = user.posts();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (Post p : posts) rows.add(p.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── hasOne() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("hasOne()",
                "Un User tiene un Profile. Relación uno a uno.",
                "User user = User.find(1);\nProfile profile = user.profile();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(1);
                    Profile profile = user.profile();
                    if (profile != null) d.showRecord(profile.toMap(), System.currentTimeMillis() - t);
                    else d.showMessage("Este usuario no tiene perfil asignado", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── belongsTo() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("belongsTo()",
                "Un Post pertenece a un User. Relación inversa.",
                "Post post = Post.find(1);\nUser author = post.user();",
                () -> { long t = System.currentTimeMillis(); try {
                    Post post = new Post().find(1);
                    User author = post.user();
                    if (author != null) d.showRecord(author.toMap(), System.currentTimeMillis() - t);
                    else d.showMessage("Post sin autor asociado", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── belongsToMany() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("belongsToMany()",
                "Un Post puede tener muchos Tags y viceversa (tabla pivot post_tag).",
                "Post post = Post.find(1);\nList<Tag> tags = post.tags();",
                () -> { long t = System.currentTimeMillis(); try {
                    Post post = new Post().find(1);
                    List<Tag> tags = post.tags();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (Tag tag : tags) rows.add(tag.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── hasManyThrough() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("hasManyThrough()",
                "User → Posts → Comments. Obtiene todos los comentarios a través de sus posts.",
                "User user = User.find(1);\nList<Comment> comments = user.comments();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(1);
                    List<Comment> comments = user.comments();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (Comment c : comments) rows.add(c.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── withCount() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("withCount()",
                "Agrega el conteo de la relación como campo virtual al resultado.",
                "User user = User.query()\n    .where(\"id\", 1)\n    .withCount(\"posts\", \"user_id\")\n    .first();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().query()
                        .where("id", 1).withCount("posts", "user_id").first();
                    if (user != null) {
                        Map<String, Object> map = new LinkedHashMap<>(user.toMap());
                        map.put("posts_count", user.getCount("posts"));
                        d.showRecord(map, System.currentTimeMillis() - t);
                    } else d.showMessage("Usuario no encontrado", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── has() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("has()",
                "Filtra los Usuarios que tengan al menos un Post.",
                "List<User> users = User.query()\n    .has(\"posts\", \"user_id\")\n    .get();",
                () -> { long t = System.currentTimeMillis(); try {
                    List<User> users = new User().query().has("posts", "user_id").get();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (User u : users) rows.add(u.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── whereHas() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("whereHas()",
                "Filtra Usuarios que tengan Posts que estén publicados.",
                "List<User> users = User.query()\n    .whereHas(\"posts\", \"user_id\", q -> q.where(\"published\", true))\n    .get();",
                () -> { long t = System.currentTimeMillis(); try {
                    List<User> users = new User().query()
                        .whereHas("posts", "user_id", q -> q.where("published", true)).get();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (User u : users) rows.add(u.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── Inverse: Comment → Post ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("belongsTo() — Comment → Post",
                "Un Comment pertenece a un Post. Navegación inversa de hasMany.",
                "Comment c = Comment.find(1);\nPost post = c.post();",
                () -> { long t = System.currentTimeMillis(); try {
                    Comment comment = new Comment().find(1);
                    if (comment != null) {
                        Post post = comment.post();
                        if (post != null) d.showRecord(post.toMap(), System.currentTimeMillis() - t);
                        else d.showMessage("Comment sin post asociado", System.currentTimeMillis() - t);
                    } else d.showMessage("Comment no encontrado", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }
    }
}
