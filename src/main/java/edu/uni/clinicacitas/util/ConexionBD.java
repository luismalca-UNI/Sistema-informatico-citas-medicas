package edu.uni.clinicacitas.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class ConexionBD {
    public static Connection obtener() throws SQLException {
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String clave = System.getenv("DB_PASSWORD");
        if (url == null || usuario == null || clave == null) {
            throw new SQLException("Faltan las variables de entorno DB_URL, DB_USER o DB_PASSWORD.");
        }
        return DriverManager.getConnection(url, usuario, clave);
    }
}
