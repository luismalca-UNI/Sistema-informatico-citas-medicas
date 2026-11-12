package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.EspecialidadDAO;
import edu.uni.clinicacitas.dao.HorarioDAO;
import edu.uni.clinicacitas.model.Especialidad;
import edu.uni.clinicacitas.model.HorarioDisponible;
import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BusquedaController {

    @FXML private Label lblUsuario;
    @FXML private ComboBox<Especialidad> cmbEspecialidad;
    @FXML private DatePicker dpFecha;
    @FXML private TableView<HorarioDisponible> tblHorarios;
    @FXML private TableColumn<HorarioDisponible, String> colMedico;
    @FXML private TableColumn<HorarioDisponible, String> colEspecialidad;
    @FXML private TableColumn<HorarioDisponible, String> colFecha;
    @FXML private TableColumn<HorarioDisponible, String> colInicio;
    @FXML private TableColumn<HorarioDisponible, String> colFin;
    @FXML private Label lblMensaje;

    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();
    private final HorarioDAO horarioDAO = new HorarioDAO();

    @FXML
    public void initialize() {
        if (Sesion.getUsuario() != null) {
            lblUsuario.setText("Usuario: " +
                    Sesion.getUsuario().getNombreUsuario()
                    + " (" + Sesion.getUsuario().getRol() + ")");
        }

        colMedico.setCellValueFactory(c -> new
                SimpleStringProperty(c.getValue().getMedico()));
        colEspecialidad.setCellValueFactory(c -> new
                SimpleStringProperty(c.getValue().getEspecialidad()));
        colFecha.setCellValueFactory(c -> new
                SimpleStringProperty(c.getValue().getFecha().toString()));
        colInicio.setCellValueFactory(c -> new
                SimpleStringProperty(c.getValue().getHoraInicio().toString()));
        colFin.setCellValueFactory(c -> new
                SimpleStringProperty(c.getValue().getHoraFin().toString()));

        dpFecha.setValue(LocalDate.now().plusDays(1));

        try {
            cmbEspecialidad.setItems(FXCollections.observableArrayList(especialidadDAO.listar()));
        } catch (SQLException e) {
            lblMensaje.setText("No se pudieron cargar las especialidades.");
            e.printStackTrace();
        }
    }

    @FXML
    private void onBuscar() {
        Especialidad esp = cmbEspecialidad.getValue();
        LocalDate fecha = dpFecha.getValue();

        if (esp == null || fecha == null) {
            lblMensaje.setText("Seleccione una especialidad y una fecha.");
            return;
        }

        if (fecha.isBefore(LocalDate.now())) {
            lblMensaje.setText("La fecha no puede ser anterior a hoy.");
            return;
        }

        try {
            List<HorarioDisponible> horarios =
                    horarioDAO.buscarDisponibles(esp.getIdEspecialidad(), fecha);
            tblHorarios.setItems(FXCollections.observableArrayList(horarios));
            lblMensaje.setText(horarios.isEmpty()
                    ? "No hay horarios disponibles para los criterios elegidos."
                    : horarios.size() + " horario(s) disponible(s).");
        } catch (SQLException e) {
            lblMensaje.setText("No se pudo consultar la base de datos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void onAgendar() {
        HorarioDisponible seleccionado =
                tblHorarios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un horario de la tabla.");
            return;
        }

        try {
            AgendarController destino = Navegador.abrir(tblHorarios, "agendar-view.fxml",
                    "Sistema de Citas Médicas - Agendar cita", 520, 470);
            destino.setHorario(seleccionado);
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la pantalla de agendamiento.");
            e.printStackTrace();
        }
    }

    @FXML
    private void onCerrarSesion() {
        Sesion.cerrar();
        try {
            Navegador.abrir(tblHorarios, "login-view.fxml",
                    "Sistema de Citas Médicas - Inicio de sesión", 400, 420);
        } catch (IOException e) {
            lblMensaje.setText("No se pudo volver al inicio de sesión.");
            e.printStackTrace();
        }
    }

    @FXML
    private void onMisCitas() {
        try {
            Navegador.abrir(tblHorarios, "mis-citas-view.fxml",
                    "Sistema de Citas Médicas - Mis citas", 900, 520);
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la pantalla de citas.");
            e.printStackTrace();
        }
    }
}