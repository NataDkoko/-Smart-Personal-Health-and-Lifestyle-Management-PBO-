package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.goal.GainWeightGoal;
import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.model.goal.LoseWeightGoal;
import com.kelompok.healthapp.model.goal.MaintainWeightGoal;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

public class TargetView extends VBox {

    private final AppContext ctx;

    // kartu target saat ini
    private final Label goalLabel = new Label();
    private final Label targetLabel = new Label();
    private final Label statusLabel = new Label();
    private final Label weightValue = new Label();
    private final Label tdeeValue = new Label();
    private final Label calorieValue = new Label();

    // form
    private final ToggleGroup typeGroup = new ToggleGroup();
    private final ToggleButton loseBtn = new ToggleButton("Turun berat");
    private final ToggleButton gainBtn = new ToggleButton("Naik berat");
    private final ToggleButton keepBtn = new ToggleButton("Jaga berat");
    private final TextField targetField = new TextField();
    private final Label messageLabel = new Label();

    public TargetView(AppContext ctx) {
        super(16);
        this.ctx = ctx;

        Label title = new Label("Target");
        title.getStyleClass().add(Styles.TITLE_2);

        // ----- kartu target -----
        goalLabel.getStyleClass().add(Styles.TEXT_MUTED);
        targetLabel.getStyleClass().add(Styles.TITLE_1);

        HBox stats = new HBox(40,
                stat("Berat sekarang", weightValue),
                stat("TDEE", tdeeValue),
                stat("Target kalori harian", calorieValue));

        VBox goalCard = new VBox(8, goalLabel, targetLabel, statusLabel, new Separator(), stats);
        goalCard.setPadding(new Insets(18));
        goalCard.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 10;"
                + " -fx-border-color: -color-border-default; -fx-border-radius: 10;");

        // ----- form -----
        Label formTitle = new Label("Tetapkan target");
        formTitle.getStyleClass().add(Styles.TITLE_4);

        loseBtn.setToggleGroup(typeGroup);
        gainBtn.setToggleGroup(typeGroup);
        keepBtn.setToggleGroup(typeGroup);
        loseBtn.getStyleClass().add(Styles.LEFT_PILL);
        gainBtn.getStyleClass().add(Styles.CENTER_PILL);
        keepBtn.getStyleClass().add(Styles.RIGHT_PILL);
        HBox typeRow = new HBox(loseBtn, gainBtn, keepBtn);

        // Mencegah semua pilihan mati kalau tombol aktif diklik lagi
        typeGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null && old != null) {
                old.setSelected(true);
            }
        });

        targetField.setPromptText("Target berat (kg)");
        targetField.setPrefWidth(180);
        targetField.setOnAction(e -> submit());

        Button saveBtn = new Button("Simpan", new FontIcon(Material2AL.CHECK));
        saveBtn.getStyleClass().add(Styles.ACCENT);
        saveBtn.setOnAction(e -> submit());

        HBox inputRow = new HBox(10, targetField, saveBtn);

        hideMessage();

        getChildren().addAll(title, goalCard, formTitle, typeRow, inputRow, messageLabel);
        selectCurrentType();
        refresh();
    }

    private VBox stat(String name, Label value) {
        Label head = new Label(name);
        head.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        value.getStyleClass().add(Styles.TITLE_4);
        return new VBox(4, head, value);
    }

    private void submit() {
        hideMessage();
        try {
            double target = parseWeight(targetField.getText());
            Goal goal = createGoal(target);
            ctx.getGoalService().setGoal(ctx.getCurrentUser(), goal); // sekaligus disimpan

            targetField.clear();
            refresh();
            showMessage("Target disimpan: " + goal.getDescription(), false);
        } catch (InvalidInputException e) {
            showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            showMessage("Gagal menyimpan: " + e.getMessage(), true);
        }
    }

    // Polymorphism: jenis Goal dibuat sesuai tombol yang dipilih
    private Goal createGoal(double target) {
        double current = ctx.getCurrentUser().getProfile().getWeightKg();

        if (typeGroup.getSelectedToggle() == loseBtn) {
            if (target >= current) {
                throw new InvalidInputException(
                        "Untuk turun berat, target harus di bawah berat sekarang");
            }
            return new LoseWeightGoal(target);
        }
        if (typeGroup.getSelectedToggle() == gainBtn) {
            if (target <= current) {
                throw new InvalidInputException(
                        "Untuk naik berat, target harus di atas berat sekarang");
            }
            return new GainWeightGoal(target);
        }
        return new MaintainWeightGoal(target);
    }

    private double parseWeight(String text) {
        try {
            double value = Double.parseDouble(text.trim().replace(',', '.'));
            if (!Double.isFinite(value)) {
                throw new InvalidInputException("Target berat harus berupa angka");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Target berat harus berupa angka");
        }
    }

    // Tombol jenis mengikuti target yang sudah tersimpan
    private void selectCurrentType() {
        Goal goal = ctx.getCurrentUser().getGoal();
        if (goal instanceof GainWeightGoal) {
            gainBtn.setSelected(true);
        } else if (goal instanceof MaintainWeightGoal) {
            keepBtn.setSelected(true);
        } else {
            loseBtn.setSelected(true);
        }
    }

    private void refresh() {
        User user = ctx.getCurrentUser();
        double tdee = ctx.getGoalService().getTdee(user);

        weightValue.setText(String.format("%.1f kg", user.getProfile().getWeightKg()));
        tdeeValue.setText(String.format("%.0f kkal", tdee));

        statusLabel.getStyleClass().removeAll(Styles.SUCCESS, Styles.ACCENT, Styles.WARNING);

        if (!user.hasGoal()) {
            goalLabel.setText("Target berat badan");
            targetLabel.setText("Belum diset");
            statusLabel.setText("Pilih jenis target dan isi berat tujuan di bawah.");
            calorieValue.setText("-");
            return;
        }

        Goal goal = ctx.getGoalService().getGoal(user);
        double diff = ctx.getGoalService().getWeightDifference(user); // positif = di atas target

        goalLabel.setText(goal.getDescription());
        targetLabel.setText(String.format("%.1f kg", goal.getTargetWeightKg()));
        calorieValue.setText(String.format("%.0f kkal",
                ctx.getGoalService().getDailyCalorieTarget(user)));

        boolean reached;
        if (goal instanceof LoseWeightGoal) {
            reached = diff <= 0;
        } else if (goal instanceof GainWeightGoal) {
            reached = diff >= 0;
        } else {
            reached = Math.abs(diff) < 0.05;
        }

        if (reached) {
            statusLabel.setText("Target berat sudah tercapai");
            statusLabel.getStyleClass().add(Styles.SUCCESS);
        } else {
            statusLabel.setText(String.format("Perlu %s %.1f kg lagi",
                    diff > 0 ? "turun" : "naik", Math.abs(diff)));
            statusLabel.getStyleClass().add(Styles.ACCENT);
        }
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