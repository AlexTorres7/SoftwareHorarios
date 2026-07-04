package com.escuela.horarios.ui.controller;

import com.escuela.horarios.model.Licenciatura;
import com.escuela.horarios.repository.LicenciaturaRepository;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class LicenciaturasController {

    @FXML
    private TableView<Licenciatura> tablaLicenciaturas;

    @FXML
    private TableColumn<Licenciatura, Long> colId;

    @FXML
    private TableColumn<Licenciatura, String> colNombre;

    @FXML
    private TableColumn<Licenciatura, Void> colAcciones;

    @FXML
    private Button btnAgregar;

    private LicenciaturaRepository repo = new LicenciaturaRepository();

    @FXML
    public void initialize() {
        configureTable();
        loadData();
        btnAgregar.setOnAction(e -> openDialog(null));
    }

    private void configureTable() {
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));

        addActionButtons();
    }

    private void addActionButtons() {
        colAcciones.setCellFactory(col -> new TableCell<Licenciatura, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEditar.setStyle("-fx-font-size: 11px; -fx-padding: 4;");
                btnEliminar.setStyle("-fx-font-size: 11px; -fx-padding: 4; -fx-text-fill: white; -fx-background-color: #d32f2f;");

                btnEditar.setOnAction(e -> openDialog(getTableView().getItems().get(getIndex())));
                btnEliminar.setOnAction(e -> deleteLicenciatura(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : new HBox(5, btnEditar, btnEliminar));
            }
        });
    }

    private void loadData() {
        var licenciaturas = repo.findAll();
        tablaLicenciaturas.getItems().setAll(licenciaturas);
    }

    private void openDialog(Licenciatura lic) {
        Dialog<Licenciatura> dialog = new Dialog<>();
        dialog.setTitle(lic == null ? "Agregar Licenciatura" : "Editar Licenciatura");

        TextField tfNombre = new TextField();
        tfNombre.setPromptText("Nombre");
        if (lic != null) {
            tfNombre.setText(lic.getNombre());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(tfNombre, 1, 0);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final Licenciatura original = lic;
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && !tfNombre.getText().trim().isEmpty()) {
                if (original == null) {
                    return new Licenciatura(tfNombre.getText());
                } else {
                    original.setNombre(tfNombre.getText());
                    return original;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(resultado -> {
            repo.save(resultado);
            loadData();
        });
    }

    private void deleteLicenciatura(Licenciatura lic) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar");
        alert.setHeaderText("¿Eliminar licenciatura?");
        alert.setContentText("Esta acción no se puede deshacer.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                repo.delete(lic.getId());
                loadData();
            }
        });
    }
}
