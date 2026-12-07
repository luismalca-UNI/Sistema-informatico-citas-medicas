package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.Atencion;
import edu.uni.clinicacitas.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AtencionDAO {

    public enum Resultado { OK, NO_AUTORIZADO, CITA_CANCELADA }

    private static final String SQL_CITA =
            "SELECT c.IdPaciente, c.Estado FROM dbo.Cita c "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "JOIN dbo.Medico m ON m.IdMedico = h.IdMedico "
                    + "WHERE c.IdCita = ? AND m.IdUsuario = ?";

    private static final String SQL_BUSCAR =
            "SELECT h.Fecha, a.Diagnostico, a.Tratamiento, a.Observaciones "
                    + "FROM dbo.Atencion a "
                    + "JOIN dbo.Cita c ON c.IdCita = a.IdCita "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "WHERE a.IdCita = ?";

    private static final String SQL_UPDATE =
            "UPDATE dbo.Atencion SET Diagnostico = ?, Tratamiento = ?, Observaciones = ?, "
                    + "FechaAtencion = SYSDATETIME() WHERE IdCita = ?";

    private static final String SQL_INSERT =
            "INSERT INTO dbo.Atencion (IdHistoria, IdCita, Diagnostico, Tratamiento, Observaciones) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ATENDIDA =
            "UPDATE dbo.Cita SET Estado = 'Atendida' WHERE IdCita = ?";

    /** Atención ya registrada para la cita; null si todavía no hay. */
    public Atencion buscarPorCita(int idCita) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR)) {
            ps.setInt(1, idCita);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Atencion(
                            rs.getDate("Fecha").toLocalDate(),
                            rs.getString("Diagnostico"),
                            rs.getString("Tratamiento"),
                            rs.getString("Observaciones"));
                }
            }
        }
        return null;
    }

    public Resultado guardar(int idUsuarioMedico, int idCita, String diagnostico,
                             String tratamiento, String observaciones) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                int idPaciente;
                try (PreparedStatement ps = cn.prepareStatement(SQL_CITA)) {
                    ps.setInt(1, idCita);
                    ps.setInt(2, idUsuarioMedico);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            cn.rollback();
                            return Resultado.NO_AUTORIZADO;
                        }
                        if ("Cancelada".equals(rs.getString("Estado"))) {
                            cn.rollback();
                            return Resultado.CITA_CANCELADA;
                        }
                        idPaciente = rs.getInt("IdPaciente");
                    }
                }

                int idHistoria = HistoriaDAO.obtenerOCrearId(cn, idPaciente);

                int filas;
                try (PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
                    ps.setString(1, diagnostico);
                    ps.setString(2, tratamiento);
                    ps.setString(3, observaciones);
                    ps.setInt(4, idCita);
                    filas = ps.executeUpdate();
                }
                if (filas == 0) {
                    try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
                        ps.setInt(1, idHistoria);
                        ps.setInt(2, idCita);
                        ps.setString(3, diagnostico);
                        ps.setString(4, tratamiento);
                        ps.setString(5, observaciones);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(SQL_ATENDIDA)) {
                    ps.setInt(1, idCita);
                    ps.executeUpdate();
                }

                cn.commit();
                return Resultado.OK;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}