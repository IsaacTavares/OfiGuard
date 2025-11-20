package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HomeController extends BarraNavegacionController {


    @FXML private Label lblGuardiasActivas, lblReportesRegistrados, lblServiciosRegistrados, lblAlertasActivas;



    @FXML
    private Label nombreAdmin;

    private Admin admin;


    @FXML
    private void initialize() {
        actualizarContadores();
    }

    @Override
    public void setAdmin(Admin admin) {
        super.setAdmin(admin);
    }



    private void actualizarContadores() {
        try (Connection conn = new Conexion().conectar()) {
            lblGuardiasActivas.setText(String.valueOf(
                    count(conn, "SELECT COUNT(*) FROM guardia WHERE UPPER(estatus_guardia) = 'ACTIVO'")
            ));
            lblReportesRegistrados.setText(String.valueOf(
                    count(conn, "SELECT COUNT(*) FROM reporte")
            ));
            lblServiciosRegistrados.setText(String.valueOf(
                    count(conn, "SELECT COUNT(*) FROM servicio")
            ));
            lblAlertasActivas.setText(String.valueOf(
                    count(conn, "SELECT COUNT(*) FROM alerta_falta")
            ));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int count(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
