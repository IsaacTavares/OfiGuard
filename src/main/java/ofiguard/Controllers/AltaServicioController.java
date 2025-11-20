package ofiguard.Controllers;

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
import javafx.stage.Stage;
import ofiguard.Services.ImpInteServicio;
import ofiguard.models.Estado;
import ofiguard.models.Municipio;
import ofiguard.models.Servicio;
import ofiguard.models.Admin;
import ofiguard.utils.Sesion;

import java.io.IOException;
import java.util.List;

public class AltaServicioController extends BarraNavegacionController {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtResponsable;

    @FXML
    private TextField txtUbicacion;

    @FXML
    private TextField txtFraccionamiento;

    @FXML
    private TextField txtCoPostal;

    @FXML
    private TextField txtEstado;

    @FXML
    private ImageView imagenBoton;

    @FXML private ComboBox<String> comboEstatus;

    private ImpInteServicio servicioService = new ImpInteServicio();

    private List<Integer> listaIdsMunicipios;


    @FXML private ComboBox<Estado> comboEstados;
    @FXML private ComboBox<Municipio> comboMunicipios;

    @FXML private ImageView imgLogo;

    @FXML
    public void initialize() {
        List<Estado> estados = servicioService.obtenerEstados();
        comboEstados.setItems(FXCollections.observableArrayList(estados));

        comboEstatus.setItems(FXCollections.observableArrayList("Activo", "Inactivo"));
        comboEstatus.getSelectionModel().selectFirst();

        comboEstados.getSelectionModel().selectedItemProperty().addListener((obs, oldEstado, newEstado) -> {
            if (newEstado != null) {
                List<Municipio> municipios = servicioService.obtenerMunicipiosPorEstado(newEstado.getId());
                comboMunicipios.setItems(FXCollections.observableArrayList(municipios));
                if (!municipios.isEmpty()) {
                    comboMunicipios.getSelectionModel().selectFirst();
                }
            } else {
                comboMunicipios.getItems().clear();
            }
        });

        comboMunicipios.setDisable(true);

        comboEstados.getSelectionModel().selectedItemProperty().addListener((obs, oldEstado, newEstado) -> {
            if (newEstado != null) {
                List<Municipio> municipios = servicioService.obtenerMunicipiosPorEstado(newEstado.getId());
                comboMunicipios.setItems(FXCollections.observableArrayList(municipios));
                comboMunicipios.setDisable(false);
                if (!municipios.isEmpty()) {
                    comboMunicipios.getSelectionModel().selectFirst();
                }
            } else {
                comboMunicipios.getItems().clear();
                comboMunicipios.setDisable(true);
            }
        });


        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/ServiciosHome.fxml",
                    "OfiGuard - Gestión de Servicios"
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

    @FXML
    private void GuardarServicio() {
        String nombre = txtNombre.getText().trim();
        String ubicacion = txtUbicacion.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String responsable = txtResponsable.getText().trim();
        String estatus = comboEstatus.getValue();

        Estado estadoSeleccionado = comboEstados.getValue();
        Municipio municipioSeleccionado = comboMunicipios.getValue();



        Admin adminLogueado = Sesion.getAdminActual();
        int idAdmin = adminLogueado != null ? adminLogueado.getId() : 0;

        Servicio nuevoServicio = new Servicio(
                0, nombre, ubicacion, telefono, responsable, estatus, 0,
                txtFraccionamiento.getText().trim(),
                txtCoPostal.getText().trim(),
                0
        );


        if (nombre.isEmpty() || ubicacion.isEmpty() || telefono.isEmpty() || responsable.isEmpty() || estatus == null || estadoSeleccionado == null || municipioSeleccionado == null) {
            mostrarAlerta("Llene todos los campos obligatorios.");
            return;
        }


        if (!telefono.matches("\\d{10}")) {
            mostrarAlerta("El teléfono debe contener exactamente 10 dígitos numéricos.");
            return;
        }

        String codigoPostal = txtCoPostal.getText().trim();

        if (!codigoPostal.matches("\\d{5}")) {
            mostrarAlerta("El Código Postal debe contener exactamente 5 dígitos numéricos.");
            return;
        }

        boolean exito = servicioService.guardarServicio(nuevoServicio, municipioSeleccionado.getId(), idAdmin);

        if (exito) {
            mostrarAlerta("Servicio dado de alta correctamente.");
            limpiarFormulario();

            irAGestionServicio();
        } else {
            mostrarAlerta("Error al dar de alta el servicio.");
        }
    }

    private void limpiarFormulario() {
        txtNombre.clear();
        txtUbicacion.clear();
        txtTelefono.clear();
        txtResponsable.clear();
        comboEstatus.getSelectionModel().selectFirst();
        comboEstados.getSelectionModel().clearSelection();
        comboMunicipios.getItems().clear();
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }



    private void irAGestionServicio() {
        cambiarPantallaConAdmin(
                txtNombre,
                "/ofiguard/views/ServiciosHome.fxml",
                "OfiGuard - Gestión de Servicios"
        );
    }

}
