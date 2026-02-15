package org.example.kurskino.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.kurskino.DB.UsersDB;
import org.example.kurskino.Gmail;
import org.example.kurskino.StartClass;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Random;

import static org.example.kurskino.controller.MainController.user;

public class RegisterController {
    UsersDB usersDB = new UsersDB();
    Gmail GM = new Gmail();
    @FXML
    private Button exitButton;
    @FXML
    private TextField loginField;
    @FXML
    private HBox emailAvailable;
    @FXML
    private TextField readCodeField;
    @FXML
    private TextField passwordField;
    @FXML
    private TextField passwordField2;
    @FXML
    private Label errorLabel;
    @FXML
    private Button enterButton;
    @FXML
    private Button registrButton;

    private int generatedConfirmationCode;
    private MainController mainController; // Reference to MainController

    // Setter method for MainController
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        readCodeField.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                int enteredCode = Integer.parseInt(newValue);
                if (enteredCode == generatedConfirmationCode) {
                    readCodeField.setStyle("-fx-text-fill: green;");
                    registrButton.setDisable(false);
                } else {
                    readCodeField.setStyle("-fx-text-fill: red;");
                    registrButton.setDisable(true);
                }
            } catch (NumberFormatException e) {
                readCodeField.setStyle("-fx-text-fill: red;");
                registrButton.setDisable(true);
            }
        });
    }

    @FXML
    private void handleExit() {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSendCode() {
        boolean notLogin = true;
        try {
            notLogin = usersDB.checkLogin(loginField.getText());
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace(); // Необходимо обработать ошибку
        }

        if (notLogin) {
            generatedConfirmationCode = new Random().nextInt(999999); // Генерация кода
            String sendCodeMessage = "ваш код подтверждения: " + generatedConfirmationCode;
            GM.sendEmail(loginField.getText(), "код подтверждения", sendCodeMessage);
            errorLabel.setText("сообщение отправлено");
        } else {
            errorLabel.setText("почта уже зарегистрирована");
            registrButton.setDisable(true);
        }
    }

    @FXML
    private void handleLogin() throws IOException {
        Stage stage = (Stage) enterButton.getScene().getWindow();
        stage.close();
        // Вызовите здесь метод для открытия окна входа
        openLoginWindow();
    }

    @FXML
    private void handleRegister() throws SQLException, ClassNotFoundException {
        if (!(loginField.getText().isEmpty()) &&
                !(passwordField.getText().isEmpty()) &&
                (passwordField.getText().equals(passwordField2.getText()))) {

            try {
                usersDB.setUser(loginField.getText(), passwordField.getText());
            } catch (SQLException | ClassNotFoundException e) {
                e.printStackTrace(); // Необходимо обработать ошибку
            }

            user.setLogin(loginField.getText());
            user.setIdRole(1);
            mainController.closeUsers(false);
            try {
                user.setId(usersDB.gerIdUser(loginField.getText()));
            } catch (SQLException | ClassNotFoundException e) {
                e.printStackTrace(); // Необходимо обработать ошибку
            }
            handleExit();
        } else {
            errorLabel.setText("ошибка регистрации");
        }
    }

    private void openLoginWindow() throws IOException {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        stage.setTitle("войти");

        FXMLLoader loader = new FXMLLoader(StartClass.class.getResource("login.fxml"));
        Parent root = loader.load();
        Scene registerScene = new Scene(root, 1920, 1080);
        registerScene.setFill(null);
        stage.setScene(registerScene);
        stage.show();
    }

}
