package uz.dasturlash.authtest;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public class AuthController {
    private final AuthService authService = new AuthService();

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField signUpPhoneField;

    @FXML
    private PasswordField signUpPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label signUpMessageLabel;

    @FXML
    private TextField signInPhoneField;

    @FXML
    private PasswordField signInPasswordField;

    @FXML
    private Label signInMessageLabel;

    @FXML
    private void handleSignIn(ActionEvent event) {
        if (signInPhoneField == null || signInPasswordField == null || signInMessageLabel == null) {
            return;
        }

        String phoneNumber = signInPhoneField.getText().trim();
        String password = signInPasswordField.getText();

        if (phoneNumber.isBlank() || password.isBlank()) {
            signInMessageLabel.setText("Phone number va passwordni kiriting.");
            return;
        }

        try {
            boolean ok = authService.login(phoneNumber, password);
            if (ok) {
                Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
                stage.setScene(new ChatView(stage, phoneNumber).createScene());
                stage.setTitle("Chat Dashboard");
                stage.show();
            } else {
                signInMessageLabel.setText("Phone number yoki password noto'g'ri.");
            }
        } catch (SQLException e) {
            signInMessageLabel.setText("Xatolik: " + e.getMessage());
        }
    }

    @FXML
    private void handleSignUp(ActionEvent event) {
        if (fullNameField == null || signUpPhoneField == null || signUpPasswordField == null ||
                confirmPasswordField == null || signUpMessageLabel == null) {
            return;
        }

        String fullName = fullNameField.getText().trim();
        String phoneNumber = signUpPhoneField.getText().trim();
        String password = signUpPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (fullName.isBlank() || phoneNumber.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            signUpMessageLabel.setText("Barcha maydonlarni to'ldiring.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            signUpMessageLabel.setText("Confirm password mos emas.");
            return;
        }

        try {
            authService.register(fullName, phoneNumber, password);
            loadScene(event, "sign-in-view.fxml", "Sign In");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")) {
                signUpMessageLabel.setText("Bu phone number allaqachon mavjud.");
            } else {
                signUpMessageLabel.setText("Xatolik: " + e.getMessage());
            }
        } catch (IOException e) {
            signUpMessageLabel.setText("Sahifani ochishda xatolik.");
        }
    }

    @FXML
    private void openSignUp(ActionEvent event) throws IOException {
        loadScene(event, "sign-up-view.fxml", "Sign Up");
    }

    @FXML
    private void openSignIn(ActionEvent event) throws IOException {
        loadScene(event, "sign-in-view.fxml", "Sign In");
    }

    @FXML
    private void openHome(ActionEvent event) throws IOException {
        loadScene(event, "hello-view.fxml", "Auth Test");
    }

    private void loadScene(ActionEvent event, String viewName, String title) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(HelloApplication.class.getResource("/uz/dasturlash/authtest/" + viewName)));
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root, 960, 540));
        stage.setTitle(title);
        stage.show();
    }
}
