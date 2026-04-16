package com.banking.ui;

import com.banking.db.DBConnection;
import com.banking.service.ExportService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class MainUI extends Application {

    private final ExportService exportService = new ExportService();

    @Override
    public void start(Stage stage) {

        // ── Header ──
        Label appTitle = new Label("Banking Export App");
        appTitle.setStyle("""
                -fx-font-size: 22px;
                -fx-font-weight: bold;
                -fx-text-fill: white;
                """);

        Label appSub = new Label("Export your tables to Excel easily");
        appSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #b0bec5;");

        VBox header = new VBox(5, appTitle, appSub);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(25, 20, 20, 20));
        header.setStyle("-fx-background-color: #1a237e;");

        // ── Database selector ──
        Label dbLabel = new Label("Select Database");
        dbLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #37474f;");

        ComboBox<String> dbCombo = new ComboBox<>();
        dbCombo.setMaxWidth(Double.MAX_VALUE);
        dbCombo.setPromptText("Choose a database...");
        dbCombo.setStyle("""
                -fx-font-size: 13px;
                -fx-background-radius: 8;
                """);

        // ── Tables section ──
        Label tableLabel = new Label("Select Tables");
        tableLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #37474f;");

        VBox tableBox = new VBox(8);

        // ── Status ──
        Label statusLabel = new Label("");
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-font-size: 13px;");

        // ── Button ──
        Button btnExport = new Button("Generate Excel");
        btnExport.setMaxWidth(Double.MAX_VALUE);
        btnExport.setStyle("""
                -fx-background-color: #1a237e;
                -fx-text-fill: white;
                -fx-font-size: 14px;
                -fx-font-weight: bold;
                -fx-padding: 10 0;
                -fx-background-radius: 8;
                -fx-cursor: hand;
                """);

        btnExport.setOnMouseEntered(e -> btnExport.setStyle("""
                -fx-background-color: #283593;
                -fx-text-fill: white;
                -fx-font-size: 14px;
                -fx-font-weight: bold;
                -fx-padding: 10 0;
                -fx-background-radius: 8;
                -fx-cursor: hand;
                """));

        btnExport.setOnMouseExited(e -> btnExport.setStyle("""
                -fx-background-color: #1a237e;
                -fx-text-fill: white;
                -fx-font-size: 14px;
                -fx-font-weight: bold;
                -fx-padding: 10 0;
                -fx-background-radius: 8;
                -fx-cursor: hand;
                """));

        // ── Load databases ──
        try (Connection conn = DBConnection.getConnection()) {
            List<String> databases = exportService.getAllDatabases(conn);
            dbCombo.getItems().addAll(databases);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ── Load tables when DB selected ──
        dbCombo.setOnAction(e -> {
            tableBox.getChildren().clear();
            String selectedDB = dbCombo.getValue();
            if (selectedDB == null) return;

            try (Connection conn = DBConnection.getConnection()) {
                List<String> tables = exportService.getTables(conn, selectedDB);
                for (String table : tables) {
                    CheckBox cb = new CheckBox(table);
                    cb.setSelected(true);
                    cb.setStyle("""
                            -fx-font-size: 13px;
                            -fx-text-fill: #263238;
                            -fx-padding: 6 10;
                            -fx-background-color: #f5f5f5;
                            -fx-background-radius: 6;
                            """);
                    cb.setMaxWidth(Double.MAX_VALUE);
                    tableBox.getChildren().add(cb);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ── Export button action ──
        btnExport.setOnAction(e -> {
            String selectedDB = dbCombo.getValue();
            if (selectedDB == null) {
                statusLabel.setStyle("-fx-text-fill: #e53935;");
                statusLabel.setText("⚠️ Please select a database!");
                return;
            }

            List<String> selectedTables = new ArrayList<>();
            for (javafx.scene.Node node : tableBox.getChildren()) {
                if (node instanceof CheckBox cb && cb.isSelected()) {
                    selectedTables.add(cb.getText());
                }
            }

            if (selectedTables.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: #e53935;");
                statusLabel.setText("⚠️ Please select at least one table!");
                return;
            }

            try (Connection conn = DBConnection.getConnection(selectedDB)) {
                exportService.exportTables(conn, selectedTables, java.time.LocalDate.now());
                statusLabel.setStyle("-fx-text-fill: #43a047;");
                statusLabel.setText("✅ File saved to: C:/Users/saado/IdeaProjects/bankingapp/");
            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill: #e53935;");
                statusLabel.setText("❌ Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // ── Card ──
        VBox card = new VBox(14,
                dbLabel, dbCombo,
                tableLabel, tableBox,
                btnExport, statusLabel
        );
        card.setPadding(new Insets(20));
        card.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 12;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 10, 0, 0, 4);
                """);

        // ── Footer ──
        Label footer = new Label("Banking App © 2026");
        footer.setStyle("-fx-font-size: 11px; -fx-text-fill: #90a4ae;");

        // ── Root ──
        VBox root = new VBox(20, header, card, footer);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(0, 25, 20, 25));
        root.setStyle("-fx-background-color: #eceff1;");

        Scene scene = new Scene(root, 430, 520);
        stage.setTitle("Banking Export App");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}