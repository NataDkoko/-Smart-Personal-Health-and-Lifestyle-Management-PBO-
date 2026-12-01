package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.Gender;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.util.function.Consumer;

public class RegisterView extends StackPane {

    private final AppContext ctx;
    private final Consumer<User> onRegistered;

    private final TextField nameField = new TextField();
    private final TextField ageField = new TextField();
    private final TextField heightField = new TextField();
    private final TextField weightField = new TextField();
    private final ComboBox<Gender> genderBox = new ComboBox<>();
    private final ComboBox<ActivityLevel> levelBox = new ComboBox<>();
    private final Label errorLabel = new Label();

    public RegisterView(AppContext ctx, Consumer<User> onRegistered, Runnable onCancel) {
        this.ctx = ctx;
        this.onRegistered = onRegistered;

        Label title = new Label("Daftar Pengguna Baru");
        title.setGraphic(new FontIcon(Material2MZ.PERSON_ADD));
        title.getStyleClass().add(Styles.TITLE_3);

        nameField.setPromptText("Nama lengkap");
        ageField.setPromptText("tahun");
        heightField.setPromptText("cm");
        weightField.setPromptText("kg");

        genderBox.getItems().setAll(Gender.values());
        genderBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Gender g) {
                if (g == null) return "";
                return g == Gender.MALE ? "Pria" : "Wanita";
            }

            @Override
            public Gender fromString(String s) {
                return null;
            }
        });
        genderBox.getSelectionModel().selectFirst();

        levelBox.getItems().setAll(ActivityLevel.values());
        levelBox.getSelectionModel().selectFirst();

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        ColumnConstraints labelCol = new ColumnConstraints();
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        addRow(form, 0, "Nama", nameField);
        addRow(form, 1, "Umur", ageField);
        addRow(form, 2, "Jenis kelamin", genderBox);
        addRow(form, 3, "Tinggi (cm)", heightField);
        addRow(form, 4, "Berat (kg)", weightField);
        addRow(form, 5, "Level aktivitas", levelBox);

        errorLabel.getStyleClass().add(Styles.DANGER);
        errorLabel.setWrapText(true);
        hideError();

        Button cancelBtn = new Button("Batal", new FontIcon(Material2AL.ARROW_BACK));
        cancelBtn.setOnAction(e -> onCancel.run());

        Button saveBtn = new Button("Simpan", new FontIcon(Material2AL.CHECK));
        saveBtn.getStyleClass().add(Styles.ACCENT);
        saveBtn.setOnAction(e -> submit());

        HBox buttons = new HBox(10, cancelBtn, saveBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(14, title, form, errorLabel, buttons);
        card.setPadding(new Insets(28));
        card.setMaxWidth(460);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.getStyleClass().add(Styles.ELEVATED_1);
        card.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 12;");

        getChildren().add(card);
        setPadding(new Insets(24));
    }

    private void addRow(GridPane form, int row, String labelText, Node field) {
        form.add(new Label(labelText), 0, row);
        form.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        if (field instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
    }

    private void submit() {
        hideError();
        try {
            String name = nameField.getText().trim();
            int age = parseInt(ageField.getText(), "Umur");
            double height = parseDouble(heightField.getText(), "Tinggi");
            double weight = parseDouble(weightField.getText(), "Berat");

            HealthProfile profile = new HealthProfile(
                    age, genderBox.getValue(), height, weight, levelBox.getValue());
            User user = new User(name, profile);
            ctx.getUserRepo().save(user);
            onRegistered.accept(user);
        } catch (InvalidInputException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Gagal menyimpan: " + e.getMessage());
        }
    }

    private int parseInt(String text, String label) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " harus berupa angka bulat");
        }
    }

    private double parseDouble(String text, String label) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " harus berupa angka");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}