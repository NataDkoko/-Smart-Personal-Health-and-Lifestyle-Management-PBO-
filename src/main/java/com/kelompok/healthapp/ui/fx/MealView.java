package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.nutrition.FoodItem;
import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.model.nutrition.MealType;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MealView extends ScrollPane {

    private final AppContext ctx;
    private final List<FoodItem> draft = new ArrayList<>();

    private final ComboBox<MealType> typeBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final TextField calField = new TextField();
    private final TextField portionField = new TextField();
    private final TableView<FoodItem> draftTable = new TableView<>();
    private final Label draftTotalLabel = new Label();
    private final TableView<Meal> historyTable = new TableView<>();
    private final Label totalLabel = new Label();
    private final Label messageLabel = new Label();

    public MealView(AppContext ctx) {
        this.ctx = ctx;

        Label title = new Label("Makanan");
        title.getStyleClass().add(Styles.TITLE_2);

        // ----- bagian 1: form dan daftar sementara -----
        Label formTitle = new Label("Catat makanan");
        formTitle.getStyleClass().add(Styles.TITLE_4);

        typeBox.getItems().setAll(MealType.values());
        typeBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(MealType t) {
                return t == null ? "" : mealLabel(t);
            }

            @Override
            public MealType fromString(String s) {
                return null;
            }
        });
        typeBox.getSelectionModel().selectFirst();

        nameField.setPromptText("Nama makanan (mis. Nasi)");
        calField.setPromptText("Kalori / porsi");
        calField.setPrefWidth(120);
        portionField.setPromptText("Porsi");
        portionField.setPrefWidth(80);
        HBox.setHgrow(nameField, Priority.ALWAYS);

        Button addBtn = new Button("Tambah", new FontIcon(Material2AL.ADD));
        addBtn.setOnAction(e -> addToDraft());
        portionField.setOnAction(e -> addToDraft());

        HBox foodRow = new HBox(10, nameField, calField, portionField, addBtn);

        TableColumn<FoodItem, String> dNameCol = new TableColumn<>("Makanan");
        dNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        TableColumn<FoodItem, String> dCalCol = new TableColumn<>("Kalori / porsi");
        dCalCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%.0f", d.getValue().getCaloriesPerPortion())));
        TableColumn<FoodItem, String> dPortionCol = new TableColumn<>("Porsi");
        dPortionCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getPortions())));
        TableColumn<FoodItem, String> dSubCol = new TableColumn<>("Subtotal");
        dSubCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%.0f kkal", d.getValue().getTotalCalories())));
        draftTable.getColumns().addAll(dNameCol, dCalCol, dPortionCol, dSubCol);
        draftTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        draftTable.setPlaceholder(new Label("Belum ada makanan di daftar"));
        draftTable.setPrefHeight(150);

        Button removeBtn = new Button("Hapus terpilih", new FontIcon(Material2AL.DELETE));
        removeBtn.setOnAction(e -> removeFromDraft());
        Button saveBtn = new Button("Simpan makanan", new FontIcon(Material2AL.CHECK));
        saveBtn.getStyleClass().add(Styles.ACCENT);
        saveBtn.setOnAction(e -> saveMeal());

        draftTotalLabel.getStyleClass().add(Styles.TEXT_MUTED);
        HBox actions = new HBox(10, draftTotalLabel, removeBtn, saveBtn);
        actions.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        HBox.setHgrow(draftTotalLabel, Priority.ALWAYS);
        draftTotalLabel.setMaxWidth(Double.MAX_VALUE);

        VBox formCard = new VBox(10, formTitle, typeBox, foodRow, draftTable, actions);
        formCard.setPadding(new Insets(14));
        formCard.setStyle("-fx-background-color: -color-bg-subtle; -fx-background-radius: 10;");

        hideMessage();

        // ----- bagian 2: riwayat hari ini -----
        Label historyTitle = new Label("Makanan hari ini");
        historyTitle.getStyleClass().add(Styles.TITLE_4);

        TableColumn<Meal, String> hTypeCol = new TableColumn<>("Waktu makan");
        hTypeCol.setCellValueFactory(d -> new SimpleStringProperty(mealLabel(d.getValue().getType())));
        TableColumn<Meal, String> hFoodCol = new TableColumn<>("Isi");
        hFoodCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFoods().stream()
                        .map(FoodItem::getName)
                        .collect(Collectors.joining(", "))));
        TableColumn<Meal, String> hCalCol = new TableColumn<>("Total kalori");
        hCalCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%.0f kkal", d.getValue().getTotalCalories())));
        historyTable.getColumns().addAll(hTypeCol, hFoodCol, hCalCol);
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        historyTable.setPlaceholder(new Label("Belum ada makanan hari ini"));
        historyTable.setPrefHeight(200);

        totalLabel.getStyleClass().add(Styles.TITLE_4);

        VBox root = new VBox(16, title, formCard, messageLabel,
                historyTitle, historyTable, totalLabel);
        root.setPadding(new Insets(0, 8, 8, 0));

        setContent(root);
        setFitToWidth(true);
        setStyle("-fx-background-color: transparent;");

        refreshDraft();
        refreshHistory();
    }

    private void addToDraft() {
        hideMessage();
        try {
            String name = nameField.getText().trim();
            double cal = parseNumber(calField.getText(), "Kalori per porsi");
            double portions = parseNumber(portionField.getText(), "Jumlah porsi");

            FoodItem item = new FoodItem(name, cal, portions); // validasi ada di sini
            draft.add(item);

            nameField.clear();
            calField.clear();
            portionField.clear();
            nameField.requestFocus();
            refreshDraft();
        } catch (InvalidInputException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void removeFromDraft() {
        FoodItem selected = draftTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            draft.remove(selected);
            refreshDraft();
        }
    }

    private void saveMeal() {
        hideMessage();
        if (draft.isEmpty()) {
            showMessage("Tambahkan minimal satu makanan dulu", true);
            return;
        }
        try {
            Meal meal = new Meal(typeBox.getValue());
            for (FoodItem f : draft) {
                meal.addFood(f.getName(), f.getCaloriesPerPortion(), f.getPortions());
            }
            meal.setUserId(ctx.getCurrentUser().getId());
            ctx.getNutritionService().addMeal(meal);

            draft.clear();
            refreshDraft();
            refreshHistory();
            showMessage(String.format("Tersimpan. Total kalori: %.0f kkal",
                    meal.getTotalCalories()), false);
        } catch (RuntimeException e) {
            showMessage("Gagal menyimpan: " + e.getMessage(), true);
        }
    }

    private void refreshDraft() {
        draftTable.getItems().setAll(draft);
        double total = draft.stream().mapToDouble(FoodItem::getTotalCalories).sum();
        draftTotalLabel.setText(String.format("Total daftar ini: %.0f kkal", total));
    }

    private void refreshHistory() {
        String uid = ctx.getCurrentUser().getId();
        LocalDate today = LocalDate.now();
        List<Meal> meals = ctx.getNutritionService().getByDate(today).stream()
                .filter(m -> uid.equals(m.getUserId()))
                .toList();
        historyTable.getItems().setAll(meals);
        totalLabel.setText(String.format("Total kalori masuk hari ini: %.0f kkal",
                ctx.getNutritionService().getTotalCaloriesIn(uid, today)));
    }

    private double parseNumber(String text, String label) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " harus berupa angka");
        }
    }

    private String mealLabel(MealType type) {
        return switch (type) {
            case BREAKFAST -> "Sarapan";
            case LUNCH -> "Makan siang";
            case DINNER -> "Makan malam";
            case SNACK -> "Camilan";
        };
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