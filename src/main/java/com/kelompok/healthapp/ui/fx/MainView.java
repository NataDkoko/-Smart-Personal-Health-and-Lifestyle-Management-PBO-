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
        ToggleButton profileBtn = navButton("Profil", Material2MZ.PERSON, group);
        ToggleButton activityBtn = navButton("Aktivitas", Material2AL.FITNESS_CENTER, group);
        ToggleButton mealBtn = navButton("Makanan", Material2MZ.RESTAURANT, group);
        ToggleButton waterBtn = navButton("Air", Material2AL.LOCAL_DRINK, group);
        ToggleButton sleepBtn = navButton("Tidur", Material2AL.HOTEL, group);
        ToggleButton goalBtn = navButton("Target", Material2AL.FLAG, group);
        ToggleButton tipsBtn = navButton("Rekomendasi", Material2MZ.STAR, group);

        summaryBtn.setOnAction(e -> show(new SummaryView(ctx)));
        profileBtn.setOnAction(e -> show(new ProfileView(ctx, onLogout)));
        activityBtn.setOnAction(e -> show(new ActivityView(ctx)));
        mealBtn.setOnAction(e -> show(new MealView(ctx)));
        waterBtn.setOnAction(e -> show(new WaterView(ctx)));
        sleepBtn.setOnAction(e -> show(new SleepView(ctx)));
        goalBtn.setOnAction(e -> show(new TargetView(ctx)));
        tipsBtn.setOnAction(e -> show(new RecommendationView(ctx)));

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
                summaryBtn, profileBtn, activityBtn, mealBtn, waterBtn, sleepBtn, goalBtn, tipsBtn,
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

}