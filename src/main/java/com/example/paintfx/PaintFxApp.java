package com.example.paintfx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.example.paintfx.ui.MainView;
import com.example.paintfx.model.ImageManager;

public class PaintFxApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        ImageManager imageManager = new ImageManager();
        MainView mainView = new MainView(primaryStage, imageManager);

        Scene scene = new Scene(mainView.getRoot(), 1024, 768);
        try {
            scene.getStylesheets().add(
                    getClass().getResource("/application.css").toExternalForm()
            );
        } catch (NullPointerException e) {
            System.out.println("No CSS stylesheet found.");
        }

        primaryStage.setTitle("PaintFX – KEKW");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
