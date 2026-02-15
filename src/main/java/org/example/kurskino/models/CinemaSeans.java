package org.example.kurskino.models;

import javafx.scene.paint.Color;
import org.example.kurskino.DB.FilmsDB;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CinemaSeans {
    FilmsDB db = new FilmsDB();
    private Integer idSeans;
    private String date;
    private String time;
    private String name;
    private Integer idCinema;
    private Integer zal;
    private Integer price;
    private Integer idKinoteatr;
    private Integer HalfHoursCount;

    private String color;

    public CinemaSeans( Integer idSeans, Timestamp date, Integer zal,Integer price) throws SQLException, ClassNotFoundException {
        this.idSeans = idSeans;
        SimpleDateFormat formatter = new SimpleDateFormat("MM-dd HH:mm");
        String formattedDate = formatter.format(date);
        this.date = formattedDate;
        this.zal = zal;
        this.price = price;
        this.idKinoteatr = db.getKinoteatr(zal);
    }

    public CinemaSeans(Integer idSeans, Integer zal, String name,Integer idCinema, LocalDateTime date, Integer HalfHoursCount){
        this.idSeans = idSeans;
        this.zal = zal;
        this.name = name;
        this.idCinema = idCinema;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd:MM:yyyy HH:mm");
        this.date = date.format(dateTimeFormatter);
        this.HalfHoursCount = HalfHoursCount;
        this.color = getColorForIndex(idCinema);
    }

    // Метод для генерации цвета на основе индекса
    private static String getColorForIndex(int index) {
        float hue = (index * 37) % 360; // Умножаем индекс на 37 для разнообразия
        float saturation = 0.8f; // Максимальная насыщенность
        float brightness = 0.9f; // Высокая яркость
        Color color = Color.hsb(hue, saturation, brightness);

        return String.format("rgb(%d, %d, %d)",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255));
    }

    public Integer getIdSeans() {
        return idSeans;
    }

    public String getDate() {
        return date;
    }

    public Integer getZal() {
        return zal;
    }

    public Integer getIdKinoteatr() {
        return idKinoteatr;
    }

    public Integer getpPrice() {
        return price;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setName(Integer id) {
        this.name = db.getNameFilm(id);
    }

    public String getTime() {
        return time;
    }

    public String getName() {
        return name;
    }

    public Integer getHalfHoursCount() {
        return HalfHoursCount;
    }

    public void setHalfHoursCount(Integer halfHoursCount) {
        HalfHoursCount = halfHoursCount;
    }

    public String getColor() {
        return color;
    }
}
