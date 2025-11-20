package ofiguard.Services;

import ofiguard.Interfaces.GestionGuardia;
import ofiguard.database.Conexion;
import ofiguard.models.Guardia;

import java.io.File;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ImpInteGuardia extends ConBD implements GestionGuardia {



    @Override
    public List<String> obtenerServiciosActivos(List<Integer> idServicios) {
        List<String> servicios = new ArrayList<>();
        String sql = "SELECT id_servicio, nombre_servicio FROM servicio WHERE estatus_servicio = 'Activo'";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                idServicios.add(rs.getInt("id_servicio"));
                servicios.add(rs.getString("nombre_servicio"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return servicios;
    }

    public boolean guardarGuardia(Guardia guardia, int idServicio, String rutaImagen, int idAdministrador) {
        String sql = "INSERT INTO guardia (nombre_guardia, apellido_paterno_guardia, apellido_materno_guardia, curp_guardia, rfc_guardia, nss_guardia, telefono_guardia, edad_guardia, direccion_guardia, fecha_ingreso_guardia, estatus_guardia, imagen_guardia, servicio_id_servicio, id_administrador) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, guardia.getNombre());
            stmt.setString(2, guardia.getApellidoPaterno());
            stmt.setString(3, guardia.getApellidoMaterno());
            stmt.setString(4, guardia.getCurp());
            stmt.setString(5, guardia.getRfc());
            stmt.setString(6, guardia.getNss());
            stmt.setString(7, guardia.getTelefono());
            stmt.setInt(8, guardia.getEdad());
            stmt.setString(9, guardia.getDireccion());
            stmt.setDate(10, java.sql.Date.valueOf(guardia.getIngreso()));
            stmt.setString(11, guardia.getEstatus());
            stmt.setString(12, rutaImagen);
            stmt.setInt(13, idServicio);
            stmt.setInt(14, idAdministrador);

            int filas = stmt.executeUpdate();
            return filas > 0;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }




    @Override
    public boolean actualizarGuardia(Guardia guardia, int idServicio) {
        String sql = "UPDATE guardia SET nombre_guardia=?, apellido_paterno_guardia=?, apellido_materno_guardia=?, curp_guardia=?, rfc_guardia=?, nss_guardia=?, telefono_guardia=?, edad_guardia=?, direccion_guardia=?, fecha_ingreso_guardia=?, estatus_guardia=?, imagen_guardia=?, servicio_id_servicio=? WHERE id_guardia=?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, guardia.getNombre());
            stmt.setString(2, guardia.getApellidoPaterno());
            stmt.setString(3, guardia.getApellidoMaterno());
            stmt.setString(4, guardia.getCurp());
            stmt.setString(5, guardia.getRfc());
            stmt.setString(6, guardia.getNss());
            stmt.setString(7, guardia.getTelefono());
            stmt.setInt(8, guardia.getEdad());
            stmt.setString(9, guardia.getDireccion());
            stmt.setDate(10, java.sql.Date.valueOf(guardia.getIngreso()));
            stmt.setString(11, guardia.getEstatus());
            stmt.setString(12, guardia.getRutaImagen());
            stmt.setInt(13, idServicio);
            stmt.setInt(14, guardia.getId());

            int filas = stmt.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void eliminarGuardia(int idGuardia) {
        String sql = "DELETE FROM guardia WHERE id_guardia = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idGuardia);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public Guardia obtenerGuardiaPorId(int id) {
        Guardia guardia = null;

        String query = "SELECT g.*, s.nombre_servicio " +
                "FROM guardia g " +
                "LEFT JOIN servicio s ON g.servicio_id_servicio = s.id_servicio " +
                "WHERE g.id_guardia = ?";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String nombre = rs.getString("nombre_guardia");
                String apellidoPaterno = rs.getString("apellido_paterno_guardia");
                String apellidoMaterno = rs.getString("apellido_materno_guardia");
                String curp = rs.getString("curp_guardia");
                String rfc = rs.getString("rfc_guardia");
                String nss = rs.getString("nss_guardia");
                String telefono = rs.getString("telefono_guardia");
                int edad = rs.getInt("edad_guardia");
                String direccion = rs.getString("direccion_guardia");
                LocalDate fechaIngreso = rs.getDate("fecha_ingreso_guardia").toLocalDate();
                String estatus = rs.getString("estatus_guardia");
                String rutaImagen = rs.getString("imagen_guardia");
                String servicio = rs.getString("nombre_servicio");

                guardia = new Guardia(nombre, apellidoPaterno, apellidoMaterno, curp, rfc, nss, telefono,
                        edad, direccion, fechaIngreso, estatus, rutaImagen);
                guardia.setId(id);
                guardia.setServicio(servicio);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return guardia;
    }
}
