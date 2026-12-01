package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.Styles;
import com.kelompok.healthapp.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.util.List;
import java.util.function.Consumer;

public class LoginView extends StackPane {

    public LoginView(AppContext ctx, Consumer<User> onSelected, Runnable onRegister) {
        Label title = new Label("Smart Health");
        title.setGraphic(new FontIcon(Material2AL.FAVORITE));
        title.getStyleClass().add(Styles.TITLE_2);

        Label subtitle = new Label("Pilih pengguna untuk melanjutkan");
        subtitle.getStyleClass().add(Styles.TEXT_MUTED);

        ListView<User> listView = new ListView<>();
        listView.setPlaceholder(new Label("Belum ada pengguna. Daftar dulu."));
        listView.setPrefHeight(220);
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(user.getName() + "  (" + user.getProfile().getAge()
                            + " th, " + user.getProfile().getWeightKg() + " kg)");
                    setGraphic(new FontIcon(Material2MZ.PERSON));
                }
            }
        });
        loadUsers(ctx, listView);

        Button selectBtn = new Button("Pilih", new FontIcon(Material2AL.ARROW_FORWARD));
        selectBtn.getStyleClass().add(Styles.ACCENT);
        selectBtn.setDisable(true);
        selectBtn.setOnAction(e ->
                onSelected.accept(listView.getSelectionModel().getSelectedItem()));
        listView.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, now) -> selectBtn.setDisable(now == null));

        Button registerBtn = new Button("Daftar baru", new FontIcon(Material2AL.ADD));
        registerBtn.setOnAction(e -> onRegister.run());

        HBox buttons = new HBox(10, registerBtn, selectBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(14, title, subtitle, listView, buttons);
        card.setPadding(new Insets(28));
        card.setMaxWidth(440);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.getStyleClass().add(Styles.ELEVATED_1);
        card.setStyle("-fx-background-color: -color-bg-default; -fx-background-radius: 12;");

        getChildren().add(card);
        setPadding(new Insets(24));
    }

    private void loadUsers(AppContext ctx, ListView<User> listView) {
        try {
            List<User> users = ctx.getUserRepo().findAll();
            listView.getItems().setAll(users);
        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Gagal memuat data pengguna: " + e.getMessage()).show();
        }
    }
}