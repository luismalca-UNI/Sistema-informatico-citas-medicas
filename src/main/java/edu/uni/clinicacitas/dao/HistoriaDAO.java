package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.Atencion;
import edu.uni.clinicacitas.model.HistoriaClinica;
import edu.uni.clinicacitas.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistoriaDAO {

    private static final String SQL_PACIENTE =
            "SELECT p.IdPaciente, p.Nombres + ' ' + p.Apellidos AS Paciente, p.Dni "
                    + "FROM dbo.Cita c "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "JOIN dbo.Medico m ON m.IdMedico = h.IdMedico "
                    + "JOIN dbo.Paciente p ON p.IdPaciente = c.IdPaciente "
                    + "WHERE c.IdCita = ? AND m.IdUsuario = ?";

    private static final String SQL_ANTECEDENTES =
            "SELECT Antecedentes FROM dbo.HistoriaClinica WHERE IdHistoria = ?";

    private static final String SQL_ATENCIONES =
            "SELECT h.Fecha, a.Diagnostico, a.Tratamiento, a.Observaciones "
                    + "FROM dbo.Atencion a "
                    + "JOIN dbo.Cita c ON c.IdCita = a.IdCita "
                    + "JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "WHERE a.IdHistoria = ? "
                    + "ORDER BY h.Fecha DESC, h.HoraInicio DESC";

    /** Historia del paciente de la cita; null si la cita no es de este médico. */
    public HistoriaClinica obtenerPorCita(int idUsuarioMedico, int idCita) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            int idPaciente;
            String paciente;
            String dni;
            try (PreparedStatement ps = cn.prepareStatement(SQL_PACIENTE)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idUsuarioMedico);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    idPaciente = rs.getInt("IdPaciente");
                    paciente = rs.getString("Paciente");
                    dni = rs.getString("Dni");
                }
            }

            int idHistoria = obtenerOCrearId(cn, idPaciente);

            String antecedentes = null;
            try (PreparedStatement ps = cn.prepareStatement(SQL_ANTECEDENTES)) {
                ps.setInt(1, idHistoria);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) antecedentes = rs.getString("Antecedentes");
                }
            }
            return new HistoriaClinica(idHistoria, paciente, dni, antecedentes);
        }
    }

    public List<Atencion> listarAtenciones(int idHistoria) throws SQLException {
        List<Atencion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_ATENCIONES)) {
            ps.setInt(1, idHistoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Atencion(
                            rs.getDate("Fecha").toLocalDate(),
                            rs.getString("Diagnostico"),
                            rs.getString("Tratamiento"),
                            rs.getString("Observaciones")));
                }
            }
        }
        return lista;
    }

    /** Devuelve el id de la historia del paciente; si no existe, la crea. */
    public static int obtenerOCrearId(Connection cn, int idPaciente) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT IdHistoria FROM dbo.HistoriaClinica WHERE IdPaciente = ?")) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO dbo.HistoriaClinica (IdPaciente) OUTPUT INSERTED.IdHistoria VALUES (?)")) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}