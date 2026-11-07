package edu.uni.clinicacitas.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private Label lblMensaje;
    @FXML
    private void onIngresar() {
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText();
        if (usuario.isEmpty() || clave.isEmpty()) {
            lblMensaje.setText("Ingrese su usuario y contraseña.");
            return;
        }
        lblMensaje.setText("Autenticación pendiente de conectar con la base de datos.");
    }
}