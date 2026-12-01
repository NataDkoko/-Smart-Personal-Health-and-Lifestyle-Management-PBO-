package com.kelompok.healthapp.ui.fx;

import atlantafx.base.theme.PrimerLight;
import com.kelompok.healthapp.model.User;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class FxApp extends Application {

    private final AppContext ctx = new AppContext();
    private Scene scene;

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        scene = new Scene(createLoginView(), 900, 600);
        stage.setTitle("Smart Personal Health & Lifestyle");
        stage.setScene(scene);
        stage.show();
    }

    private LoginView createLoginView() {
        return new LoginView(ctx, this::onUserSelected, this::onRegister);
    }

    private void onUserSelected(User user) {
        ctx.setCurrentUser(user);
        scene.setRoot(new HomeView(ctx, this::onLogout));
    }

    private void onLogout() {
        ctx.setCurrentUser(null);
        scene.setRoot(createLoginView());
    }

    private void onRegister() {
        new Alert(Alert.AlertType.INFORMATION,
                "Form pendaftaran dibuat di langkah berikutnya.").show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}