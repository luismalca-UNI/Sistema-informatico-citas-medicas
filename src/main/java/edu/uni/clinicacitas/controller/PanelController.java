package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.model.Usuario;
import edu.uni.clinicacitas.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.io.IOException;

public class PanelController {

    @FXML private Label lblBienvenida;
    @FXML private Label lblDetalle;

    @FXML
    public void initialize() {
        Usuario u = Sesion.getUsuario();
        if (u != null) {
            lblBienvenida.setText("Bienvenido, " + u.getNombreUsuario());
            lblDetalle.setText("Perfil: " + u.getRol()
                    + ". Las funciones de este perfil se habilitarán en los siguientes sprints.");
        }
    }

    @FXML
    private void onCerrarSesion() {
        Sesion.cerrar();
        try {
            Navegador.abrir(lblBienvenida, "login-view.fxml",
                    "Sistema de Citas Médicas - Inicio de sesión", 400, 420);
        } catch (IOException e) {
            lblDetalle.setText("No se pudo volver al inicio de sesión.");
            e.printStackTrace();
        }
    }
}