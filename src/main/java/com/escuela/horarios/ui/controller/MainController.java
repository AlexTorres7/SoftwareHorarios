package com.escuela.horarios.ui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

public class MainController {

    @FXML
    private TabPane tabPane;

    @FXML
    private Tab tabLicenciaturas;

    @FXML
    private Tab tabMaterias;

    @FXML
    private Tab tabMaestros;

    @FXML
    private Tab tabAsignacion;

    @FXML
    private Button btnAyuda;

    private MateriasController materiasController;
    private AsignacionController asignacionController;

    @FXML
    public void initialize() {
        loadTabContent(tabLicenciaturas, "/fxml/LicenciaturasView.fxml");
        loadTabContent(tabMaterias, "/fxml/MateriasView.fxml");
        loadTabContent(tabMaestros, "/fxml/MaestrosView.fxml");
        loadTabContent(tabAsignacion, "/fxml/AsignacionView.fxml");

        // Listener: cuando cambia el tab, recarga datos si es necesario
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == tabMaterias && materiasController != null) {
                materiasController.refreshLicenciaturas();
            }
            if (newTab == tabAsignacion && asignacionController != null) {
                asignacionController.refreshMaestros();
            }
        });

        btnAyuda.setOnAction(e -> mostrarAyuda());
    }

    private void mostrarAyuda() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ayuda y Soporte");
        alert.setHeaderText("¿Necesitas ayuda?");
        alert.setContentText("Este software fue diseñado para mi novia Ana Gabriela\n\n Si tienes preguntas o requieres soporte técnico, contacta a:\n\nkatorres24@gmail.com");
        alert.showAndWait();
    }

    private void loadTabContent(Tab tab, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            BorderPane content = loader.load();
            tab.setContent(content);

            if (fxmlPath.contains("MateriasView")) {
                materiasController = loader.getController();
            } else if (fxmlPath.contains("AsignacionView")) {
                asignacionController = loader.getController();
            }
        } catch (Exception e) {
            System.err.println("Error cargando " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
