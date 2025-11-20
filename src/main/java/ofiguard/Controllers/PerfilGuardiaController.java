package ofiguard.Controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import ofiguard.database.Conexion;
import ofiguard.models.Guardia;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;

public class PerfilGuardiaController extends BarraNavegacionController {

    private Guardia guardia;

    @FXML private Label labelIdGuardiaPerfil;

    @FXML private Label lblNombre;
    @FXML private Label lblApellidoPaterno;
    @FXML private Label lblApellidoMaterno;
    @FXML private Label lblCurp;
    @FXML private Label lblRfc;
    @FXML private Label lblNss;
    @FXML private Label lblTelefono;
    @FXML private Label lblEdad;
    @FXML private Label lblDireccion;
    @FXML private Label lblFechaIngreso;
    @FXML private Label lblEstatus;
    @FXML private Label lblServicio;
    @FXML private Label fraccionamientoServicio;
    @FXML private Label municipioServicio;
    @FXML private Label ciudadServicio;

    @FXML private VBox contenedorReportes;

    @FXML private ImageView imgLogo;

    @FXML private ImageView imageView;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private ImageView imagenBoton;

    @FXML
    private Pane panelEstatus;

    @FXML
    private Circle circuloEstatus;



    @FXML
    public void initialize() {
        Platform.runLater(this::hacerImagenCircular);

        labelIdGuardiaPerfil.setVisible(false);

        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/GuardiasHome.fxml",
                    "OfiGuard - Gestión de Guardias"
            );
            System.out.println("Click regresar ");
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


    public void setGuardia(Guardia guardia) {
        this.guardia = guardia;
        hacerImagenCircular();
        labelIdGuardiaPerfil.setText("ID del guardia: " + guardia.getId());
        cargarDatosCompletos(guardia.getId());
        cargarReportes(guardia.getId());
        Platform.runLater(() -> scrollPane.setVvalue(0.0));
    }

    private void hacerImagenCircular() {
        imageView.imageProperty().addListener((obs, oldImage, newImage) -> {
            if (newImage != null) {
                double radius = Math.min(imageView.getFitWidth(), imageView.getFitHeight()) / 2;
                Circle clip = new Circle(radius, radius, radius);
                imageView.setClip(clip);
            }
        });
    }

    private void cargarDatosCompletos(int idGuardia) {
        String sql = """
    SELECT g.*, s.nombre_servicio, s.fraccionamiento_servicio, m.nombre_municipio, e.nombre_estado
    FROM guardia g
    LEFT JOIN servicio s ON g.servicio_id_servicio = s.id_servicio
    LEFT JOIN municipio m ON s.municipio_id_municipio = m.id_municipio
    LEFT JOIN estado e ON m.estado_id_estado = e.id_estado
    WHERE g.id_guardia = ?
""";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idGuardia);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                lblNombre.setText(rs.getString("nombre_guardia"));
                lblApellidoPaterno.setText(rs.getString("apellido_paterno_guardia"));
                lblApellidoMaterno.setText(rs.getString("apellido_materno_guardia"));
                lblCurp.setText(rs.getString("curp_guardia"));
                lblRfc.setText(rs.getString("rfc_guardia"));
                lblNss.setText(rs.getString("nss_guardia"));
                lblTelefono.setText(rs.getString("telefono_guardia"));
                lblEdad.setText(String.valueOf(rs.getInt("edad_guardia")));
                lblDireccion.setText(rs.getString("direccion_guardia"));
                lblFechaIngreso.setText(rs.getDate("fecha_ingreso_guardia").toString());
                lblEstatus.setText(rs.getString("estatus_guardia"));
                lblServicio.setText(rs.getString("nombre_servicio"));

                lblServicio.setText(rs.getString("nombre_servicio"));
                fraccionamientoServicio.setText(rs.getString("fraccionamiento_servicio"));
                municipioServicio.setText(rs.getString("nombre_municipio"));
                ciudadServicio.setText(rs.getString("nombre_estado"));


                String rutaImagen = rs.getString("imagen_guardia");
                if (rutaImagen != null && !rutaImagen.isEmpty()) {
                    Image image = new Image("file:" + rutaImagen);
                    imageView.setImage(image);
                }


                String estatus = rs.getString("estatus_guardia");

