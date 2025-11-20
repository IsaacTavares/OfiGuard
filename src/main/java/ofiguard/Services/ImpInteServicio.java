package ofiguard.Services;

import ofiguard.Interfaces.GestionServicio;
import ofiguard.database.Conexion;
import ofiguard.models.Estado;
import ofiguard.models.Municipio;
import ofiguard.models.Servicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static java.sql.DriverManager.getConnection;

public class ImpInteServicio implements GestionServicio {

    public List<Servicio> obtenerServicios() {
        List<Servicio> lista = new ArrayList<>();

        String sql =
                "SELECT s.id_servicio, s.nombre_servicio, s.direccion_servicio, s.telefono_servicio, " +
                        "       s.nombre_responsable_servicio, s.estatus_servicio, " +
                        "       s.fraccionamiento_servicio, s.codigo_postal_servicio, s.municipio_id_municipio, " +
                        "       (SELECT COUNT(*) FROM guardia g WHERE g.servicio_id_servicio = s.id_servicio) AS guardias_asignados " +
                        "FROM servicio s " +
                        "ORDER BY s.id_servicio DESC";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Servicio servicio = new Servicio(
                        rs.getInt("id_servicio"),
                        rs.getString("nombre_servicio"),
                        rs.getString("direccion_servicio"),
                        rs.getString("telefono_servicio"),
                        rs.getString("nombre_responsable_servicio"),
                        rs.getString("estatus_servicio"),
                        rs.getInt("guardias_asignados"),
                        rs.getString("fraccionamiento_servicio"),
                        rs.getString("codigo_postal_servicio"),
                        rs.getInt("municipio_id_municipio")
                );
                lista.add(servicio);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }



    public boolean guardarServicio(Servicio servicio, int idMunicipio, int idAdmin) {
        String sql = "INSERT INTO servicio (" +
                "nombre_servicio, direccion_servicio, telefono_servicio, nombre_responsable_servicio, " +
                "estatus_servicio, fraccionamiento_servicio, codigo_postal_servicio, municipio_id_municipio, id_administrador" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, servicio.getNombre());
            ps.setString(2, servicio.getDireccion());
            ps.setString(3, servicio.getTelefono());
            ps.setString(4, servicio.getResponsable());
            ps.setString(5, servicio.getEstatus());
            ps.setString(6, servicio.getFraccionamiento());
            ps.setString(7, servicio.getCodigoPostal());
            ps.setInt(8, idMunicipio);
            ps.setInt(9, idAdmin);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    public List<Estado> obtenerEstados() {
        List<Estado> estados = new ArrayList<>();
        String sql = "SELECT id_estado, nombre_estado FROM estado";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                estados.add(new Estado(rs.getInt("id_estado"), rs.getString("nombre_estado")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return estados;
    }

    public List<Municipio> obtenerMunicipiosPorEstado(int idEstado) {
        List<Municipio> municipios = new ArrayList<>();
        String sql = "SELECT id_municipio, nombre_municipio, estado_id_estado FROM municipio WHERE estado_id_estado = ?";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEstado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    municipios.add(new Municipio(
                            rs.getInt("id_municipio"),
                            rs.getString("nombre_municipio"),
                            rs.getInt("estado_id_estado")));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return municipios;
    }



    public boolean eliminarServicio(int idServicio) {
        String sql = "DELETE FROM servicio WHERE id_servicio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean tieneGuardiasAsignados(int idServicio) {
        String sql = "SELECT COUNT(*) FROM guardia WHERE servicio_id_servicio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    public boolean cambiarEstatusServicio(int idServicio, String nuevoEstatus) {
        String sql = "UPDATE servicio SET estatus_servicio = ? WHERE id_servicio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstatus);
            ps.setInt(2, idServicio);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    public boolean toggleEstatusServicio(int idServicio, String estatusActual) {
        String nuevo = estatusActual.equalsIgnoreCase("Activo") ? "Inactivo" : "Activo";
        return cambiarEstatusServicio(idServicio, nuevo);
    }






    public boolean actualizarServicio(Servicio servicio, int idMunicipio) {
        String sql = "UPDATE servicio SET " +
                "nombre_servicio = ?, direccion_servicio = ?, telefono_servicio = ?, " +
                "nombre_responsable_servicio = ?, estatus_servicio = ?, fraccionamiento_servicio = ?, " +
                "codigo_postal_servicio = ?, municipio_id_municipio = ? " +
                "WHERE id_servicio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, servicio.getNombre());
            ps.setString(2, servicio.getDireccion());
            ps.setString(3, servicio.getTelefono());
            ps.setString(4, servicio.getResponsable());
            ps.setString(5, servicio.getEstatus());
            ps.setString(6, servicio.getFraccionamiento());
            ps.setString(7, servicio.getCodigoPostal());
            ps.setInt(8, idMunicipio);
            ps.setInt(9, servicio.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Integer obtenerMunicipioIdPorServicio(int idServicio) {
        String sql = "SELECT municipio_id_municipio FROM servicio WHERE id_servicio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Municipio obtenerMunicipioPorId(int idMunicipio) {
        String sql = "SELECT id_municipio, nombre_municipio, estado_id_estado " +
                "FROM municipio WHERE id_municipio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMunicipio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Municipio(
                            rs.getInt("id_municipio"),
                            rs.getString("nombre_municipio"),
                            rs.getInt("estado_id_estado")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Estado obtenerEstadoPorMunicipio(int idMunicipio) {
        String sql = "SELECT e.id_estado, e.nombre_estado " +
                "FROM estado e " +
                "JOIN municipio m ON m.estado_id_estado = e.id_estado " +
                "WHERE m.id_municipio = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMunicipio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Estado(
                            rs.getInt("id_estado"),
                            rs.getString("nombre_estado")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int contarServicios() {
        String sql = "SELECT COUNT(*) FROM servicio";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int contarServiciosActivos() {
        String sql = "SELECT COUNT(*) FROM servicio WHERE estatus_servicio = 'Activo'";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int contarGuardiasAsignados() {
        String sql = "SELECT COUNT(*) FROM guardia WHERE servicio_id_servicio IS NOT NULL";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int contarGuardiasSinAsignar() {
        String sql = "SELECT COUNT(*) FROM guardia WHERE servicio_id_servicio IS NULL";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}

