package edu.uni.clinicacitas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import edu.uni.clinicacitas.model.CitaPaciente;
import edu.uni.clinicacitas.util.ConexionBD;

public class CitaDAO {

    // ==========================================
    // ENUMS
    // ==========================================

    public enum Resultado {
        OK,
        HORARIO_OCUPADO,
        PACIENTE_CON_CRUCE,
        NO_ES_PACIENTE
    }

    public enum ResultadoCancelacion {
        OK,
        NO_ENCONTRADA,
        YA_NO_PROGRAMADA,
        FECHA_PASADA
    }

    // ==========================================
    // CONSULTAS SQL
    // ==========================================

    private static final String SQL_PACIENTE =
            "SELECT IdPaciente FROM dbo.Paciente WHERE IdUsuario = ?";

    private static final String SQL_INSERT =
            "INSERT INTO dbo.Cita (IdPaciente, IdHorario, Motivo) VALUES (?, ?, ?)";

    private static final String SQL_LISTAR =
            "SELECT c.IdCita, m.Nombres + ' ' + m.Apellidos AS Medico, "
                    + "e.Nombre AS Especialidad, h.Fecha, h.HoraInicio, h.HoraFin, c.Estado, c.Motivo "
                    + "FROM dbo.Cita c "
                    + "JOIN dbo.Paciente p ON p.IdPaciente = c.IdPaciente "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "JOIN dbo.Medico m ON m.IdMedico = h.IdMedico "
                    + "JOIN dbo.Especialidad e ON e.IdEspecialidad = m.IdEspecialidad "
                    + "WHERE p.IdUsuario = ? "
                    + "ORDER BY h.Fecha DESC, h.HoraInicio DESC";

    private static final String SQL_CANCELAR =
            "UPDATE c SET Estado = 'Cancelada' "
                    + "FROM dbo.Cita c "
                    + "JOIN dbo.Paciente p ON p.IdPaciente = c.IdPaciente "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "WHERE c.IdCita = ? AND p.IdUsuario = ? AND c.Estado = 'Programada' "
                    + "AND (h.Fecha > CAST(SYSDATETIME() AS DATE) "
                    + "     OR (h.Fecha = CAST(SYSDATETIME() AS DATE) "
                    + "         AND h.HoraInicio > CAST(SYSDATETIME() AS TIME(0))))";

    private static final String SQL_ESTADO_CITA =
            "SELECT c.Estado FROM dbo.Cita c "
                    + "JOIN dbo.Paciente p ON p.IdPaciente = c.IdPaciente "
                    + "WHERE c.IdCita = ? AND p.IdUsuario = ?";

    // ==========================================
    // MÉTODOS PÚBLICOS
    // ==========================================

    public Resultado registrar(int idUsuario, int idHorario, String motivo) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            int idPaciente;

            // Obtener ID del paciente
            try (PreparedStatement ps = cn.prepareStatement(SQL_PACIENTE)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Resultado.NO_ES_PACIENTE;
                    }
                    idPaciente = rs.getInt(1);
                }
            }

            // Insertar la cita
            try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
                ps.setInt(1, idPaciente);
                ps.setInt(2, idHorario);
                ps.setString(3, motivo);
                ps.executeUpdate();
                return Resultado.OK;
            } catch (SQLException e) {
                // 2601 / 2627: La franja ya tiene una cita activa (índice único)
                if (tieneCodigo(e, 2601) || tieneCodigo(e, 2627)) {
                    return Resultado.HORARIO_OCUPADO;
                }
                // 50001: Lo lanza el trigger TR_Cita_SinCruce (el paciente ya tiene otra cita que se cruza)
                if (tieneCodigo(e, 50001)) {
                    return Resultado.PACIENTE_CON_CRUCE;
                }
                throw e;
            }
        }
    }

    /**
     * Todas las citas del paciente que tiene la sesión, de la más reciente a la más antigua.
     */
    public List<CitaPaciente> listarPorPaciente(int idUsuario) throws SQLException {
        List<CitaPaciente> lista = new ArrayList<>();

        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new CitaPaciente(
                            rs.getInt("IdCita"),
                            rs.getString("Medico"),
                            rs.getString("Especialidad"),
                            rs.getDate("Fecha").toLocalDate(),
                            rs.getTime("HoraInicio").toLocalTime(),
                            rs.getTime("HoraFin").toLocalTime(),
                            rs.getString("Estado"),
                            rs.getString("Motivo")
                    ));
                }
            }
        }
        return lista;
    }

    public ResultadoCancelacion cancelar(int idUsuario, int idCita) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            // Intentar cancelar cita
            try (PreparedStatement ps = cn.prepareStatement(SQL_CANCELAR)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idUsuario);
                if (ps.executeUpdate() == 1) {
                    return ResultadoCancelacion.OK;
                }
            }

            // No se canceló: averigar la causa
            try (PreparedStatement ps = cn.prepareStatement(SQL_ESTADO_CITA)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return ResultadoCancelacion.NO_ENCONTRADA;
                    }
                    if (!"Programada".equals(rs.getString("Estado"))) {
                        return ResultadoCancelacion.YA_NO_PROGRAMADA;
                    }
                    return ResultadoCancelacion.FECHA_PASADA;
                }
            }
        }
    }

    // ==========================================
    // MÉTODOS PRIVADOS AUXILIARES
    // ==========================================

    /**
     * SQL Server puede devolver varios errores encadenados: se revisan todos.
     */
    private static boolean tieneCodigo(SQLException e, int codigo) {
        for (SQLException x = e; x != null; x = x.getNextException()) {
            if (x.getErrorCode() == codigo) {
                return true;
            }
        }
        return false;
    }
}