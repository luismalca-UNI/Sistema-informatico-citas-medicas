package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.UsuarioDAO;
import edu.uni.clinicacitas.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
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
            } else {
                lblMensaje.setStyle("-fx-text-fill: #1e8449;");
                lblMensaje.setText("Bienvenido, " + u.getNombreUsuario() + " (" + u.getRol() + ")");
            }
        } catch (SQLException e) {
            lblMensaje.setStyle("-fx-text-fill: #c0392b;");
            lblMensaje.setText("No se pudo conectar con la base de datos.");
            e.printStackTrace();
        }
    }
}