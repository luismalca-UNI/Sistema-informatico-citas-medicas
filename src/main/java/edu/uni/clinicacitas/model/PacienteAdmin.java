package edu.uni.clinicacitas.model;

public class PacienteAdmin {
    private final int idPaciente;
    private final int idUsuario;
    private final String nombreUsuario;
    private final String dni;
    private final String nombres;
    private final String apellidos;
    private final String telefono;
    private final boolean activo;

    public PacienteAdmin(int idPaciente, int idUsuario, String nombreUsuario, String dni,
                         String nombres, String apellidos, String telefono, boolean activo) {
        this.idPaciente = idPaciente;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.activo = activo;
    }

    public int getIdPaciente() { return idPaciente; }
    public int getIdUsuario() { return idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getDni() { return dni; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getTelefono() { return telefono; }
    public boolean isActivo() { return activo; }
    public String getEstado() { return activo ? "Activo" : "De baja"; }
}