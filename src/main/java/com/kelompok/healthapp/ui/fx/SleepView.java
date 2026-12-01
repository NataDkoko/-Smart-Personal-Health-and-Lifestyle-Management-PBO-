package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.log.SleepLog;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class SleepView extends VBox {

    private final AppContext ctx;
    private final TextField sleepField = new TextField();
    private final TextField wakeField = new TextField();
    private final Label hoursLabel = new Label();
    private final Label statusLabel = new Label();
    private final Label messageLabel = new Label();

    public SleepView(AppContext ctx) {
        super(16);
        this.ctx = ctx;

        Label title = new Label("Tidur");
        title.getStyleClass().add(Styles.TITLE_2);

        // ----- kartu hasil -----
        hoursLabel.getStyleClass().add(Styles.TITLE_1);
        Label ideal = new Label("Tidur ideal untuk dewasa: 7 sampai 9 jam");
        ideal.getStyleClass().add(Styles.TEXT_MUTED);

        VBox resultCard = new VBox(8, hoursLabel, statusLabel, ideal);
        resultCard.setPadding(new Insets(18));
        resultCard.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 10;"
                + " -fx-border-color: -color-border-default; -fx-border-radius: 10;");

        // ----- form -----
        Label formTitle = new Label("Catat tidur");
        formTitle.getStyleClass().add(Styles.TITLE_4);

        sleepField.setPromptText("Jam tidur (mis. 23:00)");
        wakeField.setPromptText("Jam bangun (mis. 06:30)");
        sleepField.setPrefWidth(180);
        wakeField.setPrefWidth(180);

        Button saveBtn = new Button("Simpan", new FontIcon(Material2AL.CHECK));
        saveBtn.getStyleClass().add(Styles.ACCENT);
        saveBtn.setOnAction(e -> submit());
        wakeField.setOnAction(e -> submit());

        HBox form = new HBox(10, sleepField, wakeField, saveBtn);

        Label hint = new Label("Format HH:mm. Kalau jam tidur lebih besar dari jam bangun,"
                + " dianggap tidur malam sebelumnya.");
        hint.getStyleClass().add(Styles.TEXT_SMALL);
        hint.getStyleClass().add(Styles.TEXT_MUTED);
        hint.setWrapText(true);

        hideMessage();

        getChildren().addAll(title, resultCard, formTitle, form, hint, messageLabel);
        refresh();
    }

    private void submit() {
        hideMessage();
        try {
            LocalTime sleep = parseTime(sleepField.getText(), "Jam tidur");
            LocalTime wake = parseTime(wakeField.getText(), "Jam bangun");

            LocalDate today = LocalDate.now();
            LocalDateTime wakeTime = LocalDateTime.of(today, wake);
            LocalDateTime sleepTime = LocalDateTime.of(today, sleep);
            if (!sleep.isBefore(wake)) {
                sleepTime = sleepTime.minusDays(1); // tidur malam sebelumnya
            }

            SleepLog log = new SleepLog(sleepTime, wakeTime);
            log.setUserId(ctx.getCurrentUser().getId());
            ctx.getSleepService().addSleep(log);

            sleepField.clear();
            wakeField.clear();
            refresh();
             double hours = log.getDurationHours();
            String status = ctx.getSleepService().assess(hours);
            String style = switch (status) {
                case "Cukup" -> Styles.SUCCESS;
                case "Kurang" -> Styles.DANGER;
                default -> Styles.WARNING;
            };
            showMessage(String.format("Tercatat. Durasi: %.1f jam (%s)", hours, status), style);
        } catch (InvalidInputException e) {
            showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            showMessage("Gagal menyimpan: " + e.getMessage(), true);
        }
    }

    private void refresh() {
        String uid = ctx.getCurrentUser().getId();
        double hours = ctx.getSleepService().getTotalHours(uid, LocalDate.now());

        statusLabel.getStyleClass().removeAll(Styles.SUCCESS, Styles.DANGER, Styles.WARNING);
        statusLabel.getStyleClass().add(Styles.TITLE_4);

        if (hours <= 0) {
            hoursLabel.setText("0.0 jam");
            statusLabel.setText("Belum ada catatan tidur hari ini");
            return;
        }

        String status = ctx.getSleepService().assess(hours);
        hoursLabel.setText(String.format("%.1f jam", hours));
        statusLabel.setText("Penilaian: " + status);
        switch (status) {
            case "Cukup" -> statusLabel.getStyleClass().add(Styles.SUCCESS);
            case "Kurang" -> statusLabel.getStyleClass().add(Styles.DANGER);
            default -> statusLabel.getStyleClass().add(Styles.WARNING);
        }
    }

    private LocalTime parseTime(String text, String label) {
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(label + " harus berformat HH:mm, contoh 06:30");
        }
    }

    private void showMessage(String text, boolean error) {
        showMessage(text, error ? Styles.DANGER : Styles.SUCCESS);
    }

    private void showMessage(String text, String styleClass) {
        messageLabel.getStyleClass().removeAll(Styles.DANGER, Styles.SUCCESS, Styles.WARNING);
        messageLabel.getStyleClass().add(styleClass);
        messageLabel.setText(text);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }
    private void hideMessage() {
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }
}