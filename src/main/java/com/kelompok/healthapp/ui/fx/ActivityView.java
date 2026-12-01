package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.activity.CardioActivity;
import com.kelompok.healthapp.model.activity.FlexibilityActivity;
import com.kelompok.healthapp.model.activity.StrengthActivity;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

import java.time.LocalDate;

public class ActivityView extends VBox {

    private final AppContext ctx;
    private final TableView<Activity> table = new TableView<>();
    private final Label totalLabel = new Label();
    private final Label messageLabel = new Label();
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final TextField durationField = new TextField();

    public ActivityView(AppContext ctx) {
        super(16);
        this.ctx = ctx;

        Label title = new Label("Aktivitas Fisik");
        title.getStyleClass().add(Styles.TITLE_2);

        // ----- form -----
        typeBox.getItems().setAll("Cardio", "Strength", "Flexibility");
        typeBox.getSelectionModel().selectFirst();
        nameField.setPromptText("Nama aktivitas (mis. Lari)");
        durationField.setPromptText("Durasi (menit)");
        durationField.setPrefWidth(130);
        HBox.setHgrow(nameField, Priority.ALWAYS);

        Button saveBtn = new Button("Simpan", new FontIcon(Material2AL.ADD));
        saveBtn.getStyleClass().add(Styles.ACCENT);
        saveBtn.setOnAction(e -> submit());
        durationField.setOnAction(e -> submit());

        HBox form = new HBox(10, typeBox, nameField, durationField, saveBtn);
        form.setPadding(new Insets(14));
        form.setStyle("-fx-background-color: -color-bg-subtle; -fx-background-radius: 10;");

        hideMessage();

        // ----- tabel -----
        TableColumn<Activity, String> typeCol = new TableColumn<>("Jenis");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(typeName(d.getValue())));

        TableColumn<Activity, String> nameCol = new TableColumn<>("Nama");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Activity, String> durationCol = new TableColumn<>("Durasi (menit)");
        durationCol.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getDurationMinutes())));

        TableColumn<Activity, String> calCol = new TableColumn<>("Kalori terbakar");
        calCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%.0f kkal", d.getValue().calculateCaloriesBurned(currentWeight()))));

        table.getColumns().addAll(typeCol, nameCol, durationCol, calCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Belum ada aktivitas hari ini"));
        VBox.setVgrow(table, Priority.ALWAYS);

        totalLabel.getStyleClass().add(Styles.TITLE_4);

        getChildren().addAll(title, form, messageLabel, table, totalLabel);
        refresh();
    }

    private void submit() {
        hideMessage();
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                throw new InvalidInputException("Nama aktivitas tidak boleh kosong");
            }
            int minutes = parseMinutes(durationField.getText());

            Activity activity;
            switch (typeBox.getValue()) {
                case "Cardio" -> activity = new CardioActivity(name, minutes);
                case "Strength" -> activity = new StrengthActivity(name, minutes);
                default -> activity = new FlexibilityActivity(name, minutes);
            }
            activity.setUserId(ctx.getCurrentUser().getId());
            ctx.getActivityService().addActivity(activity);

            nameField.clear();
            durationField.clear();
            refresh();
            showMessage(String.format("Tercatat. Kalori terbakar: %.0f kkal",
                    activity.calculateCaloriesBurned(currentWeight())), false);
        } catch (InvalidInputException e) {
            showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            showMessage("Gagal menyimpan: " + e.getMessage(), true);
        }
    }

    private void refresh() {
        String uid = ctx.getCurrentUser().getId();
        LocalDate today = LocalDate.now();
        table.getItems().setAll(ctx.getActivityService().getByDate(uid, today));
        double total = ctx.getActivityService().getTotalCaloriesBurned(uid, today, currentWeight());
        totalLabel.setText(String.format("Total kalori terbakar hari ini: %.0f kkal", total));
    }

    private double currentWeight() {
        return ctx.getCurrentUser().getProfile().getWeightKg();
    }

    private int parseMinutes(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Durasi harus berupa angka bulat");
        }
    }

    private String typeName(Activity a) {
        if (a instanceof CardioActivity) return "Cardio";
        if (a instanceof StrengthActivity) return "Strength";
        if (a instanceof FlexibilityActivity) return "Flexibility";
        return "Lainnya";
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