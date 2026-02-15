module org.example.kurskino {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;
    requires javafx.media;
    requires java.mail;

    opens org.example.kurskino to javafx.fxml;
    exports org.example.kurskino;
    exports org.example.kurskino.controller;
    opens org.example.kurskino.controller to javafx.fxml;

}