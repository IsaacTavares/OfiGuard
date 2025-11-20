package ofiguard.Controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ofiguard.Interfaces.GestionReporte;
import ofiguard.Services.ImpInteReporte;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;
import ofiguard.models.Guardia;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class AltaReporteController extends BarraNavegacionController {

    @FXML
    private ComboBox<Guardia> cbGuardias;
    @FXML
    private DatePicker dpFecha;

    @FXML
    private VBox vbLeves;
    @FXML
    private VBox vbGraves;
    @FXML
    private VBox vbMuyGraves;

    private final ToggleGroup grupoFaltas = new ToggleGroup();

    private Admin adminLogeado;

    private Integer idGuardiaPreseleccionado;

    @FXML
    private ComboBox<String> cbTipoNuevoReporte;
    @FXML
    private TextField tfDescripcionNueva;
    @FXML
    private TextField tfObservacionesNueva;

    @FXML
    private ImageView imagenBoton;
    @FXML private ImageView imgLogo;

    private GestionReporte gestionReporte = new ImpInteReporte();

    @FXML
    public void initialize() {
        cargarGuardias();
        cargarFaltas();
        dpFecha.setValue(LocalDate.now());

        cbTipoNuevoReporte.setItems(FXCollections.observableArrayList("Leve", "Grave", "Muy grave"));

        Platform.runLater(() -> {
            if (idGuardiaPreseleccionado != null) {
                seleccionarGuardiaPorId(idGuardiaPreseleccionado);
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


    }

    @Override
    public void setAdmin(Admin admin) {
        super.setAdmin(admin);
        this.adminLogeado = admin;
    }


    public void setIdGuardiaPreseleccionado(int id) {
        this.idGuardiaPreseleccionado = id;
    }

    public void seleccionarGuardiaPorId(int idGuardia) {
        if (cbGuardias == null) return;
        cbGuardias.getItems().stream()
                .filter(g -> {
                    try {
                        return g.getIdGuardia() == idGuardia;
                    } catch (Throwable t) {
                        return g.getId() == idGuardia;
                    }
                })
                .findFirst()
                .ifPresent(cbGuardias::setValue);
    }

    private void cargarGuardias() {
        ObservableList<Guardia> guardias = FXCollections.observableArrayList();
        String sql = """
                SELECT id_guardia, nombre_guardia, apellido_paterno_guardia, apellido_materno_guardia
                FROM guardia
                WHERE estatus_guardia = 'Activo'
                ORDER BY nombre_guardia
            """;

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Guardia g = new Guardia(
                        rs.getInt("id_guardia"),
                        rs.getString("nombre_guardia") + " " +
                                rs.getString("apellido_paterno_guardia") + " " +
                                rs.getString("apellido_materno_guardia"),
                        "", "Activo", 0, LocalDate.now()
                );
                guardias.add(g);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        cbGuardias.setItems(guardias);
    }

    private void cargarFaltas() {
        vbLeves.getChildren().clear();
        vbGraves.getChildren().clear();
        vbMuyGraves.getChildren().clear();

        String sql = """
            SELECT id_falta, descripcion_falta, categoria_falta_id_categoria
            FROM falta
            ORDER BY categoria_falta_id_categoria, orden_falta
        """;

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int idFalta = rs.getInt("id_falta");
                String descripcion = rs.getString("descripcion_falta");
                int categoria = rs.getInt("categoria_falta_id_categoria");

                RadioButton rb = new RadioButton(descripcion);
                rb.setUserData(idFalta);
                rb.setToggleGroup(grupoFaltas);

                switch (categoria) {
                    case 1 -> vbLeves.getChildren().add(rb);
                    case 2 -> vbGraves.getChildren().add(rb);
                    case 3 -> vbMuyGraves.getChildren().add(rb);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void guardarReporte() {
        Guardia guardia = cbGuardias.getValue();
        LocalDate fecha = dpFecha.getValue();
        Toggle seleccionado = grupoFaltas.getSelectedToggle();
        String nuevaDescripcion = tfDescripcionNueva.getText().trim();
        String observacion = tfObservacionesNueva.getText().trim();

        if (guardia == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Debe seleccionar un guardia.");
            return;
        }
        if (fecha == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Debe seleccionar una fecha válida.");
            return;
        }
        if (observacion.isEmpty()) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Debe ingresar una observación.");
            return;
        }
        if (adminLogeado == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo determinar el administrador logueado.");
            return;
        }

        Integer idFaltaSeleccionada = null;

        try {
            if (seleccionado != null && nuevaDescripcion.isEmpty()) {
                idFaltaSeleccionada = (int) seleccionado.getUserData();
            }
            else if (seleccionado == null && !nuevaDescripcion.isEmpty()) {
                int categoria = switch (cbTipoNuevoReporte.getValue()) {
                    case "Leve" -> 1;
                    case "Grave" -> 2;
                    case "Muy grave" -> 3;
                    default -> 1;
                };

                idFaltaSeleccionada = gestionReporte.crearNuevaFalta(
                        nuevaDescripcion,
                        categoria,
                        observacion
                );

                if (idFaltaSeleccionada == null || idFaltaSeleccionada <= 0) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo crear la nueva falta.");
                    return;
                }
            }
            else {
                mostrarAlerta(Alert.AlertType.ERROR,
                        "Error",
                        "Debe seleccionar una falta predefinida o escribir una nueva, pero no ambas.");
                return;
            }

            boolean exito = gestionReporte.guardarReporte(
                    guardia,
                    adminLogeado,
                    fecha,
                    idFaltaSeleccionada,
                    observacion
            );
            if (exito) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Reporte guardado correctamente.");
                regresarAHomeReportes();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al guardar el reporte.");
        }
    }

    private int safeGetIdAdmin(Admin a) {
        try {
            return (int) Admin.class.getMethod("getIdAdministrador").invoke(a);
        } catch (Exception ignore) {
            try {
                return (int) Admin.class.getMethod("getId").invoke(a);
            } catch (Exception e) {
                throw new RuntimeException("No encuentro getIdAdministrador() ni getId() en Admin");
            }
        }
    }

    @FXML
    private void cancelar() {
        regresarAHomeReportes();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) cbGuardias.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType type, String titulo, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }


    private void regresarAHomeReportes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/HomeReportes.fxml"));
            Parent root = loader.load();

            ReporteController rc = loader.getController();
            rc.setAdmin(adminLogeado);

            Stage stage = (Stage) cbGuardias.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("OfiGuard - Reportes");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();

            cerrarVentana();
        }
    }

}


