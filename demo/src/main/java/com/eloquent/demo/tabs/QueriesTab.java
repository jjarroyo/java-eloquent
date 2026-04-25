package com.eloquent.demo.tabs;

import com.eloquent.demo.components.ResultDisplay;
import com.eloquent.demo.models.*;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

import java.util.*;

public class QueriesTab {

    public static Tab create() {
        Tab tab = new Tab("🔍 Queries");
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

        // ── where(col, val) ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("where(col, val)",
                "Filtra registros donde una columna sea igual a un valor.",
                "User.where(\"active\", true).get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().where("active", true).get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── where(col, op, val) ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("where(col, operator, val)",
                "Filtra con un operador personalizado (<, >, >=, <=, !=).",
                "User.where(\"age\", \">\", 25).get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().where("age", ">", 25).get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── orWhere() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("orWhere()",
                "Agrega una condición OR a la query.",
                "User.where(\"age\", \"<\", 25)\n    .orWhere(\"name\", \"Alice Johnson\")\n    .get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().where("age", "<", 25).orWhere("name", "Alice Johnson").get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── whereLike() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("whereLike()",
                "Busca registros con LIKE (patrones con %).",
                "User.query()\n    .whereLike(\"email\", \"%@example.com\")\n    .get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().query().whereLike("email", "%@example.com").get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── whereIn() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("whereIn()",
                "Busca registros cuyo campo esté dentro de una lista de valores.",
                "User.query()\n    .whereIn(\"id\", List.of(1, 2, 3))\n    .get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().query().whereIn("id", List.of(1, 2, 3)).get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── whereGroup() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("whereGroup()",
                "Agrupa condiciones en paréntesis para queries complejas.",
                "User.query()\n    .whereGroup(q -> q.where(\"age\", \">\", 20)\n        .orWhere(\"active\", false))\n    .get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().query()
                        .whereGroup(q -> q.where("age", ">", 20).orWhere("active", false)).get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── orderBy() + limit() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("orderBy() + limit()",
                "Ordena resultados y limita la cantidad de registros retornados.",
                "User.query()\n    .orderBy(\"age\", \"DESC\")\n    .limit(3).get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().query().orderBy("age", "DESC").limit(3).get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── select() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("select(columns)",
                "Selecciona solo columnas específicas en vez de SELECT *.",
                "User.query()\n    .select(\"id\", \"name\", \"email\")\n    .limit(5).get();",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().query().select("id", "name", "email").limit(5).get();
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── raw() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("raw(sql)",
                "Ejecuta una consulta SQL directa con parámetros.",
                "User.raw(\"SELECT * FROM users WHERE age > ?\", 25);",
                () -> { long t = System.currentTimeMillis(); try {
                    var users = new User().raw("SELECT * FROM users WHERE age > ?", 25);
                    d.showTable(toMaps(users), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── toSql() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("toSql()",
                "Muestra el SQL generado por el QueryBuilder sin ejecutar.",
                "String sql = User.where(\"active\", true)\n    .where(\"age\", \">\", 20)\n    .orderBy(\"name\")\n    .toSql();",
                () -> { long t = System.currentTimeMillis(); try {
                    String sql = new User().where("active", true)
                        .where("age", ">", 20).orderBy("name").toSql();
                    d.showMessage("SQL generado:\n" + sql, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }
    }

    private static List<Map<String, Object>> toMaps(List<User> users) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (User u : users) rows.add(u.toMap());
        return rows;
    }
}
