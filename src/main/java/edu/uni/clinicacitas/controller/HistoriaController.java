package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.AtencionDAO;
import edu.uni.clinicacitas.dao.HistoriaDAO;
import edu.uni.clinicacitas.model.Atencion;
import edu.uni.clinicacitas.model.HistoriaClinica;
import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;

public class HistoriaController {

    @FXML private Label lblPaciente;
    @FXML private Label lblDni;
    @FXML private TextArea txtAntecedentes;
    @FXML private TableView<Atencion> tblAtenciones;
    @FXML private TableColumn<Atencion, String> colFecha;
    @FXML private TableColumn<Atencion, String> colDiagnostico;
    @FXML private TableColumn<Atencion, String> colTratamiento;
    @FXML private TableColumn<Atencion, String> colObservaciones;
    @FXML private TextArea txtDiagnostico;
    @FXML private TextArea txtTratamiento;
    @FXML private TextArea txtObservaciones;
    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private final HistoriaDAO historiaDAO = new HistoriaDAO();
    private final AtencionDAO atencionDAO = new AtencionDAO();
    private int idCita;
    private int idHistoria;

    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaCita().toString()));
        colDiagnostico.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDiagnostico()));
        colTratamiento.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTratamiento()));
        colObservaciones.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObservaciones()));
    }

    /** Lo llama AgendaController antes de mostrar la pantalla. */
    public void cargar(int idCita) {
        this.idCita = idCita;
        try {
            HistoriaClinica h = historiaDAO.obtenerPorCita(Sesion.getUsuario().getIdUsuario(), idCita);
            if (h == null) {
                btnGuardar.setDisable(true);
                mostrar("No tiene acceso a la historia clínica de este paciente.", false);
                return;
            }
            idHistoria = h.getIdHistoria();
            lblPaciente.setText(h.getPaciente());
            lblDni.setText(h.getDni());
            txtAntecedentes.setText(h.getAntecedentes() == null || h.getAntecedentes().isBlank()
                    ? "Sin antecedentes registrados." : h.getAntecedentes());
            recargarAtenciones();

            // Si esta cita ya tiene atención, se muestra para poder actualizarla
            Atencion actual = atencionDAO.buscarPorCita(idCita);
            if (actual != null) {
                txtDiagnostico.setText(actual.getDiagnostico());
                txtTratamiento.setText(actual.getTratamiento());
                txtObservaciones.setText(actual.getObservaciones());
            }
        } catch (SQLException e) {
            mostrar("No se pudo cargar la historia clínica.", false);
            e.printStackTrace();
        }
    }

    private void recargarAtenciones() throws SQLException {
        tblAtenciones.setItems(FXCollections.observableArrayList(
                historiaDAO.listarAtenciones(idHistoria)));
    }

    @FXML
    private void onGuardar() {
        String diagnostico = txtDiagnostico.getText().trim();
        String tratamiento = txtTratamiento.getText().trim();
        String observaciones = txtObservaciones.getText().trim();

        if (diagnostico.isEmpty()) {
            mostrar("Indique el diagnóstico.", false);
            return;
        }
        if (diagnostico.length() > 300) {
            mostrar("El diagnóstico no puede superar los 300 caracteres.", false);
            return;
        }
        if (tratamiento.length() > 500) {
            mostrar("El tratamiento no puede superar los 500 caracteres.", false);
            return;
        }
        if (observaciones.length() > 500) {
            mostrar("Las observaciones no pueden superar los 500 caracteres.", false);
            return;
        }

        try {
            AtencionDAO.Resultado r = atencionDAO.guardar(
                    Sesion.getUsuario().getIdUsuario(), idCita, diagnostico,
                    tratamiento.isEmpty() ? null : tratamiento,
                    observaciones.isEmpty() ? null : observaciones);
            switch (r) {
                case OK -> {
                    recargarAtenciones();
                    mostrar("Atención guardada. La cita quedó como Atendida.", true);
                }
                case NO_AUTORIZADO ->
                        mostrar("No tiene acceso a esta cita.", false);
                case CITA_CANCELADA ->
                        mostrar("La cita fue cancelada; no se puede registrar la atención.", false);
            }
        } catch (SQLException e) {
            mostrar("No se pudo guardar la atención.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onVolver() {
        try {
            Navegador.abrir(lblPaciente, "agenda-view.fxml",
                    "Sistema de Citas Médicas - Agenda diaria", 900, 520);
        } catch (IOException e) {
            mostrar("No se pudo volver a la agenda.", false);
            e.printStackTrace();
        }
    }

    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-text-fill: #c0392b;");
        lblMensaje.setText(texto);
    }
}