                if (estatus.equalsIgnoreCase("Activo")) {
                    panelEstatus.setStyle("-fx-background-color: #52C363; -fx-background-radius: 15;");
                    circuloEstatus.setFill(javafx.scene.paint.Color.web("#43f412"));
                    circuloEstatus.setStroke(javafx.scene.paint.Color.web("#43f412"));
                    panelEstatus.setPrefWidth(80);
                } else {
                    panelEstatus.setStyle("-fx-background-color: #EF5350; -fx-background-radius: 15;");
                    circuloEstatus.setFill(javafx.scene.paint.Color.web("#d32f2f"));
                    circuloEstatus.setStroke(javafx.scene.paint.Color.web("#d32f2f"));
                    panelEstatus.setPrefWidth(90);
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void cargarReportes(int idGuardia) {
        String sql = """
        SELECT r.fecha_incidente_reporte, f.descripcion_falta, f.categoria_falta_id_categoria
        FROM reporte r
        JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
        JOIN falta f ON rf.falta_id_falta = f.id_falta
        WHERE r.guardia_id_guardia = ?
        ORDER BY r.fecha_incidente_reporte DESC
    """;

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idGuardia);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                VBox tarjeta = new VBox();
                tarjeta.setStyle("-fx-background-color: #FAFAFA; -fx-border-color: #CCCCCC; -fx-border-radius: 5; -fx-background-radius: 5;");
                tarjeta.setPadding(new Insets(10));
                tarjeta.setSpacing(5);
                tarjeta.setPrefWidth(1000);

                Label fecha = new Label("📅 " + rs.getDate("fecha_incidente_reporte").toString());
                fecha.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");

                int categoria = rs.getInt("categoria_falta_id_categoria");
                String tipoTexto = switch (categoria) {
                    case 1 -> "Leve";
                    case 2 -> "Grave";
                    case 3 -> "Muy Grave";
                    default -> "Desconocido";
                };
                Label tipo = new Label("Tipo: " + tipoTexto);
                tipo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

                // Descripción de la falta
                Label descripcion = new Label(rs.getString("descripcion_falta"));
                descripcion.setWrapText(true);
                descripcion.setMaxWidth(900);

                String color = switch (categoria) {
                    case 1 -> "#BDBDBD";
                    case 2 -> "#FFD54F";
                    case 3 -> "#EF5350";
                    default -> "#E0E0E0";
                };
                Pane barraColor = new Pane();
                barraColor.setPrefWidth(10);
                barraColor.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");

                HBox contenedor = new HBox(barraColor, tarjeta);
                contenedor.setSpacing(10);
                contenedor.setPadding(new Insets(5));

                tarjeta.getChildren().addAll(fecha, tipo, descripcion);

                contenedorReportes.getChildren().add(contenedor);

            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @FXML
    private void cambiarEstatus() {
        String estatusActual = lblEstatus.getText();
        String nuevoEstatus = estatusActual.equalsIgnoreCase("Activo") ? "Inactivo" : "Activo";

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar cambio de estatus");
        alert.setHeaderText(null);
        alert.setContentText("¿Está seguro que desea " + (nuevoEstatus.equals("Activo") ? "activar" : "inactivar") + " este guardia?");

        alert.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                lblEstatus.setText(nuevoEstatus);

                if (nuevoEstatus.equalsIgnoreCase("Activo")) {
                    panelEstatus.setStyle("-fx-background-color: #52C363; -fx-background-radius: 15;");
                    circuloEstatus.setFill(javafx.scene.paint.Color.web("#43f412"));
                    circuloEstatus.setStroke(javafx.scene.paint.Color.web("#43f412"));
                    panelEstatus.setPrefWidth(80);
                } else {
                    panelEstatus.setStyle("-fx-background-color: #EF5350; -fx-background-radius: 15;");
                    circuloEstatus.setFill(javafx.scene.paint.Color.web("#d32f2f"));
                    circuloEstatus.setStroke(javafx.scene.paint.Color.web("#d32f2f"));
                    panelEstatus.setPrefWidth(90);
                }

                String sql = "UPDATE guardia SET estatus_guardia = ? WHERE id_guardia = ?";
                try (Connection conn = new Conexion().conectar();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setString(1, nuevoEstatus);
                    stmt.setInt(2, guardia.getId());

                    int filasActualizadas = stmt.executeUpdate();
                    if (filasActualizadas > 0) {
                        System.out.println("Estatus actualizado a " + nuevoEstatus + " en la base de datos.");
                        guardia.setEstatus(nuevoEstatus);
                    } else {
                        System.out.println("No se pudo actualizar el estatus.");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void agregarReporte(ActionEvent event) {
        if (lblEstatus.getText().equalsIgnoreCase("Inactivo")) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Guardia inactivo");
            alerta.setHeaderText(null);
            alerta.setContentText("No se puede agregar un reporte porque el guardia está inactivo.");
            alerta.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/AltaReporte.fxml"));
            Parent root = loader.load();

            AltaReporteController controller = loader.getController();

            controller.setIdGuardiaPreseleccionado(guardia.getId());

            controller.setAdmin(admin);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("OfiGuard - Alta de Reporte");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("No se pudo abrir la ventana de alta de reportes.");
        }
    }


    @FXML
    private void editarInformacion(ActionEvent event) {
        try {
            EditarGuardiaController controller = cargarPantalla(event,
                    "/ofiguard/views/EditarGuardia.fxml", "Editar Guardia");
            controller.setGuardiaActual(guardia);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("No se pudo abrir la ventana de edición.");
        }
    }
}
