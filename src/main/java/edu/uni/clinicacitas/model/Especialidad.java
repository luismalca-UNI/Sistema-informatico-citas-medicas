package edu.uni.clinicacitas.model;
public class Especialidad {
    private final int idEspecialidad;
    private final String nombre;
    public Especialidad(int idEspecialidad, String nombre) {
        this.idEspecialidad = idEspecialidad;
        this.nombre = nombre;
    }
    public int getIdEspecialidad() { return idEspecialidad; }
    public String getNombre() { return nombre; }
    @Override
    public String toString() { return nombre; } // lo que muestra el ComboBox
}