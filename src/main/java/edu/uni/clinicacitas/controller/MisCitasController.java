package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.CitaDAO;
import edu.uni.clinicacitas.model.CitaPaciente;
import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;

public class MisCitasController {

    @FXML private Label lblUsuario;
    @FXML private TableView<CitaPaciente> tblCitas;
    @FXML private TableColumn<CitaPaciente, String> colMedico;
    @FXML private TableColumn<CitaPaciente, String> colEspecialidad;
    @FXML private TableColumn<CitaPaciente, String> colFecha;
    @FXML private TableColumn<CitaPaciente, String> colInicio;
    @FXML private TableColumn<CitaPaciente, String> colFin;
    @FXML private TableColumn<CitaPaciente, String> colEstado;
    @FXML private TableColumn<CitaPaciente, String> colMotivo;
    @FXML private Label lblMensaje;

    private final CitaDAO citaDAO = new CitaDAO();

    @FXML
    public void initialize() {
        if (Sesion.getUsuario() != null) {
            lblUsuario.setText("Usuario: " + Sesion.getUsuario().getNombreUsuario());
        }
        colMedico.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedico()));
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecialidad()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().toString()));
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraInicio().toString()));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraFin().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        cargar();
    }

    private void cargar() {
        try {
            var citas = citaDAO.listarPorPaciente(Sesion.getUsuario().getIdUsuario());
            tblCitas.setItems(FXCollections.observableArrayList(citas));
            if (citas.isEmpty()) {
                mostrar("Aún no tiene citas registradas.", false);
            }
        } catch (SQLException e) {
            mostrar("No se pudieron cargar sus citas.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onCancelar() {
        CitaPaciente sel = tblCitas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione una cita de la tabla.", false);
            return;
        }
        if (!"Programada".equals(sel.getEstado())) {
            mostrar("Solo se pueden cancelar citas en estado Programada.", false);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Cancelar la cita con " + sel.getMedico() + " el " + sel.getFecha()
                        + " a las " + sel.getHoraInicio() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Cancelar cita");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            CitaDAO.ResultadoCancelacion r =
                    citaDAO.cancelar(Sesion.getUsuario().getIdUsuario(), sel.getIdCita());
            switch (r) {
                case OK -> {
                    cargar();
                    mostrar("Cita cancelada. El horario quedó libre.", true);
                }
                case NO_ENCONTRADA ->
                        mostrar("No se encontró la cita.", false);
                case YA_NO_PROGRAMADA -> {
                    cargar();
                    mostrar("La cita ya no está programada.", false);
                }
                case FECHA_PASADA ->
                        mostrar("No se puede cancelar una cita cuya hora ya pasó.", false);
            }
        } catch (SQLException e) {
            mostrar("No se pudo cancelar la cita.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onVolver() {
        try {
            Navegador.abrir(tblCitas, "busqueda-view.fxml",
                    "Sistema de Citas Médicas - Búsqueda de horarios", 820, 520);
        } catch (IOException e) {
            mostrar("No se pudo volver a la búsqueda.", false);
            e.printStackTrace();
        }
    }

    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-text-fill: #c0392b;");
        lblMensaje.setText(texto);
    }
}