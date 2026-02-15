package org.example.kurskino.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.kurskino.DB.UsersDB;
import org.example.kurskino.StartClass;

import java.io.IOException;
import java.sql.SQLException;

import static org.example.kurskino.controller.MainController.user;

public class LoginController {
    UsersDB usersDB = new UsersDB();

    @FXML
    private Button exitButton;
    @FXML
    private TextField loginField;
    @FXML
    private TextField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button enterButton;
    @FXML
    private Button registrButton;
    private MainController mainController; // Reference to MainController

    // Setter method for MainController
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        // Если необходимо, инициализация компонентов
    }

    @FXML
    private void handleExit() {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleLogin() throws SQLException, ClassNotFoundException {
        Integer id = 0;
        try {
            id = usersDB.checkLogin(loginField.getText(), passwordField.getText());
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace(); // Необходимо обработать ошибку
        }
        if (!loginField.getText().isEmpty() && !passwordField.getText().isEmpty() && id > 0) {
            user.setLogin(loginField.getText());
            user.setId(id);
            try {
                user.setIdRole(usersDB.getIdRole(id));
            } catch (SQLException | ClassNotFoundException e) {
                e.printStackTrace(); // Необходимо обработать ошибку
            }
            mainController.closeUsers(false);
            handleExit();
        } else {
            errorLabel.setText("ошибка входа");
        }
    }

    @FXML
    private void handleRegister() throws IOException {
        handleExit();
        openRegisterWindow();
    }

    private void openRegisterWindow() throws IOException {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        stage.setTitle("войти");

        FXMLLoader loader = new FXMLLoader(StartClass.class.getResource("register.fxml"));
        Parent root = loader.load();
        RegisterController registerController = loader.getController();
        registerController.setMainController(mainController);
        Scene registerScene = new Scene(root, 1920, 1080);
        registerScene.setFill(null);
        stage.setScene(registerScene);
        stage.show();
    }

}
