package ofiguard.Services;

import ofiguard.database.Conexion;
import ofiguard.models.Alerta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertaService {

    public static List<Alerta> obtenerAlertas() {
        List<Alerta> lista = new ArrayList<>();

        String sql = """
    SELECT  a.id_alerta,
            CONCAT(g.nombre_guardia, ' ', g.apellido_paterno_guardia, ' ', g.apellido_materno_guardia) AS nombre_guardia,
            a.mensaje AS descripcion,
            a.fecha_alerta
    FROM alerta_falta a
    JOIN guardia g ON a.id_guardia = g.id_guardia
    ORDER BY a.fecha_alerta DESC
    """;

        try (Connection con = new Conexion().conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_alerta");
                String nombre = rs.getString("nombre_guardia");
                String descripcion = rs.getString("descripcion");
                String fecha = String.valueOf(rs.getTimestamp("fecha_alerta"));

                String tipo;
                String mensajeLower = descripcion.toLowerCase();
                if (mensajeLower.contains("leves")) {
                    tipo = "Leve";
                } else if (mensajeLower.contains("muy graves")) {
                    tipo = "Muy Grave";
                } else if (mensajeLower.contains("graves")) {
                    tipo = "Grave";
                } else {
                    tipo = "Desconocido";
                }

                lista.add(new Alerta(id, nombre, tipo, fecha, descripcion));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }


    public static boolean eliminarAlerta(int idAlerta) {
        String sql = "DELETE FROM alerta_falta WHERE id_alerta = ?";
        try (Connection con = new Conexion().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAlerta);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
