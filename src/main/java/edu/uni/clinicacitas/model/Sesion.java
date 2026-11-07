package edu.uni.clinicacitas.model;
public class Sesion {
    private static Usuario usuarioActual;
    public static Usuario getUsuario() { return usuarioActual; }
    public static void setUsuario(Usuario u) { usuarioActual = u; }
    public static void cerrar() { usuarioActual = null; }
}
