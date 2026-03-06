package uz.dasturlash.authtest;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LoginView {
    private final Stage stage;
    private final AuthService authService;

    public LoginView(Stage stage, AuthService authService) {
        this.stage = stage;
        this.authService = authService;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0B1220; -fx-padding: 32;");

        VBox card = new VBox(16);
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(460);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: #111A2E; -fx-background-radius: 16; -fx-border-color: rgba(255,255,255,0.08); -fx-border-radius: 16;");

        Label title = new Label("Auth Dashboard");
        title.setStyle("-fx-text-fill: #F8FAFF; -fx-font-size: 26px; -fx-font-weight: 700;");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: transparent;");

        Tab loginTab = new Tab("Kirish");
        loginTab.setContent(buildLoginForm());

        Tab registerTab = new Tab("Ro'yxatdan o'tish");
        registerTab.setContent(buildRegisterForm());

        tabPane.getTabs().addAll(loginTab, registerTab);

        card.getChildren().addAll(title, tabPane);
        root.setCenter(card);
        BorderPane.setAlignment(card, Pos.CENTER);

        return new Scene(root, 1100, 700);
    }

    private VBox buildRegisterForm() {
        VBox form = new VBox(12);
        form.setPadding(new Insets(14, 4, 4, 4));

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone number");
        styleInput(phoneField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        styleInput(passwordField);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #9FB0CF; -fx-font-size: 13px;");

        Button registerButton = new Button("Ro'yxatdan o'tish");
        registerButton.setPrefHeight(44);
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle("-fx-background-color: #2F6BFF; -fx-text-fill: white; -fx-background-radius: 12; -fx-font-size: 14px; -fx-font-weight: 700;");
        registerButton.setOnAction(event -> {
            String phoneNumber = phoneField.getText().trim();
            String password = passwordField.getText();

            if (phoneNumber.isBlank() || password.isBlank()) {
                statusLabel.setStyle("-fx-text-fill: #FF8A8A;");
                statusLabel.setText("Phone number va password bo'sh bo'lmasin.");
                return;
            }

            try {
                authService.register("Unknown", phoneNumber, password);
                statusLabel.setStyle("-fx-text-fill: #7BE0A2;");
                statusLabel.setText("Ro'yxatdan o'tish muvaffaqiyatli.");
                phoneField.clear();
                passwordField.clear();
            } catch (SQLException e) {
                statusLabel.setStyle("-fx-text-fill: #FF8A8A;");
                if (e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")) {
                    statusLabel.setText("Bu phone number allaqachon mavjud.");
                } else {
                    statusLabel.setText("Xatolik: " + e.getMessage());
                }
            }
        });

        form.getChildren().addAll(phoneField, passwordField, registerButton, statusLabel);
        return form;
    }

    private VBox buildLoginForm() {
        VBox form = new VBox(12);
        form.setPadding(new Insets(14, 4, 4, 4));

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone number");
        styleInput(phoneField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        styleInput(passwordField);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #9FB0CF; -fx-font-size: 13px;");

        Button loginButton = new Button("Kirish");
        loginButton.setPrefHeight(44);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle("-fx-background-color: #2F6BFF; -fx-text-fill: white; -fx-background-radius: 12; -fx-font-size: 14px; -fx-font-weight: 700;");
        loginButton.setOnAction(event -> {
            String phoneNumber = phoneField.getText().trim();
            String password = passwordField.getText();

            if (phoneNumber.isBlank() || password.isBlank()) {
                statusLabel.setStyle("-fx-text-fill: #FF8A8A;");
                statusLabel.setText("Phone number va password bo'sh bo'lmasin.");
                return;
            }

            try {
                boolean ok = authService.login(phoneNumber, password);
                if (ok) {
                    ChatView chatView = new ChatView(stage, phoneNumber);
                    stage.setScene(chatView.createScene());
                } else {
                    statusLabel.setStyle("-fx-text-fill: #FF8A8A;");
                    statusLabel.setText("Phone number yoki password noto'g'ri.");
                }
            } catch (SQLException e) {
                statusLabel.setStyle("-fx-text-fill: #FF8A8A;");
                statusLabel.setText("Xatolik: " + e.getMessage());
            }
        });

        form.getChildren().addAll(phoneField, passwordField, loginButton, statusLabel);
        return form;
    }

    private void styleInput(TextInputControl input) {
        input.setPrefHeight(44);
        input.setStyle("-fx-background-color: #0F182B; -fx-text-fill: #F8FAFF; -fx-prompt-text-fill: #7D8CAA; -fx-background-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-radius: 12;");
    }
}
