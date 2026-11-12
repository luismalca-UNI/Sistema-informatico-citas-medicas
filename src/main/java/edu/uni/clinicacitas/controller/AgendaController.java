package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.AgendaDAO;
import edu.uni.clinicacitas.model.CitaAgenda;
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

public class AgendaController {

    @FXML private Label lblMedico;
    @FXML private DatePicker dpFecha;
    @FXML private TableView<CitaAgenda> tblAgenda;
    @FXML private TableColumn<CitaAgenda, String> colInicio;
    @FXML private TableColumn<CitaAgenda, String> colFin;
    @FXML private TableColumn<CitaAgenda, String> colPaciente;
    @FXML private TableColumn<CitaAgenda, String> colDni;
    @FXML private TableColumn<CitaAgenda, String> colMotivo;
    @FXML private TableColumn<CitaAgenda, String> colEstado;
    @FXML private Label lblMensaje;

    private final AgendaDAO agendaDAO = new AgendaDAO();

    @FXML
    public void initialize() {
        if (Sesion.getUsuario() != null) {
            lblMedico.setText("Médico: " + Sesion.getUsuario().getNombreUsuario());
        }
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraInicio().toString()));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraFin().toString()));
        colPaciente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaciente()));
        colDni.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDni()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        dpFecha.setValue(LocalDate.now());
        onConsultar();
    }

    @FXML
    private void onConsultar() {
        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            mostrar("Seleccione una fecha.", false);
            return;
        }
        try {
            List<CitaAgenda> citas =
                    agendaDAO.listarDelDia(Sesion.getUsuario().getIdUsuario(), fecha);
            tblAgenda.setItems(FXCollections.observableArrayList(citas));
            if (citas.isEmpty()) {
                mostrar("No tiene citas para el " + fecha + ".", false);
            } else {
                mostrar(citas.size() + " cita(s) para el " + fecha + ".", true);
            }
        } catch (SQLException e) {
            mostrar("No se pudo consultar la agenda.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onVerHistoria() {
        CitaAgenda sel = tblAgenda.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione una cita de la tabla.", false);
            return;
        }
        try {
            HistoriaController destino = Navegador.abrir(tblAgenda, "historia-view.fxml",
                    "Sistema de Citas Médicas - Historia clínica", 900, 520);
            destino.cargar(sel.getIdCita());
        } catch (IOException e) {
            mostrar("No se pudo abrir la historia clínica.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onCerrarSesion() {
        Sesion.cerrar();
        try {
            Navegador.abrir(tblAgenda, "login-view.fxml",
                    "Sistema de Citas Médicas - Inicio de sesión", 400, 420);
        } catch (IOException e) {
            mostrar("No se pudo volver al inicio de sesión.", false);
            e.printStackTrace();
        }
    }

    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-text-fill: #c0392b;");
        lblMensaje.setText(texto);
    }
}