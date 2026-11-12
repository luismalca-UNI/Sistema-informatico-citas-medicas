package edu.uni.clinicacitas.model;

import java.time.LocalTime;

public class CitaAgenda {
    private final int idCita;
    private final String paciente;
    private final String dni;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final String estado;
    private final String motivo;

    public CitaAgenda(int idCita, String paciente, String dni,
                      LocalTime horaInicio, LocalTime horaFin,
                      String estado, String motivo) {
        this.idCita = idCita;
        this.paciente = paciente;
        this.dni = dni;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.motivo = motivo;
    }

    public int getIdCita() { return idCita; }
    public String getPaciente() { return paciente; }
    public String getDni() { return dni; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getEstado() { return estado; }
    public String getMotivo() { return motivo; }
}