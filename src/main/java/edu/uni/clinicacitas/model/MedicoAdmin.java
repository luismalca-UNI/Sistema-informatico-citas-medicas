package edu.uni.clinicacitas.model;

public class MedicoAdmin {
    private final int idMedico;
    private final int idUsuario;
    private final String nombreUsuario;
    private final String cmp;
    private final String nombres;
    private final String apellidos;
    private final String especialidad;
    private final boolean activo;

    public MedicoAdmin(int idMedico, int idUsuario, String nombreUsuario, String cmp,
                       String nombres, String apellidos, String especialidad, boolean activo) {
        this.idMedico = idMedico;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.cmp = cmp;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    public int getIdMedico() { return idMedico; }
    public int getIdUsuario() { return idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getCmp() { return cmp; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getEspecialidad() { return especialidad; }
    public boolean isActivo() { return activo; }
    public String getEstado() { return activo ? "Activo" : "De baja"; }

    @Override
    public String toString() { return nombres + " " + apellidos + " - " + especialidad; } // lo que muestra el ComboBox
}