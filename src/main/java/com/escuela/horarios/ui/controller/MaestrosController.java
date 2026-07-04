package com.escuela.horarios.ui.controller;

import com.escuela.horarios.model.DisponibilidadSlot;
import com.escuela.horarios.model.Maestro;
import com.escuela.horarios.repository.MaestroRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

public class MaestrosController {

    @FXML
    private TableView<Maestro> tablaMaestros;

    @FXML
    private TableColumn<Maestro, Long> colId;

    @FXML
    private TableColumn<Maestro, String> colNombre;

    @FXML
    private TableColumn<Maestro, Integer> colHorasContrato;

    @FXML
    private TableColumn<Maestro, Integer> colHorasAsignadas;

    @FXML
    private TableColumn<Maestro, String> colDisponibilidad;

    @FXML
    private TableColumn<Maestro, Void> colAcciones;

    @FXML
    private Button btnAgregar;

    private final MaestroRepository repo = new MaestroRepository();
    private static final DateTimeFormatter HORA_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        configureTable();
        loadData();
        btnAgregar.setOnAction(e -> openDialog(null));
    }

    private void configureTable() {
        colId.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getId()));
        colNombre.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getNombre()));
        colHorasContrato.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getHorasContrato()));
        colHorasAsignadas.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getHorasAsignadas()));
        colDisponibilidad.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(formatDisponibilidad(cd.getValue())));

        addActionButtons();
    }

    private String formatDisponibilidad(Maestro maestro) {
        if (maestro.getDisponibilidad().isEmpty()) {
            return "(sin definir)";
        }
        return maestro.getDisponibilidad().stream()
                .map(this::formatSlot)
                .collect(Collectors.joining("; "));
    }

    private String formatSlot(DisponibilidadSlot slot) {
        return traducirDia(slot.getDia()) + " " + slot.getHoraInicio().format(HORA_FORMAT)
                + "-" + slot.getHoraFin().format(HORA_FORMAT);
    }

    private void addActionButtons() {
        colAcciones.setCellFactory(col -> new TableCell<Maestro, Void>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEditar.setStyle("-fx-font-size: 11px; -fx-padding: 4;");
                btnEliminar.setStyle("-fx-font-size: 11px; -fx-padding: 4; -fx-text-fill: white; -fx-background-color: #d32f2f;");

                btnEditar.setOnAction(e -> openDialog(getTableView().getItems().get(getIndex())));
                btnEliminar.setOnAction(e -> deleteMaestro(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : new HBox(5, btnEditar, btnEliminar));
            }
        });
    }

    private void loadData() {
        tablaMaestros.getItems().setAll(repo.findAll());
    }

    private void deleteMaestro(Maestro maestro) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar");
        alert.setHeaderText("¿Eliminar maestro?");
        alert.setContentText("Se eliminará también su disponibilidad y sus relaciones con materias. Esta acción no se puede deshacer.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                repo.delete(maestro.getId());
                loadData();
            }
        });
    }

    // ------------------------------------------------------------------
    // Dialog de alta/edición
    // ------------------------------------------------------------------

    private void openDialog(Maestro maestroExistente) {
        final Maestro maestro = (maestroExistente == null)
                ? new Maestro("", 0, 0)
                : maestroExistente;

        Dialog<Maestro> dialog = new Dialog<>();
        dialog.setTitle(maestroExistente == null ? "Agregar Maestro" : "Editar Maestro");
        dialog.setResizable(true);

        // --- Datos generales ---
        TextField tfNombre = new TextField(maestro.getNombre());
        tfNombre.setPromptText("Nombre completo");

        Spinner<Integer> spContrato = new Spinner<>(0, 60, maestro.getHorasContrato());
        spContrato.setEditable(true);

        Spinner<Integer> spAsignadas = new Spinner<>(0, 60, maestro.getHorasAsignadas());
        spAsignadas.setEditable(true);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 20));
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(tfNombre, 1, 0);
        grid.add(new Label("Horas contrato:"), 0, 1);
        grid.add(spContrato, 1, 1);
        grid.add(new Label("Horas asignadas:"), 0, 2);
        grid.add(spAsignadas, 1, 2);

        // --- Disponibilidad (sub-tabla embebida) ---
        ObservableList<DisponibilidadSlot> slots = FXCollections.observableArrayList(maestro.getDisponibilidad());

        TableView<DisponibilidadSlot> tablaSlots = new TableView<>(slots);
        tablaSlots.setPrefHeight(160);

        TableColumn<DisponibilidadSlot, String> colDia = new TableColumn<>("Día");
        colDia.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(traducirDia(cd.getValue().getDia())));
        colDia.setPrefWidth(100);

        TableColumn<DisponibilidadSlot, String> colInicio = new TableColumn<>("Inicio");
        colInicio.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getHoraInicio().format(HORA_FORMAT)));
        colInicio.setPrefWidth(80);

        TableColumn<DisponibilidadSlot, String> colFin = new TableColumn<>("Fin");
        colFin.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getHoraFin().format(HORA_FORMAT)));
        colFin.setPrefWidth(80);

        TableColumn<DisponibilidadSlot, Void> colQuitar = new TableColumn<>("");
        colQuitar.setPrefWidth(90);
        colQuitar.setCellFactory(col -> new TableCell<DisponibilidadSlot, Void>() {
            private final Button btnQuitar = new Button("Quitar");
            {
                btnQuitar.setStyle("-fx-font-size: 11px;");
                btnQuitar.setOnAction(e -> slots.remove(getIndex()));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnQuitar);
            }
        });

        tablaSlots.getColumns().setAll(colDia, colInicio, colFin, colQuitar);

        // --- Fila para agregar un nuevo bloque ---
        ComboBox<DayOfWeek> cmbDia = new ComboBox<>(FXCollections.observableArrayList(DayOfWeek.values()));
        cmbDia.setValue(DayOfWeek.SATURDAY);
        cmbDia.setConverter(new javafx.util.StringConverter<DayOfWeek>() {
            @Override
            public String toString(DayOfWeek dia) { return dia == null ? "" : traducirDia(dia); }
            @Override
            public DayOfWeek fromString(String s) { return null; }
        });

        TextField tfInicio = new TextField();
        tfInicio.setPromptText("08:00");
        tfInicio.setPrefWidth(70);

        TextField tfFin = new TextField();
        tfFin.setPromptText("12:00");
        tfFin.setPrefWidth(70);

        Button btnAgregarBloque = new Button("+ Agregar bloque");
        Label lblErrorBloque = new Label();
        lblErrorBloque.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 11px;");

        btnAgregarBloque.setOnAction(e -> {
            lblErrorBloque.setText("");
            try {
                LocalTime inicio = LocalTime.parse(tfInicio.getText().trim(), HORA_FORMAT);
                LocalTime fin = LocalTime.parse(tfFin.getText().trim(), HORA_FORMAT);
                if (!fin.isAfter(inicio)) {
                    lblErrorBloque.setText("La hora fin debe ser posterior a la hora inicio.");
                    return;
                }
                slots.add(new DisponibilidadSlot(cmbDia.getValue(), inicio, fin));
                tfInicio.clear();
                tfFin.clear();
            } catch (Exception ex) {
                lblErrorBloque.setText("Formato de hora inválido. Usa HH:mm (ej. 08:00).");
            }
        });

        HBox filaAgregarBloque = new HBox(8, cmbDia, tfInicio, tfFin, btnAgregarBloque);

        VBox disponibilidadBox = new VBox(8,
                new Label("Disponibilidad:"),
                tablaSlots,
                filaAgregarBloque,
                lblErrorBloque);
        disponibilidadBox.setPadding(new Insets(10, 20, 20, 20));

        VBox contenido = new VBox(grid, disponibilidadBox);

        dialog.getDialogPane().setContent(contenido);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && !tfNombre.getText().trim().isEmpty()) {
                maestro.setNombre(tfNombre.getText().trim());
                maestro.setHorasContrato(spContrato.getValue());
                maestro.setHorasAsignadas(spAsignadas.getValue());

                // Reemplaza la disponibilidad completa por lo que quedó en la sub-tabla
                maestro.getDisponibilidad().clear();
                for (DisponibilidadSlot slot : slots) {
                    maestro.addDisponibilidad(slot);
                }
                return maestro;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(resultado -> {
            repo.save(resultado);
            loadData();
        });
    }

    private String traducirDia(DayOfWeek dia) {
        switch (dia) {
            case MONDAY: return "Lunes";
            case TUESDAY: return "Martes";
            case WEDNESDAY: return "Miércoles";
            case THURSDAY: return "Jueves";
            case FRIDAY: return "Viernes";
            case SATURDAY: return "Sábado";
            case SUNDAY: return "Domingo";
            default: return dia.toString();
        }
    }
}
