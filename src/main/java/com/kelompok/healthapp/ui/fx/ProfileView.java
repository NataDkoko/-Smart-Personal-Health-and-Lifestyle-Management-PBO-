package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.DataNotFoundException;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.exception.StorageException;
import com.kelompok.healthapp.model.BmiCategory;
import com.kelompok.healthapp.model.Gender;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.log.SleepLog;
import com.kelompok.healthapp.model.log.WaterLog;
import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.repository.Repository;
import com.kelompok.healthapp.service.CalorieCalculator;
import com.kelompok.healthapp.util.ValidationUtil;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.util.function.Function;

public class ProfileView extends ScrollPane {

    private final AppContext ctx;
    private final Runnable onDeleted;

    // kartu informasi
    private final Label bmiValue = new Label();
    private final Label bmiNote = new Label();
    private final Label bmrValue = new Label();
    private final Label tdeeValue = new Label();
    private final Label dataValue = new Label();
    private final Label dataNote = new Label();

    // form
    private final TextField weightField = new TextField();
    private final TextField heightField = new TextField();
    private final Label messageLabel = new Label();

    public ProfileView(AppContext ctx, Runnable onDeleted) {
        this.ctx = ctx;
        this.onDeleted = onDeleted;

        Label title = new Label("Profil");
        title.getStyleClass().add(Styles.TITLE_2);

        // ----- kartu BMI, BMR, TDEE, data dasar -----
        FlowPane cards = new FlowPane(16, 16,
                card("BMI", Material2AL.ASSESSMENT, bmiValue, bmiNote),
                card("BMR", Material2AL.FAVORITE, bmrValue,
                        new Label("Kebutuhan kalori saat istirahat")),
                card("TDEE", Material2MZ.WHATSHOT, tdeeValue,
                        new Label("Kebutuhan kalori harian")),
                card("Data dasar", Material2MZ.PERSON, dataValue, dataNote));

        // ----- ubah berat dan tinggi -----
        Label formTitle = new Label("Ubah berat dan tinggi badan");
        formTitle.getStyleClass().add(Styles.TITLE_4);

        weightField.setPromptText("Berat baru (kg)");
        heightField.setPromptText("Tinggi baru (cm)");
        weightField.setPrefWidth(160);
        heightField.setPrefWidth(160);

        Button saveBtn = new Button("Simpan", new FontIcon(Material2AL.CHECK));
        saveBtn.getStyleClass().add(Styles.ACCENT);
        saveBtn.setOnAction(e -> submit());
        weightField.setOnAction(e -> submit());
        heightField.setOnAction(e -> submit());

        HBox form = new HBox(10, weightField, heightField, saveBtn);

        Label hint = new Label("Kosongkan kolom yang tidak ingin diubah.");
        hint.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        // ----- hapus user -----
        Button deleteBtn = new Button("Hapus pengguna", new FontIcon(Material2AL.DELETE));
        deleteBtn.getStyleClass().addAll(Styles.DANGER, Styles.BUTTON_OUTLINED);
        deleteBtn.setOnAction(e -> confirmDelete());

        hideMessage();

        VBox page = new VBox(16, title, cards, formTitle, form, hint, messageLabel,
                new Separator(), deleteBtn);

        setContent(page);
        setFitToWidth(true);
        setStyle("-fx-background-color: transparent; -fx-background: -color-bg-default;");

        refresh();
    }

