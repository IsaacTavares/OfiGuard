package ofiguard.Controllers;

import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import ofiguard.Services.ImpInteGuardia;
import ofiguard.models.Admin;
import ofiguard.models.Guardia;
import ofiguard.database.Conexion;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class GuardiaController extends BarraNavegacionController {

    private final ImpInteGuardia guardiaService = new ImpInteGuardia();

    @FXML private TableColumn<Guardia, Void> colAcciones;
    @FXML private TableView<Guardia> tablaGuardias;
    @FXML private TableColumn<Guardia, String> colNombre;
    @FXML private TableColumn<Guardia, String> colServicio;
    @FXML private TableColumn<Guardia, String> colEstatus;
    @FXML private TableColumn<Guardia, Integer> colReportes;
    @FXML private TableColumn<Guardia, LocalDate> colIngreso;
    @FXML private TextField campoBusqueda;

    @FXML private ImageView imagenBoton;

    private ObservableList<Guardia> listaGuardias = FXCollections.observableArrayList();
    private FilteredList<Guardia> filtroGuardias;


    @FXML private ComboBox<String> comboServicio;
    @FXML private ComboBox<String> comboEstatus;

    @FXML private ImageView imgLogo;




    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> c.getValue().nombreProperty());
        colServicio.setCellValueFactory(c -> c.getValue().servicioProperty());
        colEstatus.setCellValueFactory(c -> c.getValue().estatusProperty());
        colReportes.setCellValueFactory(c -> c.getValue().reportesProperty().asObject());
        colIngreso.setCellValueFactory(c -> c.getValue().ingresoProperty());

        cargarDatosDesdeBD();

        filtroGuardias = new FilteredList<>(listaGuardias, p -> true);
        tablaGuardias.setItems(filtroGuardias);

        agregarFiltroBusqueda();
        agregarBotonesAcciones();

        cargarServiciosCombo();
        cargarEstatusCombo();
        agregarFiltrosCombo();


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


    private void cargarDatosDesdeBD() {
        listaGuardias.clear();

        String sql = """
        SELECT 
            g.id_guardia,
            g.nombre_guardia, 
            g.apellido_paterno_guardia, 
            g.apellido_materno_guardia,
            g.estatus_guardia, 
            g.fecha_ingreso_guardia, 
            s.nombre_servicio,
            (SELECT COUNT(*) FROM reporte r WHERE r.guardia_id_guardia = g.id_guardia) as total_reportes
        FROM guardia g
        LEFT JOIN servicio s ON g.servicio_id_servicio = s.id_servicio;
        """;

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String nombreCompleto = rs.getString("nombre_guardia") + " " +
                        rs.getString("apellido_paterno_guardia") + " " +
                        rs.getString("apellido_materno_guardia");
                String servicio = rs.getString("nombre_servicio");
                String estatus = rs.getString("estatus_guardia");
                int reportes = rs.getInt("total_reportes");
                LocalDate ingreso = rs.getDate("fecha_ingreso_guardia").toLocalDate();
                int id = rs.getInt("id_guardia");

                listaGuardias.add(new Guardia(id, nombreCompleto, servicio, estatus, reportes, ingreso));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void agregarFiltroBusqueda() {
        campoBusqueda.textProperty().addListener((observable, oldValue, newValue) -> {
            filtroGuardias.setPredicate(guardia -> {
                if (newValue == null || newValue.isBlank()) return true;

                String texto = newValue.toLowerCase();

                return guardia.getNombre().toLowerCase().contains(texto) ||
                        guardia.getServicio().toLowerCase().contains(texto) ||
                        guardia.getEstatus().toLowerCase().contains(texto);
            });
        });
    }

    private void agregarBotonesAcciones() {
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnPerfil = new Button("Ver perfil");
            private final Button btnEditar = new Button("Editar");
            private final Button btnBaja = new Button("Baja");

            {
                btnPerfil.setOnAction(event -> {
                    Guardia guardia = getTableView().getItems().get(getIndex());
                    try {
                        PerfilGuardiaController controller = cargarPantalla(event,
                                "/ofiguard/views/PerfilGuardia.fxml", "Perfil Guardia");
                        controller.setGuardia(guardia);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });

                btnEditar.setOnAction(event -> {
                    Guardia guardia = getTableView().getItems().get(getIndex());
                    try {
                        EditarGuardiaController controller = cargarPantalla(event,
                                "/ofiguard/views/EditarGuardia.fxml", "Editar Guardia");
                        controller.setGuardiaActual(guardia);
                    } catch (IOException e) {
                        e.printStackTrace();
                        mostrarAlerta("No se pudo abrir la ventana de edición.");
                    }
                });



                btnBaja.setOnAction(event -> {
                    Guardia guardia = getTableView().getItems().get(getIndex());

                    if (guardia.getReportes() > 0) {
                        Alert alerta = new Alert(Alert.AlertType.WARNING);
                        alerta.setTitle("No se puede eliminar");
                        alerta.setHeaderText("El guardia tiene reportes asociados");
                        alerta.setContentText("No se puede eliminar al guardia '" + guardia.getNombre() + "' porque tiene " + guardia.getReportes() + " reporte(s).");
                        alerta.showAndWait();
                        return;
                    }

                    Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmacion.setTitle("Confirmar baja");
                    confirmacion.setHeaderText("¿Deseas dar de baja al guardia?");
                    confirmacion.setContentText("Guardia: " + guardia.getNombre());

                    ButtonType btnSi = new ButtonType("Sí");
                    ButtonType btnNo = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

                    confirmacion.getButtonTypes().setAll(btnSi, btnNo);

                    confirmacion.showAndWait().ifPresent(respuesta -> {
                        if (respuesta == btnSi) {
                            guardiaService.eliminarGuardia(guardia.getId());
                            listaGuardias.remove(guardia);
                        }
                    });
                });


                {
                    btnPerfil.getStyleClass().add("boton-perfil");
                    btnEditar.getStyleClass().add("boton-editar");
                    btnBaja.getStyleClass().add("boton-baja");
                }

            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox contenedor = new HBox(5, btnPerfil,btnEditar, btnBaja);
                    setGraphic(contenedor);
                }
            }
        });
    }

    public void abrirAltaGuardia(ActionEvent event) throws IOException {
        AltaGuardiaController controller = cargarPantalla(event,
                "/ofiguard/views/AltaGuardia.fxml",
                "OfiGuard - Alta de Guardias");
    }

    private void cargarServiciosCombo() {
        ObservableList<String> servicios = FXCollections.observableArrayList();
        servicios.add("Filtrar por servicio");

        String sql = "SELECT nombre_servicio FROM servicio WHERE estatus_servicio = 'Activo'";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                servicios.add(rs.getString("nombre_servicio"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        comboServicio.setItems(servicios);
        comboServicio.getSelectionModel().selectFirst(); // "Todos"
    }

    private void cargarEstatusCombo() {
        comboEstatus.setItems(FXCollections.observableArrayList("Filtrar por estatus", "Activo", "Inactivo"));
        comboEstatus.getSelectionModel().selectFirst();
    }


    private void agregarFiltrosCombo() {
        comboServicio.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        comboEstatus.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        campoBusqueda.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = campoBusqueda.getText().toLowerCase();
        String servicioFiltro = comboServicio.getValue();
        String estatusFiltro = comboEstatus.getValue();

        filtroGuardias.setPredicate(guardia -> {
            boolean coincideTexto = texto.isBlank() ||
                    guardia.getNombre().toLowerCase().contains(texto) ||
                    guardia.getServicio().toLowerCase().contains(texto) ||
                    guardia.getEstatus().toLowerCase().contains(texto);

            boolean coincideServicio = servicioFiltro.equals("Filtrar por servicio") ||
                    guardia.getServicio().equalsIgnoreCase(servicioFiltro);

            boolean coincideEstatus = estatusFiltro.equals("Filtrar por estatus") ||
                    guardia.getEstatus().equalsIgnoreCase(estatusFiltro);

            return coincideTexto && coincideServicio && coincideEstatus;
        });
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
