package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.UsuarioDAO;
import edu.uni.clinicacitas.model.Sesion;
import edu.uni.clinicacitas.model.Usuario;
import edu.uni.clinicacitas.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void onIngresar() {
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText();

        if (usuario.isEmpty() || clave.isEmpty()) {
            lblMensaje.setText("Ingrese su usuario y contraseña.");
            return;
        }

        try {
            Usuario u = usuarioDAO.autenticar(usuario, clave);
            if (u == null) {
                lblMensaje.setText("Usuario o contraseña incorrectos.");
                return;
            }
            Sesion.setUsuario(u);

            if ("Paciente".equals(u.getRol())) {
                Navegador.abrir(txtUsuario, "busqueda-view.fxml",
                        "Sistema de Citas Médicas - Búsqueda de horarios", 820, 520);
            } else if ("Médico".equals(u.getRol())) {
                Navegador.abrir(txtUsuario, "agenda-view.fxml",
                        "Sistema de Citas Médicas - Agenda diaria", 900, 520);
            } else if ("Administrador".equals(u.getRol())) {
                Navegador.abrir(txtUsuario, "admin-view.fxml",
                        "Sistema de Citas Médicas - Administración", 520, 360);
            } else {
                Navegador.abrir(txtUsuario, "panel-view.fxml",
                        "Sistema de Citas Médicas - Panel", 520, 320);
            }
        } catch (SQLException e) {
            lblMensaje.setText("No se pudo conectar con la base de datos.");
            e.printStackTrace();
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la siguiente pantalla.");
            e.printStackTrace();
        }
    }
}