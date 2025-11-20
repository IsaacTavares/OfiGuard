package ofiguard.Services;

import ofiguard.Interfaces.InterfazLogin;
import ofiguard.models.Admin;
import ofiguard.utils.Seguridad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ImpInteLogin extends ConBD implements InterfazLogin {

    @Override
    public boolean autenticar(String usuario, String contraseña) {
        String sql = "SELECT contraseña_administrador FROM administrador WHERE usuario_administrador = ?";

        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String hash = rs.getString("contraseña_administrador");

                if (hash != null && !hash.isEmpty()) {
                    boolean verificado = Seguridad.verificar(contraseña, hash);
                    System.out.println("Resultado verificación para usuario " + usuario + ": " + verificado);
                    return verificado;
                } else {
                    System.out.println("Hash vacío o nulo para el usuario: " + usuario);
                }

            } else {
                System.out.println("No se encontró el usuario: " + usuario);
            }

        } catch (SQLException e) {
            System.out.println("Error al autenticar: " + e.getMessage());
        }

        return false;
    }

    @Override
    public Admin obtenerAdmin(String usuario) {
        String sql = "SELECT id_administrador, nombre_administrador, apellido_paterno_administrador, apellido_materno_administrador, usuario_administrador, contraseña_administrador, fecha_creacion_administrador FROM administrador WHERE usuario_administrador = ?";
        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id_administrador");
                String nombre = rs.getString("nombre_administrador");
                String apePat = rs.getString("apellido_paterno_administrador");
                String apeMat = rs.getString("apellido_materno_administrador");
                String user = rs.getString("usuario_administrador");
                String pass = rs.getString("contraseña_administrador");
                LocalDate fecha = rs.getDate("fecha_creacion_administrador").toLocalDate();

                return new Admin(id, nombre, apePat, apeMat, user, pass, fecha);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


}
