package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.PacienteDAO;
import edu.uni.clinicacitas.model.PacienteAdmin;
import edu.uni.clinicacitas.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;

public class PacientesController {

    @FXML private TableView<PacienteAdmin> tblPacientes;
    @FXML private TableColumn<PacienteAdmin, String> colUsuario;
    @FXML private TableColumn<PacienteAdmin, String> colDni;
    @FXML private TableColumn<PacienteAdmin, String> colNombres;
    @FXML private TableColumn<PacienteAdmin, String> colApellidos;
    @FXML private TableColumn<PacienteAdmin, String> colTelefono;
    @FXML private TableColumn<PacienteAdmin, String> colEstado;

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private TextField txtDni;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtNombres;
    @FXML private TextField txtApellidos;
    @FXML private Label lblMensaje;

    private final PacienteDAO pacienteDAO = new PacienteDAO();

    @FXML
    public void initialize() {
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreUsuario()));
        colDni.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDni()));
        colNombres.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombres()));
        colApellidos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellidos()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        cargar();
    }

    private void cargar() {
        try {
            tblPacientes.setItems(FXCollections.observableArrayList(pacienteDAO.listar()));
        } catch (SQLException e) {
            mostrar("No se pudo cargar la lista de pacientes.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onRegistrar() {
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText();
        String dni = txtDni.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();

        if (usuario.isEmpty() || clave.isEmpty() || dni.isEmpty()
                || nombres.isEmpty() || apellidos.isEmpty()) {
            mostrar("Complete usuario, contraseña, DNI, nombres y apellidos.", false);
            return;
        }
        if (!usuario.matches("[A-Za-z0-9._-]{3,50}")) {
            mostrar("El usuario debe tener de 3 a 50 caracteres (letras, números, punto, guion).", false);
            return;
        }
        if (clave.length() < 6 || clave.length() > 50) {
            mostrar("La contraseña debe tener entre 6 y 50 caracteres.", false);
            return;
        }
        if (!dni.matches("\\d{8}")) {
            mostrar("El DNI debe tener exactamente 8 dígitos.", false);
            return;
        }
        if (!telefono.isEmpty() && !telefono.matches("\\d{6,15}")) {
            mostrar("El teléfono debe tener entre 6 y 15 dígitos.", false);
            return;
        }
        if (nombres.length() > 60 || apellidos.length() > 60) {
            mostrar("Nombres y apellidos no pueden superar los 60 caracteres.", false);
            return;
        }

        try {
            PacienteDAO.Resultado r = pacienteDAO.registrar(usuario, clave, dni, nombres,
                    apellidos, telefono.isEmpty() ? null : telefono);
            switch (r) {
                case OK -> {
                    limpiarFormulario();
                    cargar();
                    mostrar("Paciente registrado correctamente.", true);
                }
                case USUARIO_EXISTE -> mostrar("Ya existe un usuario con ese nombre.", false);
                case DNI_EXISTE -> mostrar("Ya existe un paciente con ese DNI.", false);
                case DUPLICADO -> mostrar("Ya existe un registro con esos datos.", false);
            }
        } catch (SQLException e) {
            mostrar("No se pudo registrar al paciente.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onBaja() {
        PacienteAdmin sel = tblPacientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione un paciente de la tabla.", false);
            return;
        }
        if (!sel.isActivo()) {
            mostrar("El paciente ya está dado de baja.", false);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Dar de baja a " + sel.getNombres() + " " + sel.getApellidos()
                        + "? Se cancelarán sus citas programadas futuras.",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Dar de baja");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        try {
            int canceladas = pacienteDAO.darDeBaja(sel.getIdPaciente(), sel.getIdUsuario());
            cargar();
            mostrar("Paciente dado de baja. Citas futuras canceladas: " + canceladas + ".", true);
        } catch (SQLException e) {
            mostrar("No se pudo dar de baja al paciente.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onReactivar() {
        PacienteAdmin sel = tblPacientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione un paciente de la tabla.", false);
            return;
        }
        if (sel.isActivo()) {
            mostrar("El paciente ya está activo.", false);
            return;
        }
        try {
            pacienteDAO.reactivar(sel.getIdUsuario());
            cargar();
            mostrar("Paciente reactivado.", true);
        } catch (SQLException e) {
            mostrar("No se pudo reactivar al paciente.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onVolver() {
        try {
            Navegador.abrir(tblPacientes, "admin-view.fxml",
                    "Sistema de Citas Médicas - Administración", 520, 360);
        } catch (IOException e) {
            mostrar("No se pudo volver al menú.", false);
            e.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        txtUsuario.clear();
        txtClave.clear();
        txtDni.clear();
        txtTelefono.clear();
        txtNombres.clear();
        txtApellidos.clear();
    }

    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-text-fill: #c0392b;");
        lblMensaje.setText(texto);
    }
}