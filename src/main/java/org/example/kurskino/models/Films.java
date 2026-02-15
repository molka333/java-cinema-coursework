package org.example.kurskino.models;

import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.sql.Time;

public class Films {
    private Integer id;
    private String name;
    private String genre; //жанр
    private String country; //производитель
    private String time;
    private String info; //описание

    private ImageView Image;
    private String  URL; //ссылка на трейлер


    public Films(Integer id, String name, String genre, String country, Time time, String info, ImageView Image, String URL){
        this.id = id;
        this.name = name;
        this.genre = genre;
        this.country = country;
        this.time =  time.toString();
        this.info = info;
        this.Image = Image;
        this.URL = URL;
    }

    public Integer getid() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGenre() {
        return genre;
    }

    public String getCountry() {
        return country;
    }

    public String getInfo() {
        return info;
    }

    public ImageView getImage() {
        return Image;
    }

    public String  getURL() {
        return URL;
    }

    public String getTime() {
        return time;
    }

    @Override
    public String toString() {
        return name; // Возвращаем имя фильма для отображения в ComboBox
    }

}
