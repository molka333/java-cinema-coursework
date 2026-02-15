package org.example.kurskino.controller;

import eu.hansolo.tilesfx.addons.Switch;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.kurskino.DB.FilmsDB;
import org.example.kurskino.models.CinemaSeans;
import org.example.kurskino.models.Films;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;


public class AddSeansController {
    FilmsDB db = new FilmsDB();

    @FXML
    private VBox vBoxZal;

    @FXML
    public void initialize() throws SQLException, ClassNotFoundException {
        getVBoxSeans();
    }

    public void getVBoxSeans() throws SQLException, ClassNotFoundException {

        Map<Integer, ArrayList<List<Integer>>> map =  db.getMapZal();
        Set<Integer> idZal = map.keySet();

        for (Integer idKinoteatr : idZal) {
            VBox gridVBox = new VBox();
            gridVBox.setSpacing(10);
            VBox.setMargin(gridVBox, new Insets(10)); // Установка внешних отступов для VBox
            gridVBox.setSpacing(5); // Установка отступов между элементами в vbox
            gridVBox.setStyle("-fx-border-color: blue; -fx-border-width: 1;");

            ArrayList<List<Integer>> zalList = map.get(idKinoteatr);

            Label addressKinoteatr = new Label(db.getKinoteatrAddress(idKinoteatr)); //названия кинотеатра

            gridVBox.getChildren().add(addressKinoteatr);
            GridPane gr = getZalsSeans(zalList);
            gridVBox.getChildren().add(gr);

            gridVBox.setMaxWidth(Double.MAX_VALUE);
            gridVBox.setMaxHeight(Double.MAX_VALUE);
            gridVBox.layout();
            vBoxZal.getChildren().add(gridVBox);
        }

    }

    public GridPane getZalsSeans(ArrayList<List<Integer>> zalList) throws SQLException, ClassNotFoundException {
        GridPane gridPane = new GridPane();
        gridPane.getStyleClass().add("grid-pane");
        // Получение текущей даты и времени
        LocalDateTime currentDateTime = LocalDateTime.now();
        ArrayList<Integer> countTimeMaxList = calculateRemainingHalfHours(currentDateTime);

        // Создание форматировщика для отображения времени
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd:MM:yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd:MM:yyyy HH:mm");


            //задаем метку для отображения даты
        Label dateLabel = new Label(currentDateTime.format(dateFormatter));
        dateLabel.getStyleClass().add("grid-item");
        gridPane.add(dateLabel, 1, 0); // Дата занимает всю строку

        // Заполнение GridPane оставшимися получасами
        int startCountTime = 0;
        int endcountTimeMax = 0;
        Map<String, Integer> timeColumnMap = new HashMap<>();

        ColumnConstraints columnConstraintss = new ColumnConstraints();
        columnConstraintss.setPrefWidth(100); // или любое предпочтительное значение
        gridPane.getColumnConstraints().add(columnConstraintss);

        for (int countTimeMax : countTimeMaxList) {
            endcountTimeMax = endcountTimeMax + countTimeMax;
            for (int countTime = startCountTime; countTime < endcountTimeMax; countTime++) {
                // Вычисляем время для текущего получаса
                LocalDateTime halfHourTime = roundUpToHalfHour(currentDateTime).plusMinutes(countTime * 30);
                String formattedTime = halfHourTime.format(timeFormatter);
                Label label = new Label(formattedTime);
                label.getStyleClass().add("grid-item");
                ColumnConstraints columnConstraints = new ColumnConstraints();
                columnConstraints.setPrefWidth(50); // или любое предпочтительное значение
                gridPane.getColumnConstraints().add(columnConstraints);
                gridPane.add(label, countTime + 1, 1);

                // Сохраняем отображение времени и соответствующего столбца
                timeColumnMap.put(currentDateTime.format(dateFormatter) + " " + formattedTime, countTime + 1);

                if (formattedTime.equals("00:00")) {
                    currentDateTime = currentDateTime.plusDays(1);
                    Label dateLabel2 = new Label(currentDateTime.format(dateFormatter));
                    dateLabel2.getStyleClass().add("grid-item");
                    gridPane.add(dateLabel2, countTime + 1, 0); // Дата занимает всю строку
                }
            }
            startCountTime = startCountTime + countTimeMax;
        }

        gridPane.setPrefHeight(200);
        gridPane.setPrefWidth(1920);
        gridPane.setMaxWidth(Double.MAX_VALUE);
        gridPane.setMaxHeight(Double.MAX_VALUE);


        // Заполнение GridPane залами
        int i = 2;
        for (List<Integer> zal : zalList) {
            // Предполагается, что zal.get(1) содержит нужную информацию о зале
            Label ZalLabel = new Label(String.valueOf(zal.get(1)));
            ZalLabel.getStyleClass().add("grid-item");
            gridPane.add(ZalLabel, 0, i);

            //добавление фильмов
            ArrayList<CinemaSeans> listSeans = db.getSelectDateSeans(currentDateTime.format(dateFormatter),zal.get(0));

            for (CinemaSeans cinemaSeans : listSeans){

                    String seansTimeString = cinemaSeans.getDate();

                    // Находим соответствующий столбец
                    Integer columnIndex = timeColumnMap.get(seansTimeString);
                    if (columnIndex != null) { // Проверяем, найден ли столбец
                        Label cineLabel = new Label(cinemaSeans.getName());
                        cineLabel.getStyleClass().add("grid-item");
                        cineLabel.setStyle("-fx-background-color: " + cinemaSeans.getColor());
                        cineLabel.setPrefWidth(cinemaSeans.getHalfHoursCount()*50.0);
                        System.out.println(cinemaSeans.getHalfHoursCount());
                        gridPane.add(cineLabel, columnIndex, i, cinemaSeans.getHalfHoursCount(),1); // Добавляем сеанс в соответствующий столбец
                }
            }
            i++;
        }

        return gridPane; // Возвращаем заполненный GridPane
    }

