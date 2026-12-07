package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.CitaAgenda;
import edu.uni.clinicacitas.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AgendaDAO {

    private static final String SQL =
            "SELECT c.IdCita, p.Nombres + ' ' + p.Apellidos AS Paciente, p.Dni, "
                    + "h.HoraInicio, h.HoraFin, c.Estado, c.Motivo "
                    + "FROM dbo.Cita c "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "JOIN dbo.Medico m ON m.IdMedico = h.IdMedico "
                    + "JOIN dbo.Paciente p ON p.IdPaciente = c.IdPaciente "
                    + "WHERE m.IdUsuario = ? AND h.Fecha = ? AND c.Estado <> 'Cancelada' "
                    + "ORDER BY h.HoraInicio";

    public List<CitaAgenda> listarDelDia(int idUsuarioMedico, LocalDate fecha) throws SQLException {
        List<CitaAgenda> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL)) {
            ps.setInt(1, idUsuarioMedico);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new CitaAgenda(
                            rs.getInt("IdCita"),
                            rs.getString("Paciente"),
                            rs.getString("Dni"),
                            rs.getTime("HoraInicio").toLocalTime(),
                            rs.getTime("HoraFin").toLocalTime(),
                            rs.getString("Estado"),
                            rs.getString("Motivo")));
                }
            }
        }
        return lista;
    }
}