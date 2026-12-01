package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.log.WaterLog;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

import java.time.LocalDate;

public class WaterView extends VBox {

    private final AppContext ctx;
    private final Label amountLabel = new Label();
    private final Label targetLabel = new Label();
    private final Label percentLabel = new Label();
    private final ProgressBar bar = new ProgressBar(0);
    private final TextField customField = new TextField();
    private final Label messageLabel = new Label();

    public WaterView(AppContext ctx) {
        super(16);
        this.ctx = ctx;

        Label title = new Label("Air Minum");
        title.getStyleClass().add(Styles.TITLE_2);

        // ----- kartu progres -----
        amountLabel.getStyleClass().add(Styles.TITLE_1);
        targetLabel.getStyleClass().add(Styles.TEXT_MUTED);
        percentLabel.getStyleClass().add(Styles.TITLE_4);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(18);

        VBox progressCard = new VBox(8, amountLabel, targetLabel, bar, percentLabel);
        progressCard.setPadding(new Insets(18));
        progressCard.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 10;"
                + " -fx-border-color: -color-border-default; -fx-border-radius: 10;");

        // ----- tombol cepat -----
        Button b250 = quickButton(250);
        Button b500 = quickButton(500);
        Button b1000 = quickButton(1000);
        HBox quickRow = new HBox(10, b250, b500, b1000);

        // ----- input sendiri -----
        customField.setPromptText("Jumlah lain (ml)");
        customField.setPrefWidth(160);
        Button addBtn = new Button("Tambah", new FontIcon(Material2AL.ADD));
        addBtn.getStyleClass().add(Styles.ACCENT);
        addBtn.setOnAction(e -> addCustom());
        customField.setOnAction(e -> addCustom());
        HBox customRow = new HBox(10, customField, addBtn);

        Label quickTitle = new Label("Tambah cepat");
        quickTitle.getStyleClass().add(Styles.TITLE_4);
        Label customTitle = new Label("Atau isi sendiri");
        customTitle.getStyleClass().add(Styles.TITLE_4);

        hideMessage();

        getChildren().addAll(title, progressCard, quickTitle, quickRow,
                customTitle, customRow, messageLabel);
        refresh();
    }

    private Button quickButton(int ml) {
        Button b = new Button("+" + ml + " ml", new FontIcon(Material2AL.LOCAL_DRINK));
        b.setOnAction(e -> add(ml));
        return b;
    }

    private void addCustom() {
        hideMessage();
        try {
            int ml = Integer.parseInt(customField.getText().trim());
            add(ml);
            customField.clear();
        } catch (NumberFormatException e) {
            showMessage("Jumlah harus berupa angka bulat", true);
        }
    }

    private void add(int ml) {
        hideMessage();
        try {
            WaterLog log = new WaterLog(ml);      // validasi: harus lebih dari 0
            log.setUserId(ctx.getCurrentUser().getId());
            ctx.getHydrationService().addWater(log);
            refresh();
            showMessage("Tercatat +" + ml + " ml", false);
        } catch (InvalidInputException e) {
            showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            showMessage("Gagal menyimpan: " + e.getMessage(), true);
        }
    }

    private void refresh() {
        String uid = ctx.getCurrentUser().getId();
        double weight = ctx.getCurrentUser().getProfile().getWeightKg();
        LocalDate today = LocalDate.now();

        int total = ctx.getHydrationService().getTotalMl(uid, today);
        double target = ctx.getHydrationService().getTarget(weight);
        double percent = ctx.getHydrationService().getProgressPercent(uid, today, weight);

        amountLabel.setText(total + " ml");
        targetLabel.setText(String.format("dari target %.0f ml (berat %.0f kg x 33 ml)", target, weight));
        percentLabel.setText(String.format("%.0f%%", percent));
        bar.setProgress(Math.min(1.0, percent / 100.0));

        bar.getStyleClass().removeAll(Styles.SUCCESS, Styles.WARNING);
        bar.getStyleClass().add(percent >= 100 ? Styles.SUCCESS : Styles.ACCENT);
    }

    private void showMessage(String text, boolean error) {
        messageLabel.getStyleClass().removeAll(Styles.DANGER, Styles.SUCCESS);
        messageLabel.getStyleClass().add(error ? Styles.DANGER : Styles.SUCCESS);
        messageLabel.setText(text);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    private void hideMessage() {
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }
}