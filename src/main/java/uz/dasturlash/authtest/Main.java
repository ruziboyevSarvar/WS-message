package uz.dasturlash.authtest;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Db.init();
        WsServerManager.startIfNeeded();

        AuthService authService = new AuthService();
        LoginView loginView = new LoginView(stage, authService);
        Scene scene = loginView.createScene();

        stage.setTitle("Auth Chat");
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
