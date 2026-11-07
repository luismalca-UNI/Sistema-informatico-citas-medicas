package edu.uni.clinicacitas.model;
public class Usuario {
    private final int idUsuario;
    private final String nombreUsuario;
    private final String rol;
    public Usuario(int idUsuario, String nombreUsuario, String rol) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.rol = rol;
    }
    public int getIdUsuario() { return idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getRol() { return rol; }
}
