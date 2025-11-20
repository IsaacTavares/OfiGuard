package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import ofiguard.models.Admin;

import java.time.format.DateTimeFormatter;

public class ReporteCardController {

    @FXML private Label lblFecha;
    @FXML private Label lblFalta;
    @FXML private Label lblGravedad;
    @FXML private Label lblAdmin;

    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    public void setReporte(ModalReportesController.ReporteDTO reporte, Runnable onEditar, Runnable onEliminar) {
        lblFecha.setText(reporte.fecha().toString());
        lblFalta.setText(reporte.falta());
        lblGravedad.setText(reporte.gravedad());
        lblAdmin.setText(reporte.admin());

        btnEditar.setOnAction(e -> onEditar.run());
        btnEliminar.setOnAction(e -> onEliminar.run());
    }
}
