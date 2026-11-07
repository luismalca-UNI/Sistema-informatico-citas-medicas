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
}
