package edu.uni.clinicacitas.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class HorarioAdmin {
    private final int idHorario;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final String estado; // Libre o Reservada

    public HorarioAdmin(int idHorario, LocalDate fecha, LocalTime horaInicio,
                        LocalTime horaFin, String estado) {
        this.idHorario = idHorario;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
    }

    public int getIdHorario() { return idHorario; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getEstado() { return estado; }
}