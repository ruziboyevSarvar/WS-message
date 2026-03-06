package uz.dasturlash.authtest;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Db.init();
        WsServerManager.startIfNeeded();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/uz/dasturlash/authtest/sign-in-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 960, 540);
        stage.setTitle("Sign In");
        stage.setScene(scene);
        stage.show();
    }
}
