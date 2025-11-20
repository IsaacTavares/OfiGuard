package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import ofiguard.Services.ImpInteReporte;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;
import ofiguard.models.Guardia;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class EditarReporteController extends BarraNavegacionController implements Initializable {

    @FXML private ComboBox<Guardia> cbGuardias;
    @FXML private DatePicker dpFecha;

    @FXML private VBox vbLeves;
    @FXML private VBox vbGraves;
    @FXML private VBox vbMuyGraves;

    @FXML private TextField tfObservacionesNueva;

    private final ImpInteReporte reporteService = new ImpInteReporte();

    private int idReporte;
    private int faltaSeleccionadaId = -1;

    private ToggleGroup tgLeves = new ToggleGroup();
    private ToggleGroup tgGraves = new ToggleGroup();
    private ToggleGroup tgMuyGraves = new ToggleGroup();

    @FXML
    private ImageView imagenBoton;
    @FXML private ImageView imgLogo;

    private final Map<RadioButton, Integer> radioToFaltaId = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        cargarGuardias();
        cargarFaltas();
        configurarListenersFaltas();

        dpFecha.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isAfter(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #DBDBDB;");
                }
            }
        });


        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/HomeReportes.fxml",
                    "OfiGuard - Gestión de Reportes"
            );
        });

        imgLogo.setCursor(Cursor.HAND);
        imgLogo.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/Home.fxml",
                    "OfiGuard - Home"
            );
        });
    }

    public void setDatosReporte(int idReporte, int idGuardia, LocalDate fecha, int idFalta, String observaciones) {
        this.idReporte = idReporte;
        seleccionarGuardiaPorId(idGuardia);
        cbGuardias.setDisable(true);
        dpFecha.setValue(fecha);
        seleccionarFaltaPorId(idFalta);
        tfObservacionesNueva.setText(observaciones);
    }

    private void cargarGuardias() {

        String sql = "SELECT id_guardia, nombre_guardia, apellido_paterno_guardia, apellido_materno_guardia " +
                "FROM guardia WHERE estatus_guardia = 'Activo' ORDER BY nombre_guardia";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            cbGuardias.getItems().clear();
            while (rs.next()) {
                Guardia g = new Guardia(
                        rs.getInt("id_guardia"),
                        rs.getString("nombre_guardia"),
                        rs.getString("apellido_paterno_guardia"),
                        rs.getString("apellido_materno_guardia")
                );
                cbGuardias.getItems().add(g);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error cargando guardias");
        }
    }

    private void cargarFaltas() {
        cargarFaltasPorCategoria(1, vbLeves, tgLeves);
        cargarFaltasPorCategoria(2, vbGraves, tgGraves);
        cargarFaltasPorCategoria(3, vbMuyGraves, tgMuyGraves);
    }

    private void cargarFaltasPorCategoria(int categoria, VBox contenedor, ToggleGroup grupo) {
        contenedor.getChildren().clear();
        String sql = "SELECT id_falta, descripcion_falta FROM falta WHERE categoria_falta_id_categoria = ? ORDER BY orden_falta";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idFalta = rs.getInt("id_falta");
                    String descripcion = rs.getString("descripcion_falta");
                    RadioButton rb = new RadioButton(descripcion);
                    rb.setToggleGroup(grupo);
                    radioToFaltaId.put(rb, idFalta);
                    contenedor.getChildren().add(rb);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error cargando faltas");
        }
    }

    private void configurarListenersFaltas() {
        tgLeves.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> actualizarFaltaSeleccionada(newToggle));
        tgGraves.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> actualizarFaltaSeleccionada(newToggle));
        tgMuyGraves.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> actualizarFaltaSeleccionada(newToggle));
    }

    private void actualizarFaltaSeleccionada(Toggle toggle) {
        if (toggle != null) {
            RadioButton rb = (RadioButton) toggle;
            faltaSeleccionadaId = radioToFaltaId.get(rb);
        }
    }

    private void seleccionarGuardiaPorId(int idGuardia) {
        for (Guardia g : cbGuardias.getItems()) {
            if (getIdGuardia(g) == idGuardia) {
                cbGuardias.getSelectionModel().select(g);
                break;
            }
        }
    }

    private void seleccionarFaltaPorId(int idFalta) {
        for (var entry : radioToFaltaId.entrySet()) {
            if (entry.getValue() == idFalta) {
                entry.getKey().setSelected(true);
                faltaSeleccionadaId = idFalta;
                break;
            }
        }
    }

    @FXML
    private void guardarCambios() {
        try {
            Guardia guardia = cbGuardias.getSelectionModel().getSelectedItem();
            LocalDate fecha = dpFecha.getValue();
            String observaciones = tfObservacionesNueva.getText();

            if (guardia == null) {
                mostrarAlerta("Error", "Debe seleccionar un guardia");
                return;
            }
            if (fecha == null) {
                mostrarAlerta("Error", "Debe seleccionar una fecha");
                return;
            }
            if (faltaSeleccionadaId == -1) {
                mostrarAlerta("Error", "Debe seleccionar una falta");
                return;
            }
            if (admin == null) {
                mostrarAlerta("Error", "No se ha definido el administrador actual");
                return;
            }

            boolean exito = reporteService.editarReporte(idReporte, guardia, admin, fecha, faltaSeleccionadaId, observaciones);
            if (exito) {
                mostrarAlerta("Éxito", "Reporte actualizado correctamente");
                regresarAGestionReportes();
            } else {
                mostrarAlerta("Error", "No se pudo actualizar el reporte");
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error inesperado: " + e.getMessage());
        }
    }


    @FXML
    private void cancelar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/HomeReportes.fxml"));
            Parent root = loader.load();

            ReporteController controller = loader.getController();
            controller.setAdmin(this.admin);

            Stage stage = new Stage();
            stage.setTitle("OfiGuard - Gestión de Reportes");
            stage.setScene(new Scene(root));
            stage.show();

            Stage actual = (Stage) dpFecha.getScene().getWindow();
            actual.close();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo regresar a Gestión de Reportes");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) dpFecha.getScene().getWindow();
        stage.close();
    }

    private int getIdGuardia(Guardia g) {
        try {
            return (int) Guardia.class.getMethod("getIdGuardia").invoke(g);
        } catch (Exception ignore) {
            try {
                return (int) Guardia.class.getMethod("getId").invoke(g);
            } catch (Exception e) {
                throw new RuntimeException("No encuentro getIdGuardia() ni getId() en Guardia");
            }
        }
    }

    @FXML
    private void editarReporte(ActionEvent event) {
        guardarCambios();
    }

    @FXML
    private void regresarAGestionReportes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/HomeReportes.fxml"));
            Parent root = loader.load();

            ReporteController controller = loader.getController();
            controller.setAdmin(this.admin);

            Stage stage = new Stage();
            stage.setTitle("OfiGuard - Gestión de Reportes");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

            Stage actual = (Stage) dpFecha.getScene().getWindow();
            actual.close();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo regresar a Gestión de Reportes");
        }
    }

}
