package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ModalReportesController extends BarraNavegacionController{

    @FXML private Label lblGuardia;
    @FXML private VBox contenedorReportes;

    private int idGuardia;
    private String nombreGuardia;

    public void init(int idGuardia, String nombreGuardia) {
        this.idGuardia = idGuardia;
        this.nombreGuardia = nombreGuardia;
        lblGuardia.setText(nombreGuardia);

        refrescar();
    }

    @Override
    public void setAdmin(Admin admin) {
        super.setAdmin(admin);
    }

    private void refrescar() {
        List<ReporteDTO> data = cargarDesdeDB();
        cargarReportes(data);
    }

    private List<ReporteDTO> cargarDesdeDB() {
        List<ReporteDTO> lista = new ArrayList<>();

        String sql = """
                SELECT r.id_reporte,
                       r.fecha_incidente_reporte,
                       f.descripcion_falta,
                       cf.id_categoria,
                       CONCAT(a.nombre_administrador, ' ', a.apellido_paterno_administrador) AS admin
                FROM reporte r
                JOIN reporte_falta rf ON rf.reporte_id_reporte = r.id_reporte
                JOIN falta f ON f.id_falta = rf.falta_id_falta
                JOIN categoria_falta cf ON cf.id_categoria = f.categoria_falta_id_categoria
                JOIN administrador a ON a.id_administrador = r.id_administrador
                WHERE r.guardia_id_guardia = ?
                ORDER BY r.fecha_incidente_reporte DESC
            """;

        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idGuardia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate fecha = rs.getDate("fecha_incidente_reporte").toLocalDate();
                    String gravedad = switch (rs.getInt("id_categoria")) {
                        case 1 -> "Leve";
                        case 2 -> "Grave";
                        case 3 -> "Muy grave";
                        default -> "—";
                    };

                    ReporteDTO dto = new ReporteDTO(
                            rs.getInt("id_reporte"),
                            fecha,
                            rs.getString("descripcion_falta"),
                            gravedad,
                            rs.getString("admin")
                    );
                    lista.add(dto);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    private void cargarReportes(List<ReporteDTO> reportes) {
        contenedorReportes.getChildren().clear();

        for (ReporteDTO r : reportes) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/ReporteCard.fxml"));
                HBox card = loader.load();

                ReporteCardController cardController = loader.getController();
                cardController.setReporte(
                        r,
                        () -> editarReporte(r),
                        () -> eliminarReporte(r)
                );

                contenedorReportes.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private void editarReporte(ReporteDTO r) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/EditarReporte.fxml"));
            Parent root = loader.load();

            EditarReporteController controller = loader.getController();
            controller.setAdmin(this.admin);

            int idFalta = obtenerIdFaltaDelReporte(r.idReporte());
            String observacion = obtenerObservacionDelReporte(r.idReporte());

            controller.setDatosReporte(
                    r.idReporte(),
                    idGuardia,
                    r.fecha(),
                    idFalta,
                    observacion
            );

            Stage modalStage = (Stage) lblGuardia.getScene().getWindow();
            Stage reporteStage = (Stage) modalStage.getOwner();

            if (ventanaPadre != null) {
                ventanaPadre.close();
            }
            modalStage.close();

            Stage editarStage = new Stage();
            editarStage.setTitle("OfiGuard - Editar Reporte");
            editarStage.setScene(new Scene(root));
            editarStage.setResizable(false);
            editarStage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
            System.out.println("No se pudo abrir la pantalla de edición");
        }
    }




    private void eliminarReporte(ReporteDTO r) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar reporte " + r.idReporte() + "?", ButtonType.OK, ButtonType.CANCEL);
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK) {
                try (Connection conn = new Conexion().conectar()) {
                    conn.setAutoCommit(false);
                    try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM reporte_falta WHERE reporte_id_reporte = ?");
                         PreparedStatement ps2 = conn.prepareStatement("DELETE FROM reporte WHERE id_reporte = ?")) {
                        ps1.setInt(1, r.idReporte());
                        ps1.executeUpdate();
                        ps2.setInt(1, r.idReporte());
                        ps2.executeUpdate();
                        conn.commit();
                        refrescar();
                    } catch (SQLException ex) {
                        conn.rollback();
                        ex.printStackTrace();
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }



    private int obtenerIdGuardiaDelReporte(int idReporte) {
        String sql = "SELECT guardia_id_guardia FROM reporte WHERE id_reporte = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReporte);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("guardia_id_guardia");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private int obtenerIdFaltaDelReporte(int idReporte) {
        String sql = "SELECT falta_id_falta FROM reporte_falta WHERE reporte_id_reporte = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReporte);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("falta_id_falta");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private String obtenerObservacionDelReporte(int idReporte) {
        String sql = "SELECT observacion_reporte FROM reporte WHERE id_reporte = ?";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReporte);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("observacion_reporte");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }


    @FXML
    private void cerrar() {
        Stage stage = (Stage) lblGuardia.getScene().getWindow();
        stage.close();
    }

    public record ReporteDTO(
            int idReporte,
            LocalDate fecha,
            String falta,
            String gravedad,
            String admin
    ) { }



    private Stage ventanaPadre;

    public void setVentanaPadre(Stage ventanaPadre) {
        this.ventanaPadre = ventanaPadre;
    }

}
