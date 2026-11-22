package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.MedicoAdmin;
import edu.uni.clinicacitas.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicoDAO {

    public enum Resultado { OK, USUARIO_EXISTE, CMP_EXISTE, DUPLICADO }

    private static final String SQL_BASE =
            "SELECT m.IdMedico, u.IdUsuario, u.NombreUsuario, m.Cmp, m.Nombres, m.Apellidos, "
                    + "e.Nombre AS Especialidad, u.Activo "
                    + "FROM dbo.Medico m "
                    + "JOIN dbo.Usuario u ON u.IdUsuario = m.IdUsuario "
                    + "JOIN dbo.Especialidad e ON e.IdEspecialidad = m.IdEspecialidad ";

    private static final String ORDEN = "ORDER BY m.Apellidos, m.Nombres";

    private static final String SQL_INSERT =
            "INSERT INTO dbo.Medico (IdUsuario, IdEspecialidad, Cmp, Nombres, Apellidos) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_CANCELAR_FUTURAS =
            "UPDATE c SET Estado = 'Cancelada' "
                    + "FROM dbo.Cita c JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "WHERE h.IdMedico = ? AND c.Estado = 'Programada' "
                    + "AND (h.Fecha > CAST(SYSDATETIME() AS DATE) "
                    + "     OR (h.Fecha = CAST(SYSDATETIME() AS DATE) "
                    + "         AND h.HoraInicio > CAST(SYSDATETIME() AS TIME(0))))";

    public List<MedicoAdmin> listar() throws SQLException {
        return consultar("");
    }

    public List<MedicoAdmin> listarActivos() throws SQLException {
        return consultar("WHERE u.Activo = 1 ");
    }

    private List<MedicoAdmin> consultar(String filtro) throws SQLException {
        List<MedicoAdmin> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_BASE + filtro + ORDEN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new MedicoAdmin(
                        rs.getInt("IdMedico"),
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Cmp"),
                        rs.getString("Nombres"),
                        rs.getString("Apellidos"),
                        rs.getString("Especialidad"),
                        rs.getBoolean("Activo")));
            }
        }
        return lista;
    }

    public Resultado registrar(String nombreUsuario, String clave, int idEspecialidad,
                               String cmp, String nombres, String apellidos) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                if (UsuarioDAO.existeNombre(cn, nombreUsuario)) {
                    cn.rollback();
                    return Resultado.USUARIO_EXISTE;
                }
                if (existeCmp(cn, cmp)) {
                    cn.rollback();
                    return Resultado.CMP_EXISTE;
                }
                int idUsuario = UsuarioDAO.crear(cn, nombreUsuario, clave, "Médico");
                try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, idEspecialidad);
                    ps.setString(3, cmp);
                    ps.setString(4, nombres);
                    ps.setString(5, apellidos);
                    ps.executeUpdate();
                }
                cn.commit();
                return Resultado.OK;
            } catch (SQLException e) {
                cn.rollback();
                if (UsuarioDAO.esDuplicado(e)) return Resultado.DUPLICADO;
                throw e;
            }
        }
    }

    /** Da de baja al médico y cancela sus citas futuras; devuelve cuántas canceló. */
    public int darDeBaja(int idMedico, int idUsuario) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                UsuarioDAO.cambiarEstado(cn, idUsuario, false);
                int canceladas;
                try (PreparedStatement ps = cn.prepareStatement(SQL_CANCELAR_FUTURAS)) {
                    ps.setInt(1, idMedico);
                    canceladas = ps.executeUpdate();
                }
                cn.commit();
                return canceladas;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void reactivar(int idUsuario) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            UsuarioDAO.cambiarEstado(cn, idUsuario, true);
        }
    }

    private static boolean existeCmp(Connection cn, String cmp) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT 1 FROM dbo.Medico WHERE Cmp = ?")) {
            ps.setString(1, cmp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}