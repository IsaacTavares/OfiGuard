package ofiguard.Services;

import ofiguard.Interfaces.GestionAdmin;
import ofiguard.models.Admin;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ImpInteAdmin extends ConBD implements GestionAdmin {
    
    @Override
    public void guardarAdmin(Admin admin) {
        String sql = """
            INSERT INTO administrador (nombre_administrador, apellido_paterno_administrador,
            apellido_materno_administrador, usuario_administrador, contraseña_administrador,
            fecha_creacion_administrador) VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, admin.getNombre());
            stmt.setString(2, admin.getApellidoPaterno());
            stmt.setString(3, admin.getApellidoMaterno());
            stmt.setString(4, admin.getUsuario());
            stmt.setString(5, admin.getContrasena());
            stmt.setDate(6, Date.valueOf(admin.getFechaCreacion()));

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizarAdmin(Admin admin, String usuarioOriginal) {
        String sql = """
        UPDATE administrador SET
            nombre_administrador = ?,
            apellido_paterno_administrador = ?,
            apellido_materno_administrador = ?,
            usuario_administrador = ?,
            fecha_creacion_administrador = ?
        WHERE usuario_administrador = ?
    """;

        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, admin.getNombre());
            stmt.setString(2, admin.getApellidoPaterno());
            stmt.setString(3, admin.getApellidoMaterno());
            stmt.setString(4, admin.getUsuario());
            stmt.setDate(5, Date.valueOf(admin.getFechaCreacion()));
            stmt.setString(6, usuarioOriginal);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminarAdmin(String usuario) {
        String sql = "DELETE FROM administrador WHERE usuario_administrador = ?";
        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
