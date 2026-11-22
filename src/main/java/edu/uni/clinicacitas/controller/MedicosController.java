package edu.uni.clinicacitas.controller;

import edu.uni.clinicacitas.dao.EspecialidadDAO;
import edu.uni.clinicacitas.dao.MedicoDAO;
import edu.uni.clinicacitas.model.Especialidad;
import edu.uni.clinicacitas.model.MedicoAdmin;
import edu.uni.clinicacitas.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;

public class MedicosController {

    @FXML private TableView<MedicoAdmin> tblMedicos;
    @FXML private TableColumn<MedicoAdmin, String> colUsuario;
    @FXML private TableColumn<MedicoAdmin, String> colCmp;
    @FXML private TableColumn<MedicoAdmin, String> colNombres;
    @FXML private TableColumn<MedicoAdmin, String> colApellidos;
    @FXML private TableColumn<MedicoAdmin, String> colEspecialidad;
    @FXML private TableColumn<MedicoAdmin, String> colEstado;

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private TextField txtCmp;
    @FXML private ComboBox<Especialidad> cmbEspecialidad;
    @FXML private TextField txtNombres;
    @FXML private TextField txtApellidos;
    @FXML private Label lblMensaje;

    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();

    @FXML
    public void initialize() {
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreUsuario()));
        colCmp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCmp()));
        colNombres.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombres()));
        colApellidos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellidos()));
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecialidad()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        try {
            cmbEspecialidad.setItems(FXCollections.observableArrayList(especialidadDAO.listar()));
        } catch (SQLException e) {
            mostrar("No se pudieron cargar las especialidades.", false);
            e.printStackTrace();
        }
        cargar();
    }

    private void cargar() {
        try {
            tblMedicos.setItems(FXCollections.observableArrayList(medicoDAO.listar()));
        } catch (SQLException e) {
            mostrar("No se pudo cargar la lista de médicos.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onRegistrar() {
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText();
        String cmp = txtCmp.getText().trim();
        Especialidad esp = cmbEspecialidad.getValue();
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();

        if (usuario.isEmpty() || clave.isEmpty() || cmp.isEmpty() || esp == null
                || nombres.isEmpty() || apellidos.isEmpty()) {
            mostrar("Complete usuario, contraseña, CMP, especialidad, nombres y apellidos.", false);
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
        if (!cmp.matches("[A-Za-z0-9]{3,10}")) {
            mostrar("El CMP debe tener de 3 a 10 caracteres (letras y números).", false);
            return;
        }
        if (nombres.length() > 60 || apellidos.length() > 60) {
            mostrar("Nombres y apellidos no pueden superar los 60 caracteres.", false);
            return;
        }

        try {
            MedicoDAO.Resultado r = medicoDAO.registrar(usuario, clave,
                    esp.getIdEspecialidad(), cmp, nombres, apellidos);
            switch (r) {
                case OK -> {
                    limpiarFormulario();
                    cargar();
                    mostrar("Médico registrado correctamente.", true);
                }
                case USUARIO_EXISTE -> mostrar("Ya existe un usuario con ese nombre.", false);
                case CMP_EXISTE -> mostrar("Ya existe un médico con ese CMP.", false);
                case DUPLICADO -> mostrar("Ya existe un registro con esos datos.", false);
            }
        } catch (SQLException e) {
            mostrar("No se pudo registrar al médico.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onBaja() {
        MedicoAdmin sel = tblMedicos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione un médico de la tabla.", false);
            return;
        }
        if (!sel.isActivo()) {
            mostrar("El médico ya está dado de baja.", false);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Dar de baja a " + sel.getNombres() + " " + sel.getApellidos()
                        + "? Se cancelarán sus citas programadas futuras y dejará de aparecer en la búsqueda.",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Dar de baja");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        try {
            int canceladas = medicoDAO.darDeBaja(sel.getIdMedico(), sel.getIdUsuario());
            cargar();
            mostrar("Médico dado de baja. Citas futuras canceladas: " + canceladas + ".", true);
        } catch (SQLException e) {
            mostrar("No se pudo dar de baja al médico.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onReactivar() {
        MedicoAdmin sel = tblMedicos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrar("Seleccione un médico de la tabla.", false);
            return;
        }
        if (sel.isActivo()) {
            mostrar("El médico ya está activo.", false);
            return;
        }
        try {
            medicoDAO.reactivar(sel.getIdUsuario());
            cargar();
            mostrar("Médico reactivado.", true);
        } catch (SQLException e) {
            mostrar("No se pudo reactivar al médico.", false);
            e.printStackTrace();
        }
    }

    @FXML
    private void onVolver() {
        try {
            Navegador.abrir(tblMedicos, "admin-view.fxml",
                    "Sistema de Citas Médicas - Administración", 520, 360);
        } catch (IOException e) {
            mostrar("No se pudo volver al menú.", false);
            e.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        txtUsuario.clear();
        txtClave.clear();
        txtCmp.clear();
        cmbEspecialidad.setValue(null);
        txtNombres.clear();
        txtApellidos.clear();
    }

    private void mostrar(String texto, boolean exito) {
        lblMensaje.setStyle(exito ? "-fx-text-fill: #1e8449;" : "-fx-text-fill: #c0392b;");
        lblMensaje.setText(texto);
    }
}