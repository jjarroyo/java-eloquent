package com.eloquent.demo.tabs;

import com.eloquent.demo.components.ResultDisplay;
import com.eloquent.demo.models.*;
import com.eloquent.pagination.Paginator;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

import java.util.*;

public class PaginationTab {

    public static Tab create() {
        Tab tab = new Tab("📄 Pagination");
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

        // ── paginate() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("paginate(page, perPage)",
                "Obtiene una página de resultados con metadata de paginación.",
                "Paginator<User> page = User.paginate(1, 3);",
                () -> { long t = System.currentTimeMillis(); try {
                    Paginator<User> page = new User().paginate(1, 3);
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (User u : page.getData()) rows.add(u.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── paginate() page 2 ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("paginate() — Página 2",
                "Obtiene la segunda página con 3 registros por página.",
                "Paginator<User> page = User.paginate(2, 3);",
                () -> { long t = System.currentTimeMillis(); try {
                    Paginator<User> page = new User().paginate(2, 3);
                    List<Map<String, Object>> rows = new ArrayList<>();
                    for (User u : page.getData()) rows.add(u.toMap());
                    d.showTable(rows, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── first() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("first()",
                "Obtiene el primer registro de la tabla.",
                "User first = User.first();",
                () -> { long t = System.currentTimeMillis(); try {
                    User first = new User().first();
                    if (first != null) d.showRecord(first.toMap(), System.currentTimeMillis() - t);
                    else d.showMessage("No hay registros", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── last() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("last()",
                "Obtiene el último registro de la tabla.",
                "User last = User.last();",
                () -> { long t = System.currentTimeMillis(); try {
                    User last = new User().last();
                    if (last != null) d.showRecord(last.toMap(), System.currentTimeMillis() - t);
                    else d.showMessage("No hay registros", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── count() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("count()",
                "Cuenta registros, opcionalmente con filtros.",
                "long total = User.count();\nlong activos = User.where(\"active\", true).count();",
                () -> { long t = System.currentTimeMillis(); try {
                    long total = new User().count();
                    long active = new User().where("active", true).count();
                    long posts = new Post().count();
                    long comments = new Comment().count();
                    d.showMessage(
                        "📊 Conteos:\n  • Users total:   " + total +
                        "\n  • Users activos: " + active +
                        "\n  • Posts:         " + posts +
                        "\n  • Comments:      " + comments,
                        System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── exists() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("exists() / doesntExist()",
                "Verifica si existen registros que cumplan una condición.",
                "boolean exists = User.where(\"id\", 1).exists();\nboolean no = User.where(\"id\", 999).doesntExist();",
                () -> { long t = System.currentTimeMillis(); try {
                    boolean exists = new User().where("id", 1).exists();
                    boolean doesntExist = new User().where("id", 999).doesntExist();
                    d.showMessage("exists(id=1):        " + exists + "\ndoesntExist(id=999): " + doesntExist,
                        System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── value() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("value(column)",
                "Obtiene el valor de una sola columna del primer resultado.",
                "Object name = User.query()\n    .where(\"id\", 1)\n    .value(\"name\");",
                () -> { long t = System.currentTimeMillis(); try {
                    Object name = new User().query().where("id", 1).value("name");
                    d.showMessage("Valor obtenido: \"" + name + "\"", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── pluck() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("pluck(value, key)",
                "Obtiene un Map con clave→valor de los resultados.",
                "Map<Object, Object> names = User.query()\n    .whereIn(\"id\", List.of(1,2,3))\n    .pluck(\"name\", \"id\");",
                () -> { long t = System.currentTimeMillis(); try {
                    Map<Object, Object> result = new User().query()
                        .whereIn("id", List.of(1, 2, 3)).pluck("name", "id");
                    StringBuilder sb = new StringBuilder("Resultado pluck:\n");
                    result.forEach((k, v) -> sb.append("  ID ").append(k).append(" → ").append(v).append("\n"));
                    d.showMessage(sb.toString(), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }
    }
}
