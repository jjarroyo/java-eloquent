package com.eloquent.demo.components;

import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.util.*;

/**
 * Reusable component that displays ORM operation results
 * as a styled table, single record, or text message.
 */
public class ResultDisplay extends VBox {

    private final VBox contentArea;
    private final Label statusLabel;

    public ResultDisplay() {
        getStyleClass().add("result-container");
        setSpacing(8);
        setVisible(false);
        setManaged(false);

        statusLabel = new Label();
        statusLabel.getStyleClass().add("result-meta");

        contentArea = new VBox(6);
        getChildren().addAll(statusLabel, contentArea);
    }

    /** Show a table of results from a list of maps */
    public void showTable(List<Map<String, Object>> rows, long elapsedMs) {
        contentArea.getChildren().clear();

        if (rows == null || rows.isEmpty()) {
            showMessage("📭 Sin resultados", elapsedMs);
            return;
        }

        // Extract column names from first row
        List<String> columns = new ArrayList<>(rows.get(0).keySet());

        TableView<Map<String, Object>> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setMaxHeight(Math.min(50 + rows.size() * 32, 350));
        table.setMinHeight(100);

        for (String col : columns) {
            TableColumn<Map<String, Object>, String> tc = new TableColumn<>(col);
            tc.setCellValueFactory(data -> {
                Object val = data.getValue().get(col);
                return new SimpleStringProperty(val == null ? "null" : String.valueOf(val));
            });
            tc.setMinWidth(60);
            table.getColumns().add(tc);
        }

        ObservableList<Map<String, Object>> data = FXCollections.observableArrayList(rows);
        table.setItems(data);

        statusLabel.setText("✅ " + rows.size() + " registro(s) — " + elapsedMs + "ms");
        statusLabel.getStyleClass().setAll("result-success");

        contentArea.getChildren().add(table);
        animateIn();
    }

    /** Show a single record as key-value pairs */
    public void showRecord(Map<String, Object> record, long elapsedMs) {
        if (record == null) {
            showMessage("📭 Registro no encontrado (null)", elapsedMs);
            return;
        }
        showTable(List.of(record), elapsedMs);
    }

    /** Show a text message result */
    public void showMessage(String message, long elapsedMs) {
        contentArea.getChildren().clear();

        Label label = new Label(message);
        label.getStyleClass().add("result-text");
        label.setWrapText(true);
        label.setPadding(new Insets(4));

        statusLabel.setText("⏱ " + elapsedMs + "ms");
        statusLabel.getStyleClass().setAll("result-meta");

        contentArea.getChildren().add(label);
        animateIn();
    }

    /** Show a success message */
    public void showSuccess(String message, long elapsedMs) {
        contentArea.getChildren().clear();

        Label label = new Label("✅ " + message);
        label.getStyleClass().add("result-success");
        label.setWrapText(true);

        statusLabel.setText("⏱ " + elapsedMs + "ms");
        statusLabel.getStyleClass().setAll("result-meta");

        contentArea.getChildren().add(label);
        animateIn();
    }

    /** Show an error message */
    public void showError(String error, long elapsedMs) {
        contentArea.getChildren().clear();

        Label label = new Label("❌ Error: " + error);
        label.getStyleClass().add("result-error");
        label.setWrapText(true);

        statusLabel.setText("⏱ " + elapsedMs + "ms");
        statusLabel.getStyleClass().setAll("result-meta");

        contentArea.getChildren().add(label);
        animateIn();
    }

    /** Show a list of text items (e.g. event logs) */
    public void showList(String title, List<String> items, long elapsedMs) {
        contentArea.getChildren().clear();

        Label header = new Label(title);
        header.getStyleClass().add("result-header");

        VBox list = new VBox(3);
        for (int i = 0; i < items.size(); i++) {
            Label item = new Label("  " + (i + 1) + ". " + items.get(i));
            item.getStyleClass().add("result-text");
            list.getChildren().add(item);
        }

        statusLabel.setText("✅ " + items.size() + " elemento(s) — " + elapsedMs + "ms");
        statusLabel.getStyleClass().setAll("result-success");

        contentArea.getChildren().addAll(header, list);
        animateIn();
    }

    /** Clear display */
    public void clear() {
        contentArea.getChildren().clear();
        setVisible(false);
        setManaged(false);
    }

    private void animateIn() {
        setVisible(true);
        setManaged(true);
        setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(250), this);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    // ── Builder helpers for creating example cards ──

    /**
     * Creates a styled example card with a run button.
     */
    public static VBox createExampleCard(String title, String description,
                                          String code, Runnable onRun) {
        VBox card = new VBox(10);
        card.getStyleClass().add("example-card");
        card.setPadding(new Insets(16));

        // Title row
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("example-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button runBtn = new Button("▶  Probar");
        runBtn.getStyleClass().add("btn-run");
        runBtn.setOnAction(e -> onRun.run());

        titleRow.getChildren().addAll(titleLabel, spacer, runBtn);

        // Description
        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("example-description");
        descLabel.setWrapText(true);

        // Code block
        HBox codeBlock = new HBox();
        codeBlock.getStyleClass().add("code-block");
        Text codeText = new Text(code);
        codeText.getStyleClass().add("code-text");
        TextFlow codeFlow = new TextFlow(codeText);
        codeBlock.getChildren().add(codeFlow);

        card.getChildren().addAll(titleRow, descLabel, codeBlock);
        return card;
    }

    /**
     * Creates an example card that includes a ResultDisplay below it.
     * Returns the card container and the ResultDisplay for the caller to use.
     */
    public static ExampleCardWithResult createExampleWithResult(
            String title, String description, String code, Runnable onRun) {

        ResultDisplay display = new ResultDisplay();
        VBox card = createExampleCard(title, description, code, onRun);
        
        VBox wrapper = new VBox(8);
        wrapper.getChildren().addAll(card, display);
        
        return new ExampleCardWithResult(wrapper, display);
    }

    /** Simple holder for card + result display pair */
    public record ExampleCardWithResult(VBox container, ResultDisplay display) {}
}
