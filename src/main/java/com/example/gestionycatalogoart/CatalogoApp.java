package com.example.gestionycatalogoart;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class CatalogoApp extends Application {
    public static void main(String[] args) {
        Application.launch(args);
    }
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CatalogoApp.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 600);
        stage.setTitle("Gestion y Catalogo");
        stage.centerOnScreen();
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icono.png")));
        stage.setScene(scene);
        stage.show();
    }
}
