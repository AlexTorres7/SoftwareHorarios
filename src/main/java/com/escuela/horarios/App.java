package com.escuela.horarios;

import com.escuela.horarios.persistence.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Punto de entrada de la interfaz JavaFX.
 * Carga MainView.fxml que contiene la estructura de TabPane con todas las secciones.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));
        BorderPane root = loader.load();

        stage.setTitle("Horarios DB App");
        stage.setScene(new Scene(root, 900, 600));
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.shutdown();
    }
}
