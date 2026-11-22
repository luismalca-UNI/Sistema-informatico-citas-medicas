package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.HorarioAdmin;
import edu.uni.clinicacitas.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HorarioAdminDAO {

    public static final int CRUCE = -1;

    public enum ResultadoEliminacion { OK, NO_ENCONTRADO, CON_CITAS }

    private static final String SQL_LISTAR =
            "SELECT h.IdHorario, h.Fecha, h.HoraInicio, h.HoraFin, "
                    + "CASE WHEN EXISTS (SELECT 1 FROM dbo.Cita c "
                    + "                  WHERE c.IdHorario = h.IdHorario AND c.Estado <> 'Cancelada') "
                    + "     THEN 'Reservada' ELSE 'Libre' END AS Estado "
                    + "FROM dbo.Horario h WHERE h.IdMedico = ? AND h.Fecha = ? "
                    + "ORDER BY h.HoraInicio";

    private static final String SQL_CRUCE =
            "SELECT COUNT(*) FROM dbo.Horario "
                    + "WHERE IdMedico = ? AND Fecha = ? AND HoraInicio < ? AND HoraFin > ?";

    private static final String SQL_INSERT =
            "INSERT INTO dbo.Horario (IdMedico, Fecha, HoraInicio, HoraFin) VALUES (?, ?, ?, ?)";

    private static final String SQL_ELIMINAR =
            "DELETE FROM dbo.Horario WHERE IdHorario = ? "
                    + "AND NOT EXISTS (SELECT 1 FROM dbo.Cita c WHERE c.IdHorario = ?)";

    public List<HorarioAdmin> listar(int idMedico, LocalDate fecha) throws SQLException {
        List<HorarioAdmin> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR)) {
            ps.setInt(1, idMedico);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HorarioAdmin(
                            rs.getInt("IdHorario"),
                            rs.getDate("Fecha").toLocalDate(),
                            rs.getTime("HoraInicio").toLocalTime(),
                            rs.getTime("HoraFin").toLocalTime(),
                            rs.getString("Estado")));
                }
            }
        }
        return lista;
    }

    /**
     * Publica turnos consecutivos de 'minutos' entre inicio y fin.
     * Devuelve cuántos creó, o CRUCE si el rango se solapa con turnos existentes del médico.
     */
    public int publicar(int idMedico, LocalDate fecha, LocalTime inicio, LocalTime fin,
                        int minutos) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(SQL_CRUCE)) {
                    ps.setInt(1, idMedico);
                    ps.setDate(2, Date.valueOf(fecha));
                    ps.setTime(3, Time.valueOf(fin));
                    ps.setTime(4, Time.valueOf(inicio));
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            cn.rollback();
                            return CRUCE;
                        }
                    }
                }

                int creados = 0;
                try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
                    for (LocalTime t = inicio; !t.plusMinutes(minutos).isAfter(fin);
                         t = t.plusMinutes(minutos)) {
                        ps.setInt(1, idMedico);
                        ps.setDate(2, Date.valueOf(fecha));
                        ps.setTime(3, Time.valueOf(t));
                        ps.setTime(4, Time.valueOf(t.plusMinutes(minutos)));
                        ps.addBatch();
                        creados++;
                    }
                    ps.executeBatch();
                }
                cn.commit();
                return creados;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public ResultadoEliminacion eliminar(int idHorario) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            try (PreparedStatement ps = cn.prepareStatement(SQL_ELIMINAR)) {
                ps.setInt(1, idHorario);
                ps.setInt(2, idHorario);
                if (ps.executeUpdate() == 1) return ResultadoEliminacion.OK;
            }
            // No se eliminó: se averigua por qué
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT 1 FROM dbo.Horario WHERE IdHorario = ?")) {
                ps.setInt(1, idHorario);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? ResultadoEliminacion.CON_CITAS
                            : ResultadoEliminacion.NO_ENCONTRADO;
                }
            }
        }
    }
}