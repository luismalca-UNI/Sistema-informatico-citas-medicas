package edu.uni.clinicacitas.model;
import java.time.LocalDate;
import java.time.LocalTime;
public class HorarioDisponible {
    private final int idHorario;
    private final String medico;
    private final String especialidad;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    public HorarioDisponible(int idHorario, String medico, String especialidad, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        this.idHorario = idHorario;
        this.medico = medico;
        this.especialidad = especialidad;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }
    public int getIdHorario() { return idHorario; }
    public String getMedico() { return medico; }
    public String getEspecialidad() { return especialidad; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
}
