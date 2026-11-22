package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class AdminController {

    @FXML private Label lblBienvenida;
    @FXML private Label lblMensaje;

    @FXML
    public void initialize() {
        if (Sesion.getUsuario() != null) {
            lblBienvenida.setText("Administrador: " + Sesion.getUsuario().getNombreUsuario());
        }
    }

    @FXML
    private void onPacientes() {
        abrir("pacientes-admin-view.fxml", "Sistema de Citas Médicas - Pacientes", 900, 700);
    }

    @FXML
    private void onMedicos() {
        abrir("medicos-admin-view.fxml", "Sistema de Citas Médicas - Médicos", 900, 700);
    }

    @FXML
    private void onHorarios() {
        abrir("horarios-admin-view.fxml", "Sistema de Citas Médicas - Horarios", 780, 640);
    }

    @FXML
    private void onCerrarSesion() {
        Sesion.cerrar();
        abrir("login-view.fxml", "Sistema de Citas Médicas - Inicio de sesión", 400, 420);
    }

    private void abrir(String fxml, String titulo, double ancho, double alto) {
        try {
            Navegador.abrir(lblBienvenida, fxml, titulo, ancho, alto);
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la pantalla.");
            e.printStackTrace();
        }
    }
}