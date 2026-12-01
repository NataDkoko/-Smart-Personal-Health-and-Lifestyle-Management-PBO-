package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.DataNotFoundException;
import com.kelompok.healthapp.exception.GoalNotSetException;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.exception.StorageException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.time.LocalDate;
import java.util.List;

public class RecommendationView extends ScrollPane {

    private final AppContext ctx;
    private final VBox list = new VBox(12);

    public RecommendationView(AppContext ctx) {
        this.ctx = ctx;

        Label title = new Label("Rekomendasi");
        title.getStyleClass().add(Styles.TITLE_2);

        Label subtitle = new Label("Saran kebiasaan sehat untuk hari ini, urut dari prioritas utama");
        subtitle.getStyleClass().add(Styles.TEXT_MUTED);
        subtitle.setWrapText(true);

        Button reloadBtn = new Button("Muat ulang", new FontIcon(Material2MZ.REFRESH));
        reloadBtn.setOnAction(e -> load());

        VBox page = new VBox(16, title, subtitle, reloadBtn, list);

        setContent(page);
        setFitToWidth(true);
        setStyle("-fx-background-color: transparent; -fx-background: -color-bg-default;");

        load();
    }

    private void load() {
        list.getChildren().clear();
        try {
            List<String> tips = ctx.getRecommendationEngine()
                    .generate(ctx.getCurrentUser(), LocalDate.now());

            if (tips.isEmpty()) {
                showInfo("Semua target hari ini sudah baik. Pertahankan!",
                        Material2AL.CHECK_CIRCLE, Styles.SUCCESS);
                return;
            }
            for (int i = 0; i < tips.size(); i++) {
                list.getChildren().add(tipCard(i + 1, tips.get(i)));
            }
        } catch (GoalNotSetException e) {
            showInfo("Tetapkan target dulu di menu Target", Material2AL.FLAG, Styles.WARNING);
        } catch (InvalidInputException | DataNotFoundException e) {
            showInfo(e.getMessage(), Material2AL.ERROR, Styles.DANGER);
        } catch (StorageException e) {
            showInfo("Gagal mengakses database. Pastikan Laragon menyala",
                    Material2AL.ERROR, Styles.DANGER);
        }
    }

    private HBox tipCard(int number, String text) {
        Label index = new Label(String.valueOf(number));
        index.getStyleClass().addAll(Styles.TITLE_3, Styles.ACCENT);
        index.setMinWidth(Region.USE_PREF_SIZE);
        return card(index, text);
    }

    private void showInfo(String text, Ikon icon, String styleClass) {
        Label mark = new Label();
        mark.setGraphic(new FontIcon(icon));
        mark.getStyleClass().add(styleClass);
        mark.setMinWidth(Region.USE_PREF_SIZE);
        list.getChildren().add(card(mark, text));
    }

    private HBox card(Label left, String text) {
        Label body = new Label(text);
        body.setWrapText(true);
        body.setMaxWidth(Double.MAX_VALUE);
        body.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(body, Priority.ALWAYS);

        HBox box = new HBox(14, left, body);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 10;"
                + " -fx-border-color: -color-border-default; -fx-border-radius: 10;");
        return box;
    }
}
