package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.HorarioAdminDAO;
import edu.uni.clinicacitas.dao.MedicoDAO;
import edu.uni.clinicacitas.model.HorarioAdmin;
import edu.uni.clinicacitas.model.MedicoAdmin;
import edu.uni.clinicacitas.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HorariosAdminController {

    @FXML private ComboBox<MedicoAdmin> cmbMedico;
    @FXML private DatePicker dpFecha;
    @FXML private TableView<HorarioAdmin> tblHorarios;
    @FXML private TableColumn<HorarioAdmin, String> colInicio;
    @FXML private TableColumn<HorarioAdmin, String> colFin;
    @FXML private TableColumn<HorarioAdmin, String> colEstado;
    @FXML private ComboBox<String> cmbInicio;
    @FXML private ComboBox<String> cmbFin;
    @FXML private ComboBox<Integer> cmbDuracion;
    @FXML private Label lblMensaje;

    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final HorarioAdminDAO horarioDAO = new HorarioAdminDAO();

    @FXML
    public void initialize() {
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraInicio().toString()));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraFin().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        // Horas de 06:00 a 22:00 cada 15 minutos
        List<String> horas = new ArrayList<>();
        for (LocalTime t = LocalTime.of(6, 0); !t.isAfter(LocalTime.of(22, 0)); t = t.plusMinutes(15)) {
            horas.add(t.toString());
        }
        cmbInicio.setItems(FXCollections.observableArrayList(horas));
        cmbFin.setItems(FXCollections.observableArrayList(horas));
        cmbInicio.setValue("08:00");
        cmbFin.setValue("12:00");

        cmbDuracion.setItems(FXCollections.observableArrayList(15, 20, 30, 45, 60));
        cmbDuracion.setValue(30);

        dpFecha.setValue(LocalDate.now().plusDays(1));

        try {
            cmbMedico.setItems(FXCollections.observableArrayList(medicoDAO.listarActivos()));
        } catch (SQLException e) {
            mostrar("No se pudieron cargar los médicos.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onConsultar() {
        if (!hayMedicoYFecha()) return;
        recargar();
    }

    private void recargar() {
        try {
            List<HorarioAdmin> lista = horarioDAO.listar(
                    cmbMedico.getValue().getIdMedico(), dpFecha.getValue());
            tblHorarios.setItems(FXCollections.observableArrayList(lista));
            mostrar(lista.isEmpty()
                    ? "No hay turnos publicados para ese médico en esa fecha."
                    : lista.size() + " turno(s) publicado(s).", lista.size() > 0);
        } catch (SQLException e) {
            mostrar("No se pudieron consultar los turnos.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onPublicar() {
        if (!hayMedicoYFecha()) return;
        LocalDate fecha = dpFecha.getValue();
        if (fecha.isBefore(LocalDate.now())) {
            mostrar("La fecha no puede ser anterior a hoy.", false);
            return;
        }
        if (cmbInicio.getValue() == null || cmbFin.getValue() == null || cmbDuracion.getValue() == null) {
            mostrar("Elija la hora de inicio, la hora de fin y la duración del turno.", false);
            return;
        }
        LocalTime inicio = LocalTime.parse(cmbInicio.getValue());
        LocalTime fin = LocalTime.parse(cmbFin.getValue());
        int minutos = cmbDuracion.getValue();

        if (!fin.isAfter(inicio)) {
            mostrar("La hora de fin debe ser posterior a la de inicio.", false);
            return;
        }
        long total = Duration.between(inicio, fin).toMinutes();
        if (total % minutos != 0) {
            mostrar("El rango (" + total + " min) debe ser múltiplo de la duración del turno ("
                    + minutos + " min).", false);
            return;
        }

        try {
            int r = horarioDAO.publicar(cmbMedico.getValue().getIdMedico(), fecha, inicio, fin, minutos);
            if (r == HorarioAdminDAO.CRUCE) {
                mostrar("El rango se cruza con turnos ya publicados para ese médico y fecha.", false);
            } else {
                recargar();
                mostrar("Se publicaron " + r + " turno(s).", true);
            }
        } catch (SQLException e) {
            mostrar("No se pudieron publicar los turnos.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onEliminar() {
        HorarioAdmin sel = tblHorarios.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione un turno de la tabla.", false);
            return;
        }
        if ("Reservada".equals(sel.getEstado())) {
            mostrar("No se puede eliminar un turno reservado.", false);
            return;
        }
        try {
            HorarioAdminDAO.ResultadoEliminacion r = horarioDAO.eliminar(sel.getIdHorario());
            switch (r) {
                case OK -> {
                    recargar();
                    mostrar("Turno eliminado.", true);
                }
                case NO_ENCONTRADO -> {
                    recargar();
                    mostrar("El turno ya no existe.", false);
                }
                case CON_CITAS ->
                        mostrar("El turno tiene citas asociadas (activas o canceladas) y no se puede eliminar.", false);
            }
        } catch (SQLException e) {
            mostrar("No se pudo eliminar el turno.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onVolver() {
        try {
            Navegador.abrir(tblHorarios, "admin-view.fxml",
                    "Sistema de Citas Médicas - Administración", 520, 360);
        } catch (IOException e) {
            mostrar("No se pudo volver al menú.", false);
            e.printStackTrace();
        }
    }

    private boolean hayMedicoYFecha() {
        if (cmbMedico.getValue() == null || dpFecha.getValue() == null) {
            mostrar("Seleccione un médico y una fecha.", false);
            return false;
        }
        return true;
    }

    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-text-fill: #c0392b;");
        lblMensaje.setText(texto);
    }
}