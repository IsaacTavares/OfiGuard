package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import ofiguard.models.Servicio;

public class ServicioCardController {

    @FXML private Label lblNombre;
    @FXML private Label lblUbicacion;
    @FXML private Label lblTelefono;
    @FXML private Label lblResponsable;
    @FXML private Label lblGuardias;
    @FXML private Button btnEstatus;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    private Servicio servicio;
    private ServicioController parentController;


    public void setData(Servicio servicio, ServicioController parentController) {
        this.servicio = servicio;
        this.parentController = parentController;

        lblNombre.setText(servicio.getNombre());
        lblUbicacion.setText("Ubicación: " + nvl(servicio.getDireccion()));
        lblTelefono.setText("Teléfono: " + nvl(servicio.getTelefono()));
        lblResponsable.setText("Responsable: " + nvl(servicio.getResponsable()));
        lblGuardias.setText("" + servicio.getNumGuardiasAsignados());

        btnEstatus.setText(servicio.getEstatus());
        btnEstatus.setStyle(servicio.getEstatus().equalsIgnoreCase("Activo")
                ? "-fx-background-color: #4CAF50; -fx-text-fill: white;"
                : "-fx-background-color: #F44336; -fx-text-fill: white;");
    }


    private String nvl(String s) { return s == null ? "" : s; }

    @FXML
    private void editar() {
        if (parentController != null) {
            parentController.editarServicio(servicio);
        }
    }

    @FXML
    private void eliminar() {
        if (parentController != null) {
            parentController.eliminarServicio(servicio);
        }
    }


    @FXML
    private void toggleEstatus() {
        if (parentController == null) return;

        String actual = servicio.getEstatus();
        String nuevo = actual.equalsIgnoreCase("Activo") ? "Inactivo" : "Activo";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar cambio de estatus");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Cambiar estatus de \"" + servicio.getNombre() + "\" a " + nuevo + "?");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                boolean ok = parentController.getServicioService()
                        .toggleEstatusServicio(servicio.getId(), actual);

                if (ok) {
                    parentController.recargarServicios();
                } else {
                    Alert error = new Alert(Alert.AlertType.ERROR,
                            "No se pudo cambiar el estatus.", ButtonType.OK);
                    error.showAndWait();
                }
            }
        });
    }
}
