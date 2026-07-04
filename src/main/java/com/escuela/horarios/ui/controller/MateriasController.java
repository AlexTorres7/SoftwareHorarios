package com.escuela.horarios.ui.controller;

import com.escuela.horarios.model.Licenciatura;
import com.escuela.horarios.model.Materia;
import com.escuela.horarios.repository.LicenciaturaRepository;
import com.escuela.horarios.repository.MateriaRepository;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.util.List;

public class MateriasController {

    @FXML
    private TableView<Materia> tablaMaterias;

    @FXML
    private TableColumn<Materia, Long> colId;

    @FXML
    private TableColumn<Materia, String> colNombre;

    @FXML
    private TableColumn<Materia, String> colLicenciatura;

    @FXML
    private TableColumn<Materia, Void> colAcciones;

    @FXML
    private Button btnAgregar;

    @FXML
    private ComboBox<Licenciatura> cmbLicenciatura;

    private MateriaRepository repoMateria = new MateriaRepository();
    private LicenciaturaRepository repoLicenciatura = new LicenciaturaRepository();

    @FXML
    public void initialize() {
        configureCombo();
        configureTable();
        refreshLicenciaturas();
        btnAgregar.setOnAction(e -> openDialog(null));
    }

    /** Recarga licenciaturas (llamado desde MainController cuando se selecciona este tab). */
    public void refreshLicenciaturas() {
        cmbLicenciatura.getItems().clear();
        cmbLicenciatura.getItems().add(null); // opción para ver todas
        cmbLicenciatura.getItems().addAll(repoLicenciatura.findAll());
        cmbLicenciatura.setValue(null);
        loadData();
    }

    private void configureCombo() {
        cmbLicenciatura.setOnAction(e -> loadData());
    }

    private void configureTable() {
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colLicenciatura.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getLicenciatura().getNombre()));

        addActionButtons();
    }

    private void addActionButtons() {
        colAcciones.setCellFactory(col -> new TableCell<Materia, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEditar.setStyle("-fx-font-size: 11px; -fx-padding: 4;");
                btnEliminar.setStyle("-fx-font-size: 11px; -fx-padding: 4; -fx-text-fill: white; -fx-background-color: #d32f2f;");

                btnEditar.setOnAction(e -> openDialog(getTableView().getItems().get(getIndex())));
                btnEliminar.setOnAction(e -> deleteMateria(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : new HBox(5, btnEditar, btnEliminar));
            }
        });
    }

    private void loadData() {
        List<Materia> materias = repoMateria.findAll();
        Licenciatura filtro = cmbLicenciatura.getValue();
        if (filtro != null) {
            materias = materias.stream()
                    .filter(m -> m.getLicenciatura().getId().equals(filtro.getId()))
                    .toList();
        }
        tablaMaterias.getItems().setAll(materias);
    }

    private void openDialog(Materia materia) {
        Dialog<Materia> dialog = new Dialog<>();
        dialog.setTitle(materia == null ? "Agregar Materia" : "Editar Materia");

        TextField tfNombre = new TextField();
        tfNombre.setPromptText("Nombre");
        ComboBox<Licenciatura> cmbLic = new ComboBox<>();
        cmbLic.getItems().addAll(repoLicenciatura.findAll());

        if (materia != null) {
            tfNombre.setText(materia.getNombre());
            cmbLic.setValue(materia.getLicenciatura());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(tfNombre, 1, 0);
        grid.add(new Label("Licenciatura:"), 0, 1);
        grid.add(cmbLic, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final Materia original = materia;
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && !tfNombre.getText().trim().isEmpty() && cmbLic.getValue() != null) {
                if (original == null) {
                    return new Materia(tfNombre.getText(), cmbLic.getValue());
                } else {
                    original.setNombre(tfNombre.getText());
                    original.setLicenciatura(cmbLic.getValue());
                    return original;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(resultado -> {
            repoMateria.save(resultado);
            loadData();
        });
    }

    private void deleteMateria(Materia materia) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar");
        alert.setHeaderText("¿Eliminar materia?");
        alert.setContentText("Esta acción no se puede deshacer.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                repoMateria.delete(materia.getId());
                loadData();
            }
        });
    }
}
