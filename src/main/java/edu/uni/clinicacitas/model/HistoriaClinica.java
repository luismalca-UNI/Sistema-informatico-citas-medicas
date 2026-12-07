package edu.uni.clinicacitas.model;

public class HistoriaClinica {
    private final int idHistoria;
    private final String paciente;
    private final String dni;
    private final String antecedentes;

    public HistoriaClinica(int idHistoria, String paciente, String dni, String antecedentes) {
        this.idHistoria = idHistoria;
        this.paciente = paciente;
        this.dni = dni;
        this.antecedentes = antecedentes;
    }

    public int getIdHistoria() { return idHistoria; }
    public String getPaciente() { return paciente; }
    public String getDni() { return dni; }
    public String getAntecedentes() { return antecedentes; }
}