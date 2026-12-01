package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

public class HomeView extends StackPane {

    public HomeView(AppContext ctx, Runnable onLogout) {
        Label hello = new Label("Halo, " + ctx.getCurrentUser().getName() + "!");
        hello.getStyleClass().add(Styles.TITLE_1);

        Label info = new Label("Dashboard akan dibuat di langkah berikutnya.");
        info.getStyleClass().add(Styles.TEXT_MUTED);

        Button logout = new Button("Ganti pengguna", new FontIcon(Material2AL.EXIT_TO_APP));
        logout.setOnAction(e -> onLogout.run());

        VBox box = new VBox(12, hello, info, logout);
        box.setAlignment(Pos.CENTER);
        getChildren().add(box);
    }
}