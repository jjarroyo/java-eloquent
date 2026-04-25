package com.eloquent.demo.tabs;

import com.eloquent.demo.components.ResultDisplay;
import com.eloquent.demo.models.*;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

import java.util.*;

public class UtilsTab {

    public static Tab create() {
        Tab tab = new Tab("🛠 Utils");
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

        // ── toMap() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("toMap()",
                "Convierte un modelo a Map. Excluye campos @Hidden (como password).",
                "User user = User.find(1);\nMap<String, Object> map = user.toMap();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(1);
                    Map<String, Object> map = user.toMap();
                    StringBuilder sb = new StringBuilder("Campos en toMap():\n");
                    map.forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append("\n"));
                    sb.append("\n  ⚠ 'password' está @Hidden y NO aparece");
                    d.showMessage(sb.toString(), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── increment() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("increment(field, amount)",
                "Incrementa un campo numérico atómicamente.",
                "User user = User.find(1);\nuser.increment(\"age\", 5);",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(1);
                    int before = user.age;
                    user.increment("age", 5);
                    User after = new User().find(1);
                    d.showSuccess("increment(\"age\", 5)\nAntes: " + before + " → Después: " + after.age, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── decrement() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("decrement(field, amount)",
                "Decrementa un campo numérico atómicamente.",
                "User user = User.find(1);\nuser.decrement(\"age\", 3);",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(1);
                    int before = user.age;
                    user.decrement("age", 3);
                    User after = new User().find(1);
                    d.showSuccess("decrement(\"age\", 3)\nAntes: " + before + " → Después: " + after.age, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── firstOrCreate() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("firstOrCreate(search, attrs)",
                "Busca un registro o lo crea si no existe.",
                "User user = User.firstOrCreate(\n    Map.of(\"email\", \"unique@test.com\"),\n    Map.of(\"name\", \"UniqueUser\", \"age\", 30)\n);",
                () -> { long t = System.currentTimeMillis(); try {
                    String email = "unique" + (int)(Math.random()*1000) + "@test.com";
                    User user = new User().firstOrCreate(Map.of("email", email), Map.of("name", "UniqueUser", "age", 30, "active", true));
                    User second = new User().firstOrCreate(Map.of("email", email), Map.of("name", "Should Not Create", "age", 99, "active", true));
                    d.showSuccess("1ra llamada: creó ID " + user.id + " con email " + email +
                        "\n2da llamada: encontró existente ID " + second.id + " (no creó nuevo)",
                        System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── updateOrCreate() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("updateOrCreate(search, values)",
                "Busca y actualiza, o crea si no existe.",
                "User user = User.updateOrCreate(\n    Map.of(\"email\", \"upsert@test.com\"),\n    Map.of(\"name\", \"Upserted\", \"age\", 40)\n);",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().updateOrCreate(
                        Map.of("email", "upsert@test.com"),
                        Map.of("name", "Upserted " + (int)(Math.random()*100), "age", 40, "active", true));
                    d.showSuccess("updateOrCreate:\nID: " + user.id + " | Nombre: " + user.name + " | Email: " + user.email,
                        System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── insertMany() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("insertMany(rows)",
                "Inserta múltiples registros en una sola operación.",
                "int inserted = User.insertMany(List.of(\n    Map.of(\"name\",\"Batch1\", ...),\n    Map.of(\"name\",\"Batch2\", ...)\n));",
                () -> { long t = System.currentTimeMillis(); try {
                    long beforeCount = new User().count();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (int i = 1; i <= 5; i++) {
                        rows.add(Map.of("name", "Batch_" + i, "email", "batch" + i + "@test.com", "age", 20 + i, "active", true));
                    }
                    int inserted = new User().insertMany(rows);
                    long afterCount = new User().count();
                    d.showSuccess("insertMany() → " + inserted + " registros\nAntes: " + beforeCount + " → Después: " + afterCount,
                        System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── Schema reference ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("Schema.create() — Referencia",
                "Cómo se definen las tablas con el Schema Builder.",
                "Schema.create(\"users\", table -> {\n    table.id();\n    table.string(\"name\");\n    table.integer(\"age\");\n    table.timestamps();\n    table.softDeletes();\n});",
                () -> { long t = System.currentTimeMillis();
                    d.showMessage(
                        "📋 Schema Builder — Tipos disponibles:\n\n" +
                        "  table.id()            → INTEGER PRIMARY KEY AUTO\n" +
                        "  table.string(name)    → TEXT/VARCHAR\n" +
                        "  table.integer(name)   → INTEGER\n" +
                        "  table.text(name)      → TEXT (largo)\n" +
                        "  table.boolean_(name)  → BOOLEAN/INTEGER\n" +
                        "  table.timestamps()    → created_at + updated_at\n" +
                        "  table.softDeletes()   → deleted_at\n" +
                        "  .nullable()           → permite NULL\n" +
                        "  .defaultValue(val)    → valor por defecto",
                        System.currentTimeMillis() - t);
                });
            content.getChildren().addAll(card, d);
        }
    }
}
