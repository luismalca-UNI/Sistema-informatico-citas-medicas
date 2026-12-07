package edu.uni.clinicacitas.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class CitaPaciente {
    private final int idCita;
    private final String medico;
    private final String especialidad;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final String estado;
    private final String motivo;

    public CitaPaciente(int idCita, String medico, String especialidad,
                        LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                        String estado, String motivo) {
        this.idCita = idCita;
        this.medico = medico;
        this.especialidad = especialidad;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.motivo = motivo;
    }

    public int getIdCita() { return idCita; }
    public String getMedico() { return medico; }
    public String getEspecialidad() { return especialidad; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getEstado() { return estado; }
    public String getMotivo() { return motivo; }
}