package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.GoalNotSetException;
import com.kelompok.healthapp.model.User;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.time.LocalDate;

public class SummaryView extends VBox {

    public SummaryView(AppContext ctx) {
        super(16);

        User user = ctx.getCurrentUser();
        String uid = user.getId();
        double weight = user.getProfile().getWeightKg();
        LocalDate today = LocalDate.now();

        double eaten = ctx.getNutritionService().getTotalCaloriesIn(uid, today);
        double burned = ctx.getActivityService().getTotalCaloriesBurned(uid, today, weight);
        int waterMl = ctx.getHydrationService().getTotalMl(uid, today);
        double waterTarget = ctx.getHydrationService().getTarget(weight);
        double waterPct = ctx.getHydrationService().getProgressPercent(uid, today, weight);
        double sleepHours = ctx.getSleepService().getTotalHours(uid, today);
        String sleepLabel = ctx.getSleepService().assess(sleepHours);

        String goalNote;
        try {
            double target = ctx.getGoalService().getDailyCalorieTarget(user);
            goalNote = String.format("Target harian: %.0f kkal", target);
        } catch (GoalNotSetException e) {
            goalNote = "Target belum ditetapkan";
        }

        Label title = new Label("Ringkasan Hari Ini");
        title.getStyleClass().add(Styles.TITLE_2);
        Label date = new Label(today.toString());
        date.getStyleClass().add(Styles.TEXT_MUTED);

        VBox eatenCard = card("Kalori masuk", Material2MZ.RESTAURANT,
                String.format("%.0f kkal", eaten), "Dari semua makanan hari ini");
        VBox burnedCard = card("Kalori terbakar", Material2MZ.WHATSHOT,
                String.format("%.0f kkal", burned), "Dari semua aktivitas hari ini");
        VBox netCard = card("Kalori bersih", Material2AL.COMPARE_ARROWS,
                String.format("%.0f kkal", eaten - burned), goalNote);

        VBox waterCard = card("Air minum", Material2AL.LOCAL_DRINK,
                waterMl + " ml",
                String.format("dari target %.0f ml (%.0f%%)", waterTarget, waterPct));
        ProgressBar bar = new ProgressBar(Math.min(1.0, waterPct / 100.0));
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.getStyleClass().add(Styles.SUCCESS);
        waterCard.getChildren().add(bar);

        VBox sleepCard = card("Tidur", Material2AL.HOTEL,
                String.format("%.1f jam", sleepHours), "Penilaian: " + sleepLabel);

        FlowPane cards = new FlowPane(16, 16, eatenCard, burnedCard, netCard, waterCard, sleepCard);

        getChildren().addAll(title, date, cards);
    }

    private VBox card(String title, Ikon icon, String value, String note) {
        Label head = new Label(title, new FontIcon(icon));
        head.getStyleClass().add(Styles.TEXT_MUTED);

        Label val = new Label(value);
        val.getStyleClass().add(Styles.TITLE_2);

        Label sub = new Label(note);
        sub.getStyleClass().add(Styles.TEXT_SMALL);
        sub.setWrapText(true);

        VBox box = new VBox(6, head, val, sub);
        box.setPadding(new Insets(16));
        box.setPrefWidth(230);
        box.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 10;"
                + " -fx-border-color: -color-border-default; -fx-border-radius: 10;");
        return box;
    }
}