    public ArrayList<Integer> calculateRemainingHalfHours(LocalDateTime dateTime) {
        // Общее количество минут в дне
        final long totalMinutesInDay = 1440;

        // Вычисляем количество минут, прошедших с начала дня
        long minutesPassed = ChronoUnit.MINUTES.between(dateTime.toLocalDate().atStartOfDay(), dateTime);

        // Вычисляем оставшиеся минуты до конца дня
        long remainingMinutes = totalMinutesInDay - minutesPassed;

        ArrayList<Integer> arrayList = new ArrayList<>();
        int aa = (int) (remainingMinutes / 30);
        Collections.addAll(arrayList,aa, 48, 48, 48);
        // Возвращаем количество оставшихся получасов
        return arrayList;
    }

    public static LocalDateTime roundUpToHalfHour(LocalDateTime dateTime) {
        // Получаем минуты текущего времени
        int minutes = dateTime.getMinute();

        // Рассчитываем, сколько минут нужно добавить для округления до следующего получаса
        int minutesToAdd = (30 - (minutes % 30)) % 30;

        // Если минуты равны 0, то просто возвращаем текущее время
        if (minutesToAdd == 0) {
            return dateTime;
        }

        // Добавляем нужное количество минут к текущему времени
        return dateTime.plusMinutes(minutesToAdd);
    }

    @FXML
    void closeClick(MouseEvent event) {
        Stage stage = (Stage) vBoxZal.getScene().getWindow();
        stage.close();
    }

    private LocalTime selectedTime;
    @FXML
    void addClick(MouseEvent event) throws SQLException, ClassNotFoundException {
        Stage addFilmStage = new Stage();
        addFilmStage.setTitle("Добавить сеанс");

        // Создаем форму
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setVgap(8);
        grid.setHgap(10);

        // Поля ввода

        ComboBox<Films> nameCom = new ComboBox<>(FXCollections.observableArrayList(db.getFilms()));

        DatePicker datePicker = new DatePicker();

        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 12); // Часы от 0 до 23, начальное значение 12
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0); // Минуты от 0 до 59, начальное значение 0
        hourSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTime(hourSpinner, minuteSpinner));
        minuteSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTime(hourSpinner, minuteSpinner));

        TextField priceFild = new TextField();
        priceFild.setPromptText("цена");

        ComboBox<Integer> zalCom = new ComboBox<>(FXCollections.observableArrayList(db.getAllZal()));

        grid.add(new Label("зал:"), 0, 0);
        grid.add(zalCom, 1, 0);

        grid.add(new Label("Название:"), 0, 1);
        grid.add(nameCom, 1, 1);

        grid.add(new Label("дата и время:"), 0, 2);
        grid.add(datePicker, 1, 2);

        grid.add(hourSpinner, 0, 3);
        grid.add(minuteSpinner, 1, 3);

        grid.add(new Label("цена:"), 0, 4);
        grid.add(priceFild, 1, 4);

        Button addBut = new Button("добавить");
        addBut.setOnAction(actionEvent -> {
            try {
                if (datePicker.getValue() == null || selectedTime == null) {
                    System.err.println("Ошибка: Дата не выбрана."); // Проверка, выбрана ли дата
                    return;
                }

                db.addSeans(selectedTime,nameCom.getValue().getid(),datePicker.getValue(),zalCom.getValue(),Integer.parseInt(priceFild.getText()));
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: Неверный формат цены."); // Обработка неверного формата
            } catch (SQLException e) {
                System.err.println("Ошибка базы данных: " + e.getMessage()); // Обработка ошибок базы данных
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            addFilmStage.close();
        });

        grid.add(addBut,0,5);

        Scene scene = new Scene(grid);

        addFilmStage.setScene(scene);
        addFilmStage.show();
    }

    private void updateTime(Spinner<Integer> hourSpinner, Spinner<Integer> minuteSpinner) {
        selectedTime = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());

    }
}