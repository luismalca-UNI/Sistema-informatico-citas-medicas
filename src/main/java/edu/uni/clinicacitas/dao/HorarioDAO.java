package edu.uni.clinicacitas.dao;
import edu.uni.clinicacitas.model.HorarioDisponible;
import edu.uni.clinicacitas.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class HorarioDAO {
    private static final String SQL =
            "SELECT h.IdHorario, m.Nombres + ' ' + m.Apellidos AS Medico, "
                    + "e.Nombre AS Especialidad, h.Fecha, h.HoraInicio, h.HoraFin "
                    + "FROM dbo.Horario h "
                    + "JOIN dbo.Medico m ON m.IdMedico = h.IdMedico "
                    + "JOIN dbo.Usuario u ON u.IdUsuario = m.IdUsuario "
                    + "JOIN dbo.Especialidad e ON e.IdEspecialidad = m.IdEspecialidad "
                    + "WHERE e.IdEspecialidad = ? AND h.Fecha = ? AND u.Activo = 1 "
                    + "AND NOT EXISTS (SELECT 1 FROM dbo.Cita c "
                    + "                WHERE c.IdHorario = h.IdHorario AND c.Estado <> 'Cancelada') "
                    + "ORDER BY h.HoraInicio";
    public List<HorarioDisponible> buscarDisponibles(int idEspecialidad,
                                                     LocalDate fecha)
            throws SQLException {
        List<HorarioDisponible> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL)) {
            ps.setInt(1, idEspecialidad);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HorarioDisponible(
                            rs.getInt("IdHorario"),
                            rs.getString("Medico"),
                            rs.getString("Especialidad"),
                            rs.getDate("Fecha").toLocalDate(),
                            rs.getTime("HoraInicio").toLocalTime(),
                            rs.getTime("HoraFin").toLocalTime()));
                }
            }
        }
        return lista;
    }
}
