package ofiguard.Controllers;


import javafx.collections.ObservableList;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ofiguard.Services.ImpInteServicio;
import ofiguard.models.Admin;
import ofiguard.models.Servicio;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class ServicioController extends BarraNavegacionController {

    @FXML private Label nombreAdmin;
    @FXML private GridPane gridServicios;
    @FXML private TextField campoBusqueda;
    @FXML private ComboBox<String> comboBoxEstatusServicio;

    @FXML private Label panelTotalServicios;
    @FXML private Label panelServiciosActivos;
    @FXML private Label panelGuardiasAsignados;
    @FXML private Label panelGuardiasSinAsignar;

    @FXML private ImageView imagenBoton;
    @FXML private ImageView imgLogo;



    private final ImpInteServicio servicioService = new ImpInteServicio();

    private ObservableList<Servicio> listaServicios = FXCollections.observableArrayList();
    private FilteredList<Servicio> filtroServicios;



    @FXML
    public void initialize() {
        cargarServicios();

        filtroServicios = new FilteredList<>(listaServicios, s -> true);

        comboBoxEstatusServicio.setItems(FXCollections.observableArrayList("Filtrar por estatus", "Activo", "Inactivo"));
        comboBoxEstatusServicio.setValue("Filtrar por estatus");

        campoBusqueda.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        comboBoxEstatusServicio.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        renderServicios(listaServicios);


        actualizarKPIs();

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


    private void actualizarKPIs() {
        panelTotalServicios.setText(String.valueOf(servicioService.contarServicios()));
        panelServiciosActivos.setText(String.valueOf(servicioService.contarServiciosActivos()));
        panelGuardiasAsignados.setText(String.valueOf(servicioService.contarGuardiasAsignados()));
        panelGuardiasSinAsignar.setText(String.valueOf(servicioService.contarGuardiasSinAsignar()));
    }

    private void cargarServicios() {
        listaServicios.clear();
        gridServicios.getChildren().clear();

        List<Servicio> servicios = servicioService.obtenerServicios();

        listaServicios.addAll(servicios);

        renderServicios(listaServicios);
    }



    public void irNuevoServicio(ActionEvent event) throws IOException {
        AltaServicioController controller = cargarPantalla(
                event,
                "/ofiguard/views/AltaServicio.fxml",
                "OfiGuard - Alta de Servicios"
        );
    }



    public void editarServicio(Servicio servicio) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/EditarServicio.fxml"));
            Parent root = loader.load();

            EditarServicioController controller = loader.getController();
            controller.setServicio(servicio);
            if (controller instanceof BarraNavegacionController b) {
                b.setAdmin(this.admin);
            }

            Stage stage = (Stage) gridServicios.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void eliminarServicio(Servicio servicio) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar el servicio \"" + servicio.getNombre() + "\"?");
        ButtonType btnEliminar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(btnEliminar, btnCancelar);

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == btnEliminar) {

                boolean tieneGuardias = servicioService.tieneGuardiasAsignados(servicio.getId());
                if (tieneGuardias) {
                    Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
                    alerta.setTitle("Servicio con guardias");
                    alerta.setHeaderText("No se puede eliminar porque tiene guardias asignados.");
                    alerta.setContentText("¿Deseas marcarlo como Inactivo en su lugar?");
                    ButtonType btnInactivar = new ButtonType("Inactivar");
                    ButtonType btnCerrar = new ButtonType("Cerrar", ButtonBar.ButtonData.CANCEL_CLOSE);
                    alerta.getButtonTypes().setAll(btnInactivar, btnCerrar);

                    alerta.showAndWait().ifPresent(r -> {
                        if (r == btnInactivar) {
                            boolean ok = servicioService.cambiarEstatusServicio(servicio.getId(), "Inactivo");
                            if (ok) {
                                mostrarInfo("Servicio inactivado correctamente.");
                                cargarServicios();
                                actualizarKPIs();
                            } else {
                                mostrarError("No se pudo inactivar el servicio.");
                            }
                        }
                    });
                    return;
                }

                boolean exito = servicioService.eliminarServicio(servicio.getId());
                if (exito) {
                    mostrarInfo("Servicio eliminado correctamente.");
                    actualizarKPIs();
                    cargarServicios();
                } else {
                    mostrarError("Error al eliminar el servicio.");
                }
            }
        });
    }



    private void mostrarInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }



    public ImpInteServicio getServicioService() {
        return servicioService;
    }

    public void recargarServicios() {
        cargarServicios();
        actualizarKPIs();
    }

    private void renderServicios(Iterable<Servicio> servicios) {
        gridServicios.getChildren().clear();

        int column = 0;
        int row = 0;

        for (Servicio servicio : servicios) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/ServicioCard.fxml"));
                VBox card = loader.load();

                ServicioCardController controller = loader.getController();
                controller.setData(servicio, this);

                gridServicios.add(card, column, row);
                GridPane.setMargin(card, new Insets(10));

                column++;
                if (column == 3) {
                    column = 0;
                    row++;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void refrescarManteniendoFiltro() {
        cargarServicios();
        renderServicios(filtroServicios);
    }



    private void aplicarFiltros() {
        String q = campoBusqueda.getText() == null ? "" : campoBusqueda.getText().toLowerCase(Locale.ROOT).trim();
        String estatusSeleccionado = comboBoxEstatusServicio.getValue();

        filtroServicios.setPredicate(s -> {
            boolean matchNombre = q.isBlank() || (s.getNombre() != null && s.getNombre().toLowerCase(Locale.ROOT).contains(q));

            boolean matchEstatus = "Filtrar por estatus".equals(estatusSeleccionado) || (s.getEstatus() != null && s.getEstatus().equalsIgnoreCase(estatusSeleccionado));

            return matchNombre && matchEstatus;
        });

        renderServicios(filtroServicios);
    }


    public void pruebas(){
        System.out.println("Click Boton");
    }

}
