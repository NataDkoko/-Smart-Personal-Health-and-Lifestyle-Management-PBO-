package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class FxApp extends Application {

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        Label label = new Label("Smart Personal Health & Lifestyle");
        StackPane root = new StackPane(label);

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Smart Personal Health & Lifestyle");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}