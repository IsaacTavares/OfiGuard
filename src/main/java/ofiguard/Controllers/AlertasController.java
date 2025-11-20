package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ofiguard.Services.AlertaService;
import ofiguard.models.Alerta;

import java.util.List;

public class AlertasController {

    @FXML private VBox contenedorAlertas;

    @FXML
    public void initialize() {
        cargarAlertas();
    }

    private void cargarAlertas() {
        contenedorAlertas.getChildren().clear();

        List<Alerta> alertas = AlertaService.obtenerAlertas();
        for (Alerta alerta : alertas) {
            contenedorAlertas.getChildren().add(crearTarjetaAlerta(alerta));
        }
    }

    private AnchorPane crearTarjetaAlerta(Alerta alerta) {
        AnchorPane tarjeta = new AnchorPane();
        tarjeta.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: #ddd;");
        tarjeta.setPrefHeight(100);
        tarjeta.setPrefWidth(450);

        Label lblGuardia = new Label("Guardia: " + alerta.getNombreGuardia());
        lblGuardia.setLayoutX(15);
        lblGuardia.setLayoutY(10);
        lblGuardia.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label lblTipo = new Label("Gravedad: " + alerta.getTipoAlerta());
        lblTipo.setLayoutX(15);
        lblTipo.setLayoutY(35);
        lblTipo.setStyle("-fx-text-fill: #444;");

        Label lblDescripcion = new Label("Descripción: " + alerta.getDescripcion());
        lblDescripcion.setLayoutX(15);
        lblDescripcion.setLayoutY(60);
        lblDescripcion.setStyle("-fx-text-fill: #666;");

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand");
        btnEliminar.setLayoutX(500);
        btnEliminar.setLayoutY(65);

        btnEliminar.setOnAction(e -> eliminarAlerta(alerta));

        tarjeta.getChildren().addAll(lblGuardia, lblTipo, lblDescripcion, btnEliminar);

        return tarjeta;
    }

    private void eliminarAlerta(Alerta alerta) {
        boolean exito = AlertaService.eliminarAlerta(alerta.getIdAlerta());
        if (exito) {
            cargarAlertas();
        } else {
            System.err.println("No se pudo eliminar la alerta.");
        }
    }

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) contenedorAlertas.getScene().getWindow();
        stage.close();
    }
}
