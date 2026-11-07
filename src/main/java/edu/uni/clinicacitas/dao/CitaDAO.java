package edu.uni.clinicacitas.dao;
import edu.uni.clinicacitas.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
public class CitaDAO {
    public enum Resultado { OK, HORARIO_OCUPADO, PACIENTE_CON_CRUCE,
        NO_ES_PACIENTE }
    private static final String SQL_PACIENTE ="SELECT IdPaciente FROM dbo.Paciente WHERE IdUsuario = ?";
    private static final String SQL_INSERT =
            "INSERT INTO dbo.Cita (IdPaciente, IdHorario, Motivo) VALUES (?, ?, ?)";
    public Resultado registrar(int idUsuario, int idHorario, String motivo)
            throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            int idPaciente;
            try (PreparedStatement ps = cn.prepareStatement(SQL_PACIENTE)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return Resultado.NO_ES_PACIENTE;
                    idPaciente = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
                ps.setInt(1, idPaciente);
                ps.setInt(2, idHorario);
                ps.setString(3, motivo);
                ps.executeUpdate();
                return Resultado.OK;
            } catch (SQLException e) {
// 2601 / 2627: la franja ya tiene una cita activa (índice único)
                if (tieneCodigo(e, 2601) || tieneCodigo(e, 2627)) return
                        Resultado.HORARIO_OCUPADO;
// 50001: lo lanza el trigger TR_Cita_SinCruce (el paciente ya tiene otra cita que se cruza)
                if (tieneCodigo(e, 50001)) return
                        Resultado.PACIENTE_CON_CRUCE;
                throw e;
            }
        }
    }
    /** SQL Server puede devolver varios errores encadenados: se revisan
     todos. */
    private static boolean tieneCodigo(SQLException e, int codigo) {
        for (SQLException x = e; x != null; x = x.getNextException()) {
            if (x.getErrorCode() == codigo) return true;
        }
        return false;
    }
}
