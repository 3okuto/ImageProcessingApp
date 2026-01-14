package com.example.paintfx.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class AboutDialog {

    private final Stage stage;

    public AboutDialog(Window owner) {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("About PaintFX");
        stage.setResizable(false);

        VBox root = new VBox(12);
        root.setPadding(new Insets(16));

        Label title = new Label("PaintFX");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        Label text = new Label("Simple JavaFX image editor with filters, zoom, pan, and undo/redo.");
        text.setWrapText(true);

        Button ok = new Button("OK");
        ok.setOnAction(e -> stage.close());

        root.getChildren().addAll(title, text, ok);
        stage.setScene(new Scene(root, 380, 180));
    }

    public void show() {
        stage.showAndWait();
    }
}