    private VBox card(String title, Ikon icon, Label value, Label note) {
        Label head = new Label(title, new FontIcon(icon));
        head.getStyleClass().add(Styles.TEXT_MUTED);
        value.getStyleClass().add(Styles.TITLE_2);
        note.getStyleClass().add(Styles.TEXT_SMALL);
        note.setWrapText(true);

        VBox box = new VBox(6, head, value, note);
        box.setPadding(new Insets(16));
        box.setPrefWidth(280);
        box.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 10;"
                + " -fx-border-color: -color-border-default; -fx-border-radius: 10;");
        return box;
    }

    private void refresh() {
        HealthProfile p = ctx.getCurrentUser().getProfile();
        CalorieCalculator calculator = ctx.getCalculator();

        double bmi = calculator.calculateBmi(p.getWeightKg(), p.getHeightCm());
        BmiCategory category = calculator.getBmiCategory(bmi);
        double bmr = calculator.calculateBmr(
                p.getWeightKg(), p.getHeightCm(), p.getAge(), p.getGender());
        double tdee = calculator.calculateTdee(bmr, p.getActivityLevel());

        bmiValue.setText(String.format("%.1f", bmi));
        bmiNote.setText(category.getLabel());
        bmrValue.setText(String.format("%.0f kkal", bmr));
        tdeeValue.setText(String.format("%.0f kkal", tdee));
        dataValue.setText(String.format("%.1f kg", p.getWeightKg()));
        dataNote.setText(String.format("Tinggi %.1f cm, umur %d tahun, %s",
                p.getHeightCm(), p.getAge(),
                p.getGender() == Gender.MALE ? "pria" : "wanita"));
    }

    // Validasi semua input dulu, baru ubah (supaya tidak setengah berubah)
    private void submit() {
        hideMessage();
        try {
            Double newWeight = parseOptional(weightField.getText());
            Double newHeight = parseOptional(heightField.getText());
            if (newWeight == null && newHeight == null) {
                throw new InvalidInputException("Isi berat atau tinggi yang ingin diubah");
            }
            if (newWeight != null) {
                ValidationUtil.requirePositive(newWeight, "Berat badan");
            }
            if (newHeight != null) {
                ValidationUtil.requirePositive(newHeight, "Tinggi badan");
            }

            User user = ctx.getCurrentUser();
            HealthProfile p = user.getProfile();
            double oldWeight = p.getWeightKg();
            double oldHeight = p.getHeightCm();
            if (newWeight != null) {
                p.setWeightKg(newWeight);
            }
            if (newHeight != null) {
                p.setHeightCm(newHeight);
            }
            try {
                ctx.getUserRepo().save(user);
            } catch (StorageException e) {
                p.setWeightKg(oldWeight); // gagal simpan: kembalikan nilai lama
                p.setHeightCm(oldHeight);
                throw e;
            }

            weightField.clear();
            heightField.clear();
            refresh();
            showMessage("Profil berhasil diperbarui", false);
        } catch (InvalidInputException | DataNotFoundException e) {
            showMessage(e.getMessage(), true);
        } catch (StorageException e) {
            showMessage("Gagal mengakses database. Pastikan Laragon menyala", true);
        }
    }

    // Kosong = tidak diubah (null)
    private Double parseOptional(String text) {
        String value = text.trim().replace(',', '.');
        if (value.isEmpty()) {
            return null;
        }
        try {
            double number = Double.parseDouble(value);
            if (!Double.isFinite(number)) {
                throw new InvalidInputException("Harus berupa angka");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Harus berupa angka");
        }
    }

    private void confirmDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus pengguna " + ctx.getCurrentUser().getName() + " beserta semua datanya?");
        alert.setHeaderText("Data yang dihapus tidak bisa dikembalikan");
        if (alert.showAndWait().filter(ButtonType.OK::equals).isPresent()) {
            deleteUser();
        }
    }

    private void deleteUser() {
        hideMessage();
        try {
            String uid = ctx.getCurrentUser().getId();
            deleteLogsOf(ctx.getActivityRepo(), Activity::getId, Activity::getUserId, uid);
            deleteLogsOf(ctx.getMealRepo(), Meal::getId, Meal::getUserId, uid);
            deleteLogsOf(ctx.getWaterRepo(), WaterLog::getId, WaterLog::getUserId, uid);
            deleteLogsOf(ctx.getSleepRepo(), SleepLog::getId, SleepLog::getUserId, uid);
            ctx.getUserRepo().delete(uid);
            onDeleted.run(); // kembali ke layar login
        } catch (InvalidInputException | DataNotFoundException e) {
            showMessage(e.getMessage(), true);
        } catch (StorageException e) {
            showMessage("Gagal mengakses database. Pastikan Laragon menyala", true);
        }
    }

    private <T> void deleteLogsOf(Repository<T> repo, Function<T, String> idGetter,
                                  Function<T, String> userIdGetter, String userId) {
        for (T item : repo.findAll()) {
            if (userId.equals(userIdGetter.apply(item))) {
                repo.delete(idGetter.apply(item));
            }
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
