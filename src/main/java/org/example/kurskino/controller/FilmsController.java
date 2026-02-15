package org.example.kurskino.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.StrokeType;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.kurskino.DB.FilmsDB;
import org.example.kurskino.Gmail;
import org.example.kurskino.StartClass;
import org.example.kurskino.models.CinemaSeans;
import org.example.kurskino.models.Films;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.example.kurskino.controller.MainController.user;

public class FilmsController {

    FilmsDB db = new FilmsDB();
    Gmail GM = new Gmail();
    @FXML
    private ImageView image;
    @FXML
    private Button byTicket;
    @FXML
    private Label country;
    @FXML
    private Label time;
    @FXML
    private Label genre;
    @FXML
    private Label info;
    @FXML
    private WebView webView;
    @FXML
    private Label name;
    @FXML
    private Button back;
    @FXML
    private Button adminEdit;

    boolean adminBoolenAddit = false;

    @FXML
    private Button adminSaved;

    private Films currentFilm;
    private MainController mainController; // Ссылка на MainController



    // метод для установки ссылки на MainController
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    void backClick(MouseEvent event) throws IOException {
        // Очищаем WebEngine перед переходом назад
        webView.getEngine().loadContent("");;
        Stage stage = (Stage) byTicket.getScene().getWindow();
        mainController.backToMainMenu(stage);
    }


    //открывает окно при нажатии на кнопку купить билет в окне отображается выбор сеанса
    @FXML
    void byClick(MouseEvent event) throws SQLException, ClassNotFoundException {
        Stage bookingWindow = new Stage();
        bookingWindow.initStyle(StageStyle.UNDECORATED);

        // Настройка модального окна
        bookingWindow.initModality(Modality.APPLICATION_MODAL);
        bookingWindow.setTitle("Выбор места");
        bookingWindow.setMinWidth(250);
        bookingWindow.setScene(openSelectSeans(bookingWindow));
        bookingWindow.showAndWait();// Ожидание закрытия окна
    }

    //метод для открытия сеанса
    public Scene openSelectSeans(Stage bookingWindow) throws SQLException, ClassNotFoundException {
        Integer idFilm = currentFilm.getid();

        // Кнопка выхода
        Button exitButton = new Button("Выход");
        exitButton.getStyleClass().add("buttonRed");
        exitButton.setOnAction(e -> bookingWindow.close());

        ArrayList<Integer> idKinoteatrList = db.getAllKinoteatr(); // Получаем все кинотеатры
        ArrayList<CinemaSeans> cinemaSeansList = db.getDateSeans(idFilm); // Получаем сеансы для выбранного фильма

        VBox nameKinoteatr = new VBox(10); // VBox для названий кинотеатров и сеансов
        for (Integer idKinoteatr : idKinoteatrList) {
            HBox dateHBox = new HBox(10); // HBox для отображения сеансов

            for (CinemaSeans seans : cinemaSeansList) {
                if (seans.getIdKinoteatr().equals(idKinoteatr)) {
                    Button butZal = new Button(seans.getDate()); // Кнопка для выбора сеанса
                    butZal.setPrefWidth(100.0);
                    butZal.getStyleClass().add("button");
                    butZal.setOnAction(e -> {
                        try {
                            bookingWindow.setScene(getSceneZal(seans.getZal(), bookingWindow, seans)); // Открытие зала
                        } catch (SQLException | ClassNotFoundException ex) {
                            ex.printStackTrace();
                        }
                    });
                    dateHBox.getChildren().add(butZal);
                }
            }

            // Создаем ScrollPane для горизонтальной прокрутки
            ScrollPane scrollPane = new ScrollPane(dateHBox);
            scrollPane.setFitToHeight(true); // Устанавливаем высоту ScrollPane
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS); // Всегда показывать горизонтальный скроллбар
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Скрыть вертикальный скроллбар

            Label addressKinoteatr = new Label(db.getKinoteatrAddress(idKinoteatr)); // Адрес кинотеатра
            nameKinoteatr.getChildren().addAll(addressKinoteatr, scrollPane); // Добавляем адрес и ScrollPane в VBox
        }

        VBox layout = new VBox(10); // Основной контейнер окна
        layout.setPadding(new Insets(20));
        layout.getStylesheets().add(StartClass.class.getResource("CSS.css").toExternalForm());
        layout.getStyleClass().add("backgroundTicket");
        layout.setStyle("-fx-border-color: black; -fx-border-width: 2;");

