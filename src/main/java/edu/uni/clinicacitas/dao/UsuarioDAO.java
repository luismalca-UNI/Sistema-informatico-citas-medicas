package edu.uni.clinicacitas.dao;
import edu.uni.clinicacitas.model.Usuario;
import edu.uni.clinicacitas.util.ConexionBD;
import edu.uni.clinicacitas.util.Seguridad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
public class UsuarioDAO {
    private static final String SQL =
            "SELECT u.IdUsuario, u.NombreUsuario, r.Nombre AS Rol "
                    + "FROM dbo.Usuario u JOIN dbo.Rol r ON r.IdRol = u.IdRol "
                    + "WHERE u.NombreUsuario = ? AND u.Clave = ? AND u.Activo = 1";
    /** Devuelve el usuario si las credenciales son válidas; null si no. */
    public Usuario autenticar(String nombreUsuario, String clave) throws
            SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL)) {
            ps.setString(1, nombreUsuario);
            ps.setBytes(2, Seguridad.sha256(clave));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("IdUsuario"),
                            rs.getString("NombreUsuario"),
                            rs.getString("Rol"));
                }
            }
        }
        return null;
    }

    /** true si ya existe un usuario con ese nombre. */
    public static boolean existeNombre(Connection cn, String nombreUsuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT 1 FROM dbo.Usuario WHERE NombreUsuario = ?")) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Crea el usuario con la clave cifrada y el rol indicado; devuelve su id. */
    public static int crear(Connection cn, String nombreUsuario, String clave, String rol)
            throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO dbo.Usuario (NombreUsuario, Clave, IdRol) "
                        + "OUTPUT INSERTED.IdUsuario "
                        + "SELECT ?, ?, r.IdRol FROM dbo.Rol r WHERE r.Nombre = ?")) {
            ps.setString(1, nombreUsuario);
            ps.setBytes(2, Seguridad.sha256(clave));
            ps.setString(3, rol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No existe el rol " + rol);
    }

    /** Activa (true) o da de baja (false) a un usuario. */
    public static void cambiarEstado(Connection cn, int idUsuario, boolean activo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE dbo.Usuario SET Activo = ? WHERE IdUsuario = ?")) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /** true si el error (o alguno de los encadenados) es de valor duplicado: 2601 o 2627. */
    public static boolean esDuplicado(SQLException e) {
        for (SQLException x = e; x != null; x = x.getNextException()) {
            if (x.getErrorCode() == 2601 || x.getErrorCode() == 2627) return true;
        }
        return false;
    }
}
