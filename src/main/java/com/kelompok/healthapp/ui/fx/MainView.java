package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

public class MainView extends BorderPane {

    private final StackPane content = new StackPane();

    public MainView(AppContext ctx, Runnable onLogout) {
        ToggleGroup group = new ToggleGroup();
        ToggleButton summaryBtn = navButton("Ringkasan", Material2AL.DASHBOARD, group);
        ToggleButton activityBtn = navButton("Aktivitas", Material2AL.FITNESS_CENTER, group);
        ToggleButton mealBtn = navButton("Makanan", Material2MZ.RESTAURANT, group);
        ToggleButton waterBtn = navButton("Air", Material2AL.LOCAL_DRINK, group);
        ToggleButton sleepBtn = navButton("Tidur", Material2AL.HOTEL, group);
        ToggleButton goalBtn = navButton("Target", Material2AL.FLAG, group);

        summaryBtn.setOnAction(e -> show(new SummaryView(ctx)));
        activityBtn.setOnAction(e -> show(placeholder("Aktivitas", Material2AL.FITNESS_CENTER)));
        mealBtn.setOnAction(e -> show(placeholder("Makanan", Material2MZ.RESTAURANT)));
        waterBtn.setOnAction(e -> show(placeholder("Air", Material2AL.LOCAL_DRINK)));
        sleepBtn.setOnAction(e -> show(placeholder("Tidur", Material2AL.HOTEL)));
        goalBtn.setOnAction(e -> show(placeholder("Target", Material2AL.FLAG)));

        // Mencegah tombol aktif "mati" kalau diklik dua kali
        group.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null && old != null) {
                old.setSelected(true);
            }
        });

        Label userName = new Label(ctx.getCurrentUser().getName(), new FontIcon(Material2MZ.PERSON));
        userName.getStyleClass().add(Styles.TITLE_4);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("Ganti pengguna", new FontIcon(Material2AL.EXIT_TO_APP));
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());

        VBox sidebar = new VBox(6, userName, new Separator(),
                summaryBtn, activityBtn, mealBtn, waterBtn, sleepBtn, goalBtn,
                spacer, logout);
        sidebar.setPadding(new Insets(16));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: -color-bg-subtle;"
                + " -fx-border-color: -color-border-default; -fx-border-width: 0 1 0 0;");

        content.setPadding(new Insets(24));
        content.setAlignment(Pos.TOP_LEFT);

        setLeft(sidebar);
        setCenter(content);

        summaryBtn.setSelected(true);
        show(new SummaryView(ctx));
    }

    private ToggleButton navButton(String text, Ikon icon, ToggleGroup group) {
        ToggleButton btn = new ToggleButton(text, new FontIcon(icon));
        btn.setToggleGroup(group);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setGraphicTextGap(10);
        btn.getStyleClass().add(Styles.FLAT);
        return btn;
    }

    private void show(Node view) {
        if (view instanceof Region r) {
            r.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        }
        content.getChildren().setAll(view);
    }

    private Node placeholder(String title, Ikon icon) {
        FontIcon big = new FontIcon(icon);
        big.setIconSize(48);
        Label name = new Label(title);
        name.getStyleClass().add(Styles.TITLE_2);
        Label info = new Label("Halaman ini dibuat di langkah berikutnya.");
        info.getStyleClass().add(Styles.TEXT_MUTED);
        VBox box = new VBox(10, big, name, info);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}