        layout.getChildren().addAll(exitButton, nameKinoteatr);

        Scene scene = new Scene(layout, 500, 400); // Устанавливаем размер сцены
        return scene;
    }

    //получаем сцену с расположением зала для покупки места
    public Scene getSceneZal(Integer idZal,Stage bookingWindow,CinemaSeans seans) throws SQLException, ClassNotFoundException {
        //основной элемент сцены
        VBox vBox = new VBox();
        vBox.setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
        vBox.setAlignment(Pos.CENTER);
        vBox.setPadding(new Insets(20, 30, 20, 30));// Задаем внутренние отступы

        HBox closeBox = new HBox();
        // Кнопка выхода
        Button exitButton = new Button("Выход");
        exitButton.setOnAction(e -> bookingWindow.close());

        // Кнопка выхода
        Button backButton = new Button("Назад");
        backButton.setOnAction(e -> {
            try {
                bookingWindow.setScene(openSelectSeans(bookingWindow)); // Возврат к выбору сеанса
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            } catch (ClassNotFoundException ex) {
                throw new RuntimeException(ex);
            }

        });

        closeBox.getChildren().addAll(exitButton,backButton);

        //экран зала
        Arc arc = new Arc(100, 100, 300, 50, 45, 90);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.RED);
        arc.setStrokeWidth(3);
        arc.setStrokeType(StrokeType.INSIDE);

        //на нем отображены все места
        GridPane gridPaneZal = new GridPane();
        gridPaneZal.setPadding(new Insets(50, 0, 0, 0)); // Внешний отступ:
        gridPaneZal.setAlignment(Pos.CENTER); // Выравнивание GridPane по центру
        gridPaneZal.setHgap(10); // Установка горизонтального промежутка между кнопками
        gridPaneZal.setVgap(10); // Установка вертикального промежутка между кнопками

        Label seatSelectedLabel = new Label();// отображает какие билеты выбраны
        Label enterUsers = new Label();
        if(user.getId() == 0){
            enterUsers.setText("Внимание для покупки билета надо войти или зарегистрироваться в свой аккаунт");
        }

        boolean[][] booleanZal = db.getRow(idZal);//массив мест

        boolean[][] dezableSeat = new boolean[booleanZal.length][booleanZal[1].length];//массив занятых мест
        dezableSeat = db.getDizable(seans.getIdSeans(),dezableSeat);

        boolean[][] selectSeat = new boolean[booleanZal.length][booleanZal[1].length];//массив выбранных мест
        for (int i = 0; i < selectSeat.length; i++) {
            Arrays.fill(selectSeat[i], false);
        }

        //создание всех мест
        for (int i = 0; i < booleanZal.length; i++){
            Integer nomber = 1;
            for (int j = 0; j < booleanZal[i].length; j++){
                if (booleanZal[i][j]){
                    ToggleButton seat = new ToggleButton(String.valueOf(nomber));
                    seat.getStyleClass().add("custom-toggle-button");
                    if(dezableSeat[i][j]){
                        seat.setDisable(true);
                    }
                    int finalI = i;
                    int finalJ = j;
                    seat.setOnAction(actionEvent -> {
                        selectSeat[finalI][finalJ] = !selectSeat[finalI][finalJ];
                        setSeatSelectedLabel(seatSelectedLabel, selectSeat, booleanZal,seans); // Обновление выбранных мест
                    });
                    seat.setPrefWidth(30);
                    seat.setPrefHeight(30);
                    nomber++;
                    gridPaneZal.add(seat,j,i);
                }
            }
        }


        // Кнопка для подтверждения выбора места
        Button confirmButton = new Button("Купить");
        confirmButton.setOnAction(e -> {
            if (user.getId() == 0){
                try {
                    mainController.openLoginWindow();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }else {
                openConfirmBy(confirmButton, seatSelectedLabel,seans);
            }
        });


        //задаем все элементы главному и задаем главный элемент сцене
        vBox.getChildren().addAll(closeBox,arc,gridPaneZal,seatSelectedLabel,confirmButton,enterUsers);
        vBox.getStylesheets().add(StartClass.class.getResource("CSS.css").toExternalForm());
        vBox.getStyleClass().add("backgroundTicket");
        Scene sceneZal = new Scene(vBox);
        return sceneZal;
    }

    //метод для обновления выбранных мест
    private void setSeatSelectedLabel(Label seatSelectedLabel, boolean[][] selectSeat,boolean[][] booleanZal,CinemaSeans seans) {
        StringBuilder selectSeats = new StringBuilder(); // Используем StringBuilder для эффективной конкатенации
        Integer price = 0;
        for (int i = 0; i < booleanZal.length; i++){
            Integer nomber = 1;
            for (int j = 0; j < booleanZal[i].length; j++) {
                if (booleanZal[i][j]) {
                    if (selectSeat[i][j]) { // Проверяем, выбрано ли место
                        selectSeats.append(" Ряд: ").append(i + 1).append(" Место: ").append(nomber).append(","); // Плюс 1 для читабельности
                        price = price + seans.getpPrice();
                    }
                    nomber++;
                }
            }
        }
        String newStr = selectSeats.toString().replaceAll("[,]$", "");//удалит последний символ если он,
        seatSelectedLabel.setText(newStr + " стоимость: " + price); // Установим текст на метку
    }

    //метод для открытия окна подтверждения покупки
    public void openConfirmBy(Button confirmButton,Label seatSelectedLabel,CinemaSeans seans) {
        // Создание окна подтверждения
        Stage confirmStage = new Stage();
        confirmStage.initModality(Modality.APPLICATION_MODAL); // Блокировка основного окна
        confirmStage.setTitle("Подтверждение покупки");

        VBox confirmBox = new VBox(10);
        confirmBox.setPadding(new Insets(20));
        confirmBox.setAlignment(Pos.CENTER);

        Label confirmLabel = new Label("Вы действительно хотите купить билеты" + seatSelectedLabel.getText() + "?");
        Button yesButton = new Button("Да");
        Button noButton = new Button("Нет");

        yesButton.setOnAction(yesEvent -> {
            Integer idOrders = 0;
            try {
                idOrders = db.setOrders(seans.getIdSeans(),seans.getZal(), user.getId());//создаем ордер покупки
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            List<int[]> seats = new ArrayList<>();

            // Регулярное выражение для поиска номеров ряда и места
            Pattern pattern = Pattern.compile("Ряд:?(\\s*\\d+\\s*)Место:?(\\s*\\d+\\s*)");
            Matcher matcher = pattern.matcher(seatSelectedLabel.getText());

            //перебираем строку пока не найдем все места
            Integer price = 0;
            while (matcher.find()) {
                int row = Integer.parseInt(matcher.group(1).trim());
                int seat = Integer.parseInt(matcher.group(2).trim());

                try {
                    db.setBookedSeat(idOrders,row,seat, seans.getZal());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
                seats.add(new int[] { row, seat });
                price = price + seans.getpPrice();
            }

            String message = new String(
                    "Номер Покупки: " + idOrders + "\n" +
                    "ваши места: " + seatSelectedLabel.getText());
            GM.sendEmail(user.getLogin(), "Ваши билеты",message);
            // Закрытие окна подтверждения и основного окна
            confirmStage.close();
            Stage mainStage = (Stage) confirmButton.getScene().getWindow();
            mainStage.close();
        });

        noButton.setOnAction(noEvent -> {
            confirmStage.close(); // Просто закрываем окно подтверждения
        });

        confirmBox.getChildren().addAll(confirmLabel, yesButton, noButton);
        Scene confirmScene = new Scene(confirmBox, 300, 100);
        confirmStage.setScene(confirmScene);
        confirmStage.show();
    }

    // Метод для установки фильма
    public void setFilm(Films film) {
        this.currentFilm = film;
        image.setImage(currentFilm.getImage().getImage());
        country.setText(currentFilm.getCountry());
        time.setText(currentFilm.getTime());
        genre.setText(currentFilm.getGenre());
        info.setText(currentFilm.getInfo());
        name.setText(currentFilm.getName());

        // Загружаем видео в WebView
        WebEngine webEngine = webView.getEngine();
        webEngine.load(currentFilm.getURL());
    }

    @FXML
    public void initialize() {
        info.setWrapText(true);
        if (user.getIdRole() == 2){
            adminEdit.setVisible(true);
        }else {
            adminEdit.setVisible(false);
            adminSaved.setVisible(false);
        }
    }

    TextField nameTextField = null;
    TextField webViewTextField = null;
    TextArea imageTextField = null;
    TextArea infoTextField = null;
    TextField genreTextField = null;
    TextField timeTextField = null;
    TextField countryTextField = null;
    @FXML
    void adminEditClick(MouseEvent event) {

        if (adminBoolenAddit) {
            name.setVisible(true);
            country.setVisible(true);
            time.setVisible(true);
            genre.setVisible(true);
            info.setVisible(true);
            image.setVisible(true);
            webView.setVisible(true);
            byTicket.setVisible(true);

            VBox vBoxText = (VBox) nameTextField.getParent();
            HBox hBoxImage = (HBox) imageTextField.getParent();
            StackPane stackPaneURL = (StackPane) webViewTextField.getParent();

            // Добавляем TextField и кнопку сохранения на экран
            vBoxText.getChildren().set(0, name);
            vBoxText.getChildren().set(1, country);
            vBoxText.getChildren().set(2, time);
            vBoxText.getChildren().set(3, genre);
            vBoxText.getChildren().set(4, info);
            hBoxImage.getChildren().set(0, image);
            stackPaneURL.getChildren().set(1, webView);


            adminBoolenAddit = !adminBoolenAddit;
            adminSaved.setVisible(false);
        } else {

            VBox vBoxText = (VBox) name.getParent();
            HBox hBoxImage = (HBox) image.getParent();
            StackPane stackPaneURL = (StackPane) webView.getParent();

            String nameText = name.getText();
            String countryText = country.getText();
            String timeText = time.getText();
            String genreText = genre.getText();
            String infoText = info.getText();
            String imageText = image.getImage().getUrl();
            String webViewText = currentFilm.getURL();

            // Создаем новый TextField с текущим текстом
            nameTextField = new TextField(nameText);
            countryTextField = new TextField(countryText);
            timeTextField = new TextField(timeText);
            genreTextField = new TextField(genreText);
            infoTextField = new TextArea(infoText);
            infoTextField.setWrapText(true);
            infoTextField.setMinHeight(200.0);
            imageTextField = new TextArea(imageText);
            imageTextField.setWrapText(true);
            imageTextField.setMinHeight(50.0);
            webViewTextField = new TextField(webViewText);

            // Добавляем TextField и кнопку сохранения на экран
            vBoxText.getChildren().set(0, nameTextField);
            vBoxText.getChildren().set(1, countryTextField);
            vBoxText.getChildren().set(2, timeTextField);
            vBoxText.getChildren().set(3, genreTextField);
            vBoxText.getChildren().set(4, infoTextField);
            hBoxImage.getChildren().set(0, imageTextField);
            stackPaneURL.getChildren().set(1, webViewTextField);

            // Удаляем старый Label
            name.setVisible(false);
            country.setVisible(false);
            time.setVisible(false);
            genre.setVisible(false);
            info.setVisible(false);
            image.setVisible(false);
            webView.setVisible(false);
            byTicket.setVisible(false);

            adminBoolenAddit = !adminBoolenAddit;
            adminSaved.setVisible(true);
        }
    }

    @FXML
    void adminSavedClick(MouseEvent event) throws SQLException, ClassNotFoundException {
        db.updateFilm(nameTextField.getText(),countryTextField.getText(),genreTextField.getText(),
                Time.valueOf(timeTextField.getText()),infoTextField.getText(),imageTextField.getText(),webViewTextField.getText(),currentFilm.getid());
        name.setVisible(true);
        country.setVisible(true);
        time.setVisible(true);
        genre.setVisible(true);
        info.setVisible(true);
        image.setVisible(true);
        webView.setVisible(true);
        byTicket.setVisible(true);

        VBox vBoxText = (VBox) nameTextField.getParent();
        HBox hBoxImage = (HBox) imageTextField.getParent();
        StackPane stackPaneURL = (StackPane) webViewTextField.getParent();

        // Добавляем TextField и кнопку сохранения на экран
        vBoxText.getChildren().set(0, name);
        vBoxText.getChildren().set(1, country);
        vBoxText.getChildren().set(2, time);
        vBoxText.getChildren().set(3, genre);
        vBoxText.getChildren().set(4, info);
        hBoxImage.getChildren().set(0, image);
        stackPaneURL.getChildren().set(1, webView);


        adminBoolenAddit = !adminBoolenAddit;
        adminSaved.setVisible(false);
    }

}