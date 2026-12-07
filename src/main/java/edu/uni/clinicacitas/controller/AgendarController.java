package edu.uni.clinicacitas.controller;
import edu.uni.clinicacitas.dao.CitaDAO;
import edu.uni.clinicacitas.model.HorarioDisponible;
import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import java.io.IOException;
import java.sql.SQLException;
public class AgendarController {
    @FXML private Label lblMedico;
    @FXML private Label lblEspecialidad;
    @FXML private Label lblFecha;
    @FXML private Label lblHora;
    @FXML private TextArea txtMotivo;
    @FXML private Button btnConfirmar;
    @FXML private Label lblMensaje;
    private final CitaDAO citaDAO = new CitaDAO();
    private HorarioDisponible horario;
    /** Lo llama BusquedaController antes de mostrar la pantalla. */
    public void setHorario(HorarioDisponible h) {
        this.horario = h;
        lblMedico.setText(h.getMedico());
        lblEspecialidad.setText(h.getEspecialidad());
        lblFecha.setText(h.getFecha().toString());
        lblHora.setText(h.getHoraInicio() + " - " + h.getHoraFin());
    }
    @FXML
    private void onConfirmar() {
        String motivo = txtMotivo.getText().trim();
        if (motivo.isEmpty()) {
            mostrar("Indique el motivo de la consulta.", false);
            return;
        }
        if (motivo.length() > 200) {
            mostrar("El motivo no puede superar los 200 caracteres.", false);
            return;
        }
        try {
            CitaDAO.Resultado r = citaDAO.registrar(
                    Sesion.getUsuario().getIdUsuario(),
                    horario.getIdHorario(), motivo);
            switch (r) {
                case OK -> {
                    mostrar("Cita registrada correctamente.", true);
                    btnConfirmar.setDisable(true);
                }
                case HORARIO_OCUPADO ->
                        mostrar("Ese horario ya fue tomado. Vuelva y elija otro.", false);
                case PACIENTE_CON_CRUCE ->
                        mostrar("Ya tiene una cita en ese horario. Elija otro.",
                                false);
                case NO_ES_PACIENTE ->
                        mostrar("Solo los pacientes pueden agendar citas.",
                                false);
            }
        } catch (SQLException e) {
            mostrar("No se pudo registrar la cita.", false);
            e.printStackTrace();
        }
    }
    @FXML
    private void onVolver() {
        try {
            Navegador.abrir(lblMedico, "busqueda-view.fxml",
                    "Sistema de Citas Médicas - Búsqueda de horarios", 820,
                    520);
        } catch (IOException e) {
            mostrar("No se pudo volver a la búsqueda.", false);
            e.printStackTrace();
        }
    }
    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-textfill: #c0392b;");
        lblMensaje.setText(texto);
    }
}
