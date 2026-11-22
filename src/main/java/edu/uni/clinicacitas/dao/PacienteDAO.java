package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.PacienteAdmin;
import edu.uni.clinicacitas.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    public enum Resultado { OK, USUARIO_EXISTE, DNI_EXISTE, DUPLICADO }

    private static final String SQL_LISTAR =
            "SELECT p.IdPaciente, u.IdUsuario, u.NombreUsuario, p.Dni, p.Nombres, "
                    + "p.Apellidos, p.Telefono, u.Activo "
                    + "FROM dbo.Paciente p JOIN dbo.Usuario u ON u.IdUsuario = p.IdUsuario "
                    + "ORDER BY p.Apellidos, p.Nombres";

    private static final String SQL_INSERT =
            "INSERT INTO dbo.Paciente (IdUsuario, Dni, Nombres, Apellidos, Telefono) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_CANCELAR_FUTURAS =
            "UPDATE c SET Estado = 'Cancelada' "
                    + "FROM dbo.Cita c JOIN dbo.Horario h ON h.IdHorario = c.IdHorario "
                    + "WHERE c.IdPaciente = ? AND c.Estado = 'Programada' "
                    + "AND (h.Fecha > CAST(SYSDATETIME() AS DATE) "
                    + "     OR (h.Fecha = CAST(SYSDATETIME() AS DATE) "
                    + "         AND h.HoraInicio > CAST(SYSDATETIME() AS TIME(0))))";

    public List<PacienteAdmin> listar() throws SQLException {
        List<PacienteAdmin> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new PacienteAdmin(
                        rs.getInt("IdPaciente"),
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Dni"),
                        rs.getString("Nombres"),
                        rs.getString("Apellidos"),
                        rs.getString("Telefono"),
                        rs.getBoolean("Activo")));
            }
        }
        return lista;
    }

    public Resultado registrar(String nombreUsuario, String clave, String dni,
                               String nombres, String apellidos, String telefono)
            throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                if (UsuarioDAO.existeNombre(cn, nombreUsuario)) {
                    cn.rollback();
                    return Resultado.USUARIO_EXISTE;
                }
                if (existeDni(cn, dni)) {
                    cn.rollback();
                    return Resultado.DNI_EXISTE;
                }
                int idUsuario = UsuarioDAO.crear(cn, nombreUsuario, clave, "Paciente");
                try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
                    ps.setInt(1, idUsuario);
                    ps.setString(2, dni);
                    ps.setString(3, nombres);
                    ps.setString(4, apellidos);
                    ps.setString(5, telefono);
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

    /** Da de baja al paciente y cancela sus citas futuras; devuelve cuántas canceló. */
    public int darDeBaja(int idPaciente, int idUsuario) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                UsuarioDAO.cambiarEstado(cn, idUsuario, false);
                int canceladas;
                try (PreparedStatement ps = cn.prepareStatement(SQL_CANCELAR_FUTURAS)) {
                    ps.setInt(1, idPaciente);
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

    private static boolean existeDni(Connection cn, String dni) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT 1 FROM dbo.Paciente WHERE Dni = ?")) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}