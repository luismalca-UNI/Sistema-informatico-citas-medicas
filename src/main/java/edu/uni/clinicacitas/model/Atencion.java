package edu.uni.clinicacitas.model;

import java.time.LocalDate;

public class Atencion {
    private final LocalDate fechaCita;
    private final String diagnostico;
    private final String tratamiento;
    private final String observaciones;

    public Atencion(LocalDate fechaCita, String diagnostico,
                    String tratamiento, String observaciones) {
        this.fechaCita = fechaCita;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observaciones = observaciones;
    }

    public LocalDate getFechaCita() { return fechaCita; }
    public String getDiagnostico() { return diagnostico; }
    public String getTratamiento() { return tratamiento; }
    public String getObservaciones() { return observaciones; }
}