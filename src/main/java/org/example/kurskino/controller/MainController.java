package org.example.kurskino.controller;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.kurskino.DB.FilmsDB;
import org.example.kurskino.DB.UsersDB;
import org.example.kurskino.Gmail;
import org.example.kurskino.StartClass;
import org.example.kurskino.models.Films;
import javafx.scene.input.MouseEvent;
import org.example.kurskino.models.User;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Time;
import java.util.*;

public class MainController {

    FilmsDB db = new FilmsDB();
    static User user = new User(0, "", 1);

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private Button enter;
    @FXML
    private Button close;
    ToggleGroup group = new ToggleGroup();
    @FXML
    void enterClick(MouseEvent event) throws IOException {
        openLoginWindow(); // Открываем окно входа
    }
    public void openLoginWindow() throws IOException {
        Stage registerStage = new Stage();
        registerStage.initStyle(StageStyle.UNDECORATED);
        registerStage.initModality(Modality.APPLICATION_MODAL);
        registerStage.initStyle(StageStyle.TRANSPARENT);
        registerStage.setTitle("войти");

        FXMLLoader loader = new FXMLLoader(StartClass.class.getResource("login.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setMainController(this);

        Scene registerScene = new Scene(root, 1920, 1080);
        registerScene.setFill(null);
        registerStage.setScene(registerScene);
        registerStage.centerOnScreen();
        registerStage.show();
    }

    @FXML
    void closeClick(MouseEvent event) throws SQLException, ClassNotFoundException {
        closeUsers(true);
    }

    public void closeUsers(boolean s) throws SQLException, ClassNotFoundException {
        if (s){
            enter.setVisible(true);
            close.setVisible(false);
            user.setDefalt();
            initialize();
        }else{
            enter.setVisible(false);
            close.setVisible(true);
            initialize();
        }

    }
    @FXML
    public VBox root;

    @FXML
    private GridPane gridPane;

    // Стек для управления сценами
    private Stack<Scene> sceneStack = new Stack<>();

    @FXML
    public void initialize() throws SQLException, ClassNotFoundException {
        // Убираем горизонтальную прокрутку
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        // Задаем ширину `GridPane`
        root.setAlignment(Pos.CENTER); // Центрируем все
        gridPane.getChildren().clear();
        setFilms();

        //обработка роли пользователя
        if(user.getIdRole() == 2){
            adminAdd.setVisible(true);
            adminDelete.setVisible(true);
            adminSeans.setVisible(true);
        }else {
            adminAdd.setVisible(false);
            adminDelete.setVisible(false);
            adminSeans.setVisible(false);
        }
    }

    //метод для добавления в таблицу фильмов
    public void setFilms() throws SQLException, ClassNotFoundException {
        int row = 0;
        int column = 0;
        int countColumn = 3;
        ArrayList<Films> filmsList = db.getFilms();
        for (Films film : filmsList) {
            VBox movieCard = createMovieCard(film);// Задаем `GridPane.setHgrow` для обоих элементов
            movieCard.setOnMouseClicked(event -> {
                try {
                    openFilmDetails(film); // Метод для открытия деталей о фильме
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            gridPane.add(movieCard, column, row);
            column++;
            if (column > countColumn - 1) { // 3 колонки
                column = 0;
                row++;
            }
            gridPane.setMaxWidth(movieCard.getMaxWidth() * countColumn);
        }
    }

    //метод для создания карточки фильма
    public VBox createMovieCard(Films film) {
        VBox movieCard = new VBox();

        ImageView imageView = film.getImage();
        movieCard.setMaxWidth(250);

        Label name = new Label(film.getName());
        name.setFont(new Font(20.0));
        name.setFont(new Font("Arial", 18));
        name.setStyle("-fx-text-fill: #ffffff; ");

        //для админ панели выбор фильма
        if (user.getIdRole() == 2){
            RadioButton radioButton = new RadioButton();
            radioButton.setToggleGroup(group);
            radioButton.setUserData(film);
            movieCard.getChildren().addAll(imageView, name,radioButton);
        }else {
            movieCard.getChildren().addAll(imageView, name);
        }
        movieCard.setStyle("-fx-padding: 10; -fx-alignment: center;");

        return movieCard;
    }

    // Метод для открытия деталей о фильме
    private void openFilmDetails(Films film) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(StartClass.class.getResource("films.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // Получаем контроллер FilmsController
        FilmsController filmsController = fxmlLoader.getController();
        // Устанавливаем фильм
        filmsController.setFilm(film);
        filmsController.setMainController(this); // Передаем ссылку на MainController

        // Сохранение текущей сцены в стек
        sceneStack.push(gridPane.getScene());

        Stage stage = (Stage) gridPane.getScene().getWindow(); // Получаем текущий Stage
        stage.setScene(scene); // Устанавливаем новую сцену
        stage.setTitle("Детали фильма: " + film.getName()); // Заголовок окна
    }

    public void backToMainMenu(Stage stage) throws IOException {
        if (!sceneStack.isEmpty()) {
            // Вернуться на предыдущую сцену
            Scene previousScene = sceneStack.pop();
            stage.setScene(previousScene);
        }
    }

    @FXML
    private Button adminAdd;

    @FXML
    private Button adminDelete;

    @FXML
    void adminAdd(MouseEvent event) {
        Stage addFilmStage = new Stage();
        addFilmStage.setTitle("Добавить фильм");

        // Создаем форму
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setVgap(8);
        grid.setHgap(10);

        // Поля ввода

        TextField nameField = new TextField();
        nameField.setPromptText("Название");

        TextField genreField = new TextField();
        genreField.setPromptText("Жанр");

        TextField countryField = new TextField();
        countryField.setPromptText("Страна");

        TextField timeField = new TextField();
        timeField.setPromptText("HH:MM:SS");

        Label timeLabel = new Label();

        timeField.textProperty().addListener((observable, oldValue, newValue) -> {
                    if (isValidDate(newValue)) {
                        timeLabel.setText("Корректный формат даты.");
                        timeLabel.setStyle("-fx-text-fill: green;");
                    } else {
                        timeLabel.setText(" Используйте HH:MM:SS.");
                        timeLabel.setStyle("-fx-text-fill: red;");
                    }
                });

        TextArea infoArea = new TextArea();
        infoArea.setPromptText("Описание");

        TextField imageUrlField = new TextField();
        imageUrlField.setPromptText("URL изображения");

        TextField imageViewField = new TextField();
        imageUrlField.setPromptText("URL трэйлера");

        ImageView imageView = new ImageView();
        imageView.setFitHeight(150);
        imageView.setFitWidth(150);

        // Кнопка для добавления фильма
        Button addButton = new Button("Добавить");
        addButton.setOnAction(event2 -> {
            // Здесь вы можете добавить логику для сохранения фильма
            String name = nameField.getText();
            String genre = genreField.getText();
            String country = countryField.getText();
            String time = timeField.getText();
            String info = infoArea.getText();
            String image = imageUrlField.getText();
            String URL = imageViewField.getText();
            try {
                db.setFilm(name,genre,country, Time.valueOf(time),info,image,URL);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            //Films film = new Films(id, name, genre, country, info, imageView, imageViewField);
            gridPane.getChildren().clear();
            try {
                setFilms();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            // Закрытие окна после добавления
            addFilmStage.close();
        });

        // Добавление элементов на форму

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Жанр:"), 0, 1);
        grid.add(genreField, 1, 1);

        grid.add(new Label("Страна:"), 0, 2);
        grid.add(countryField, 1, 2);

        grid.add(timeLabel, 0, 3);
        grid.add(timeField, 1, 3);

        grid.add(new Label("Описание:"), 0, 4);
        grid.add(infoArea, 1, 4);

        grid.add(new Label("URL изображения:"), 0, 5);
        grid.add(imageUrlField, 1, 5);

        grid.add(new Label("URL трейлера на VKvideo:"), 0, 6);
        grid.add(imageViewField, 1, 6);

        grid.add(addButton, 1, 7);

        Scene scene = new Scene(grid);

        addFilmStage.setScene(scene);
        addFilmStage.show();

    }
    private boolean isValidDate(String date) {
        // Проверяем формат HH:MM:SS
        String regex = "^([0-1][0-9]|2[0-3]):([0-5][0-9]):([0-5][0-9])$";
        return date.matches(regex);
    }

    @FXML
    void adminDlete(MouseEvent event) throws SQLException, ClassNotFoundException {
        Films film = (Films) group.getSelectedToggle().getUserData();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить фильм?");
        alert.setContentText("Фильм: " + film.getName());

        // Отображаем диалог и ждем ответа пользователя
        Optional<ButtonType> result = alert.showAndWait();

        // Проверяем, нажал ли пользователь кнопку "OK"
        if (result.isPresent() && result.get() == ButtonType.OK){
            db.deleteFilm(film.getid());
        }
    }

    @FXML
    private Button adminSeans;

    @FXML
    void adminSeansClick(MouseEvent event) throws SQLException, ClassNotFoundException, IOException {
        Stage registerStage = new Stage();
        registerStage.initStyle(StageStyle.UNDECORATED);
        registerStage.initModality(Modality.APPLICATION_MODAL);
        registerStage.initStyle(StageStyle.TRANSPARENT);
        registerStage.setTitle("войти");

        FXMLLoader loader = new FXMLLoader(StartClass.class.getResource("addSeans.fxml"));
        Parent root = loader.load();

        Scene registerScene = new Scene(root, 1920, 1080);
        registerScene.setFill(null);
        registerStage.setScene(registerScene);
        registerStage.centerOnScreen();
        registerStage.show();
    }

}
