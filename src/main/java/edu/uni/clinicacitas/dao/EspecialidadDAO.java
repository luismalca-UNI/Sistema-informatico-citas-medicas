package edu.uni.clinicacitas.dao;

import edu.uni.clinicacitas.model.Especialidad;
import edu.uni.clinicacitas.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class EspecialidadDAO {
    public List<Especialidad> listar() throws SQLException {
        String sql = "SELECT IdEspecialidad, Nombre FROM dbo.Especialidad ORDER BY Nombre";
        List<Especialidad> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Especialidad(rs.getInt("IdEspecialidad"),
                        rs.getString("Nombre")));
            }
        }
        return lista;
    }
}