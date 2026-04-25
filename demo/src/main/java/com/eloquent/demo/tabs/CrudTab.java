package com.eloquent.demo.tabs;

import com.eloquent.demo.components.ResultDisplay;
import com.eloquent.demo.models.*;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

import java.util.*;

/**
 * Tab demonstrating CRUD operations using the new Instance-based syntax.
 */
public class CrudTab {

    public static Tab create() {
        Tab tab = new Tab("📋 CRUD");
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

        // ── all() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("all()",
                "Obtiene todos los registros usando una instancia (sin métodos estáticos en el modelo).",
                "List<User> users = new User().all();",
                () -> {
                    long t = System.currentTimeMillis();
                    try {
                        // 🚀 NUEVA SINTAXIS: new User().all()
                        var users = new User().all();
                        var rows = usersToMaps(users);
                        d.showTable(rows, System.currentTimeMillis() - t);
                    } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); }
                });
            content.getChildren().addAll(card, d);
        }

        // ── find(id) ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("find(id)",
                "Busca un registro por su clave primaria usando una instancia.",
                "User user = new User().find(1);",
                () -> {
                    long t = System.currentTimeMillis();
                    try {
                        // 🚀 NUEVA SINTAXIS: new User().find(1)
                        User user = new User().find(1);
                        if (user != null) d.showRecord(user.toMap(), System.currentTimeMillis() - t);
                        else d.showMessage("null — usuario no encontrado", System.currentTimeMillis() - t);
                    } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); }
                });
            content.getChildren().addAll(card, d);
        }

        // ── findOrFail(id) ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("findOrFail(id)",
                "Busca por ID o lanza excepción. Probamos con ID=999.",
                "User user = new User().findOrFail(999);",
                () -> {
                    long t = System.currentTimeMillis();
                    try {
                        // 🚀 NUEVA SINTAXIS: new User().findOrFail(999)
                        User user = new User().findOrFail(999);
                        d.showRecord(user.toMap(), System.currentTimeMillis() - t);
                    } catch (Exception e) {
                        d.showSuccess("Excepción capturada: " + e.getClass().getSimpleName() + " — " + e.getMessage(), System.currentTimeMillis() - t);
                    }
                });
            content.getChildren().addAll(card, d);
        }

        // ── where() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("where()",
                "Filtra registros usando la instancia como punto de entrada.",
                "List<User> active = new User().where(\"active\", true).get();",
                () -> {
                    long t = System.currentTimeMillis();
                    try {
                        // 🚀 NUEVA SINTAXIS: new User().where(...)
                        var users = new User().where("active", true).get();
                        d.showTable(usersToMaps(users), System.currentTimeMillis() - t);
                    } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); }
                });
            content.getChildren().addAll(card, d);
        }

        // ── save() insert/update ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("save()",
                "Persistencia estándar (esto ya funcionaba antes).",
                "User u = new User();\nu.name = \"Nuevo\";\nu.save();",
                () -> {
                    long t = System.currentTimeMillis();
                    try {
                        User user = new User();
                        user.name = "Test " + (int)(Math.random()*100);
                        user.save();
                        d.showSuccess("Instancia guardada con ID: " + user.id, System.currentTimeMillis() - t);
                    } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); }
                });
            content.getChildren().addAll(card, d);
        }
    }

    private static List<Map<String, Object>> usersToMaps(List<User> users) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (User u : users) rows.add(u.toMap());
        return rows;
    }
}
