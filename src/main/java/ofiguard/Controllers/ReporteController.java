package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;

import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class ReporteController extends BarraNavegacionController {

    @FXML private FlowPane cardsPane;
    @FXML private TextField campoBusqueda;


    @FXML private AnchorPane rootPane;

    @FXML private ScrollPane scrollRoot;

    private final List<GuardiaResumen> data = new ArrayList<>();


    @FXML private ImageView imagenBoton;
    @FXML private ImageView imgLogo;


    @FXML
    public void initialize() {
        cardsPane.setAlignment(Pos.TOP_CENTER);

        cargarTarjetas();
        configurarBusqueda();

        String css = Objects.requireNonNull(
                getClass().getResource("/ofiguard/css/reporte.css")
        ).toExternalForm();
        scrollRoot.getStylesheets().add(css);

        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/Home.fxml",
                    "OfiGuard - Home"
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

    @Override
    public void setAdmin(Admin admin) {
        super.setAdmin(admin);
    }

    private void cargarTarjetas() {
        data.clear();
        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement("""
                 SELECT g.id_guardia,
                        CONCAT(g.nombre_guardia, ' ', g.apellido_paterno_guardia, ' ', g.apellido_materno_guardia) AS nombre,
                        COUNT(r.id_reporte) AS total_reportes
                 FROM guardia g
                 LEFT JOIN reporte r ON r.guardia_id_guardia = g.id_guardia
                 WHERE g.estatus_guardia = 'Activo'
                 GROUP BY g.id_guardia, nombre
             """);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                data.add(new GuardiaResumen(
                        rs.getInt("id_guardia"),
                        rs.getString("nombre"),
                        rs.getInt("total_reportes")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error cargando guardias", e.getMessage());
        }

        data.sort(Comparator.comparingInt(GuardiaResumen::getTotalReportes).reversed());

        render(data);
    }

    private void render(List<GuardiaResumen> list) {
        cardsPane.getChildren().clear();
        for (GuardiaResumen g : list) {
            cardsPane.getChildren().add(crearCard(g));
        }
    }

    private Region crearCard(GuardiaResumen g) {
        Label nombre = new Label(g.getNombreGuardia());
        nombre.getStyleClass().add("guardia-nombre");

        Label total = new Label("Reportes: " + g.getTotalReportes());
        total.getStyleClass().add("guardia-total");

        Button ver = new Button("Ver reportes");
        ver.getStyleClass().add("btn-ver");
        ver.setOnAction(e -> abrirModalReportes(g.getIdGuardia(), g.getNombreGuardia()));

        Button alta = new Button("Alta reporte");
        alta.getStyleClass().add("btn-alta");
        alta.setOnAction(e -> abrirAltaReporte(g.getIdGuardia()));

        HBox botones = new HBox(6, ver, alta);
        botones.setPrefWidth(280);
        HBox.setHgrow(ver, Priority.ALWAYS);
        HBox.setHgrow(alta, Priority.ALWAYS);
        ver.setMaxWidth(Double.MAX_VALUE);
        alta.setMaxWidth(Double.MAX_VALUE);

        VBox card = new VBox(8, nombre, total, botones);
        card.getStyleClass().add("guardia-card");
        card.setPrefWidth(300);
        card.setPrefHeight(160);

        FlowPane.setMargin(card, new Insets(5, 15, 5, 15));

        return card;
    }

    private void configurarBusqueda() {
        campoBusqueda.textProperty().addListener((obs, old, val) -> {
            String q = val == null ? "" : val.toLowerCase();
            List<GuardiaResumen> filtrados = data.stream()
                    .filter(g -> g.getNombreGuardia().toLowerCase().contains(q))
                    .sorted(Comparator.comparingInt(GuardiaResumen::getTotalReportes).reversed())
                    .collect(Collectors.toList());
            render(filtrados);
        });
    }

    private void abrirAltaReporte(int idGuardia) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/AltaReporte.fxml"));
            Parent root = loader.load();

            AltaReporteController c = loader.getController();
            if (c instanceof BarraNavegacionController b) {
                b.setAdmin(this.admin);
            }
            c.setIdGuardiaPreseleccionado(idGuardia);

            Stage stage = (Stage) cardsPane.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("OfiGuard - Alta de Reportes");
            stage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
            mostrarError("No se pudo abrir AltaReporte", ex.getMessage());
        }
    }



    private void abrirModalReportes(int idGuardia, String nombreGuardia) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/ModalReportes.fxml"));
            Parent root = loader.load();

            ModalReportesController c = loader.getController();
            c.setAdmin(this.admin);
            c.setVentanaPadre((Stage) cardsPane.getScene().getWindow());
            c.init(idGuardia, nombreGuardia);

            Stage modal = new Stage();
            modal.setTitle("Reportes del Guardia");
            modal.setResizable(false);
            modal.setScene(new Scene(root, 600, 500));
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.showAndWait();

            cargarTarjetas();
        } catch (IOException ex) {
            ex.printStackTrace();
            mostrarError("No se pudo abrir reportes del guardia", ex.getMessage());
        }
    }



    @FXML
    private void abrirAltaReporteGeneral() {
        abrirAltaReporte(-1);
    }

    private void mostrarError(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static class GuardiaResumen {
        private final int idGuardia;
        private final String nombreGuardia;
        private final int totalReportes;

        public GuardiaResumen(int idGuardia, String nombreGuardia, int totalReportes) {
            this.idGuardia = idGuardia;
            this.nombreGuardia = nombreGuardia;
            this.totalReportes = totalReportes;
        }

        public int getIdGuardia() { return idGuardia; }
        public String getNombreGuardia() { return nombreGuardia; }
        public int getTotalReportes() { return totalReportes; }
    }
}
