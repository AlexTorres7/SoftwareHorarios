package com.escuela.horarios.ui.controller;

import com.escuela.horarios.model.Licenciatura;
import com.escuela.horarios.model.Maestro;
import com.escuela.horarios.model.Materia;
import com.escuela.horarios.repository.LicenciaturaRepository;
import com.escuela.horarios.repository.MaestroMateriaRepository;
import com.escuela.horarios.repository.MaestroRepository;
import com.escuela.horarios.repository.MateriaRepository;
import com.escuela.horarios.service.ExcelExportService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AsignacionController {

    @FXML
    private ComboBox<Maestro> cmbMaestro;

    @FXML
    private ComboBox<Licenciatura> cmbLicenciatura;

    @FXML
    private ListView<Materia> listDisponibles;

    @FXML
    private ListView<Materia> listAsignadas;

    @FXML
    private Button btnAsignar;

    @FXML
    private Button btnQuitar;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnDescargarExcel;

    @FXML
    private Label lblEstado;

    private final MaestroRepository repoMaestro = new MaestroRepository();
    private final MateriaRepository repoMateria = new MateriaRepository();
    private final LicenciaturaRepository repoLicenciatura = new LicenciaturaRepository();
    private final MaestroMateriaRepository repoRelacion = new MaestroMateriaRepository();

    private List<Materia> todasLasMaterias = new ArrayList<>();
    private final ObservableList<Materia> disponibles = FXCollections.observableArrayList();
    private final ObservableList<Materia> asignadas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        refreshMaestros();

        cmbLicenciatura.getItems().add(null); // "Todas"
        cmbLicenciatura.getItems().addAll(repoLicenciatura.findAll());

        todasLasMaterias = repoMateria.findAll();

        listDisponibles.setItems(disponibles);
        listDisponibles.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        listAsignadas.setItems(asignadas);
        listAsignadas.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        cmbMaestro.setOnAction(e -> onMaestroSeleccionado());
        cmbLicenciatura.setOnAction(e -> refreshDisponibles());

        btnAsignar.setOnAction(e -> moverAAsignadas());
        btnQuitar.setOnAction(e -> moverADisponibles());
        btnGuardar.setOnAction(e -> guardarRelacion());
        btnDescargarExcel.setOnAction(e -> descargarExcel());

        actualizarEstadoBotones();
    }

    /** Recarga maestros y licenciaturas (llamado desde MainController cuando se selecciona este tab). */
    public void refreshMaestros() {
        cmbMaestro.getItems().setAll(repoMaestro.findAll());
        cmbMaestro.setValue(null);
        asignadas.clear();
        disponibles.clear();
        lblEstado.setText("");

        // También recarga licenciaturas por si se agregó alguna nueva
        cmbLicenciatura.getItems().clear();
        cmbLicenciatura.getItems().add(null);
        cmbLicenciatura.getItems().addAll(repoLicenciatura.findAll());
        cmbLicenciatura.setValue(null);

        actualizarEstadoBotones();
    }

    private void onMaestroSeleccionado() {
        Maestro maestro = cmbMaestro.getValue();
        lblEstado.setText("");
        if (maestro == null) {
            asignadas.clear();
            disponibles.clear();
            actualizarEstadoBotones();
            return;
        }
        asignadas.setAll(repoRelacion.findMateriasAsignadas(maestro.getId()));
        refreshDisponibles();
    }

    private void refreshDisponibles() {
        Licenciatura filtro = cmbLicenciatura.getValue();
        List<Materia> filtradas = todasLasMaterias.stream()
                .filter(m -> !asignadas.contains(m))
                .filter(m -> filtro == null || m.getLicenciatura().getId().equals(filtro.getId()))
                .toList();
        disponibles.setAll(filtradas);
        actualizarEstadoBotones();
    }

    private void moverAAsignadas() {
        List<Materia> seleccionadas = new ArrayList<>(listDisponibles.getSelectionModel().getSelectedItems());
        asignadas.addAll(seleccionadas);
        refreshDisponibles();
    }

    private void moverADisponibles() {
        List<Materia> seleccionadas = new ArrayList<>(listAsignadas.getSelectionModel().getSelectedItems());
        asignadas.removeAll(seleccionadas);
        refreshDisponibles();
    }

    private void actualizarEstadoBotones() {
        boolean hayMaestro = cmbMaestro.getValue() != null;
        btnAsignar.setDisable(!hayMaestro);
        btnQuitar.setDisable(!hayMaestro);
        btnGuardar.setDisable(!hayMaestro);
    }

    private void guardarRelacion() {
        Maestro maestro = cmbMaestro.getValue();
        if (maestro == null) return;

        repoRelacion.sync(maestro.getId(), new ArrayList<>(asignadas));
        lblEstado.setText("Relación guardada correctamente ✔");
    }

    private void descargarExcel() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar archivo de horarios");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx"));
        chooser.setInitialFileName("horarios.xlsx");
        chooser.setInitialDirectory(new File(System.getProperty("user.home")));

        File archivo = chooser.showSaveDialog(btnDescargarExcel.getScene().getWindow());
        if (archivo != null) {
            try {
                ExcelExportService exportService = new ExcelExportService();
                exportService.exportarMaestroMaterias(archivo.toPath());
                lblEstado.setText("Excel descargado correctamente ✔");
            } catch (Exception e) {
                lblEstado.setText("Error al descargar: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
