package com.eloquent.demo.tabs;

import com.eloquent.demo.components.ResultDisplay;
import com.eloquent.demo.models.*;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

import java.util.*;

public class LifecycleTab {

    public static Tab create() {
        Tab tab = new Tab("⚡ Lifecycle");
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

        // ── Lifecycle Events: Create ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("Lifecycle Events — Create",
                "Al crear un registro: saving → creating → created → saved.",
                "EventModel.resetLog();\nEventModel ev = EventModel.create(\n    Map.of(\"name\", \"ORM Test\")\n);",
                () -> { long t = System.currentTimeMillis(); try {
                    EventModel.resetLog();
                    new EventModel().create(Map.of("name", "ORM Test"));
                    d.showList("Eventos disparados al crear:", new ArrayList<>(EventModel.eventLog), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── Lifecycle Events: Update ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("Lifecycle Events — Update",
                "Al actualizar: saving → updating → updated → saved.",
                "EventModel ev = EventModel.find(id);\nev.name = \"Changed\";\nev.save();",
                () -> { long t = System.currentTimeMillis(); try {
                    EventModel ev = new EventModel().create(Map.of("name", "Update Test"));
                    EventModel.resetLog();
                    ev.name = "Updated Name";
                    ev.save();
                    d.showList("Eventos disparados al actualizar:", new ArrayList<>(EventModel.eventLog), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── Lifecycle Events: Delete ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("Lifecycle Events — Delete",
                "Al eliminar: deleting → deleted.",
                "ev.delete();",
                () -> { long t = System.currentTimeMillis(); try {
                    EventModel ev = new EventModel().create(Map.of("name", "Delete Test"));
                    EventModel.resetLog();
                    ev.delete();
                    d.showList("Eventos disparados al eliminar:", new ArrayList<>(EventModel.eventLog), System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── Slug auto-generation ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("Hook personalizado — Auto Slug",
                "El hook onCreating() genera automáticamente un slug a partir del nombre.",
                "EventModel ev = new EventModel().create(\n    Map.of(\"name\", \"Mi Evento Especial\")\n);\n// ev.slug → \"mi-evento-especial\"",
                () -> { long t = System.currentTimeMillis(); try {
                    EventModel ev = new EventModel().create(Map.of("name", "Mi Evento Especial"));
                    d.showMessage("Nombre: " + ev.name + "\nSlug generado: " + ev.slug, System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── SoftDelete ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("softDelete()",
                "Elimina un registro lógicamente (marca deleted_at).",
                "User user = User.find(2);\nuser.softDelete();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User().find(2);
                    if (user == null) {
                        User trashed = (User) new User().withTrashed().where("id", 2).first();
                        if (trashed != null) { trashed.restore(); user = new User().find(2); }
                    }
                    if (user != null) {
                        user.softDelete();
                        User check = new User().find(2);
                        d.showSuccess("softDelete() ejecutado\nUser.find(2) después: " + (check == null ? "null ✅ (eliminado lógicamente)" : "aún visible"),
                            System.currentTimeMillis() - t);
                    } else d.showMessage("No se encontró usuario con ID 2", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── withTrashed() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("withTrashed()",
                "Incluye registros eliminados lógicamente en la consulta.",
                "User user = User.withTrashed()\n    .where(\"id\", 2).first();",
                () -> { long t = System.currentTimeMillis(); try {
                    User trashed = (User) new User().withTrashed().where("id", 2).first();
                    if (trashed != null) {
                        Map<String, Object> map = new LinkedHashMap<>(trashed.toMap());
                        map.put("trashed()", trashed.trashed());
                        d.showRecord(map, System.currentTimeMillis() - t);
                    } else d.showMessage("No se encontró usuario con ID 2", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── restore() ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("restore()",
                "Restaura un registro eliminado lógicamente.",
                "User user = User.withTrashed()\n    .where(\"id\", 2).first();\nuser.restore();",
                () -> { long t = System.currentTimeMillis(); try {
                    User trashed = (User) new User().withTrashed().where("id", 2).first();
                    if (trashed != null) {
                        trashed.restore();
                        User recovered = new User().find(2);
                        d.showSuccess("restore() ejecutado\nUser.find(2): " + (recovered != null ? recovered.name + " ✅ recuperado" : "null"),
                            System.currentTimeMillis() - t);
                    } else d.showMessage("No hay usuario eliminado con ID 2", System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }

        // ── Timestamps ──
        {
            ResultDisplay d = new ResultDisplay();
            var card = ResultDisplay.createExampleCard("HasTimestamps — Auto Timestamps",
                "created_at y updated_at se asignan automáticamente con save().",
                "User user = new User();\nuser.name = \"Timestamp Test\";\nuser.save();",
                () -> { long t = System.currentTimeMillis(); try {
                    User user = new User();
                    user.name = "Timestamp Test"; user.email = "ts@test.com"; user.age = 25; user.active = true;
                    user.save();
                    d.showMessage("Usuario creado con ID: " + user.id + "\ncreated_at: " + user.createdAt + "\nupdated_at: " + user.updatedAt,
                        System.currentTimeMillis() - t);
                } catch (Exception e) { d.showError(e.getMessage(), System.currentTimeMillis() - t); } });
            content.getChildren().addAll(card, d);
        }
    }
}
