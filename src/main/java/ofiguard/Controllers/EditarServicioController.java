package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import ofiguard.Services.ImpInteServicio;
import ofiguard.models.Estado;
import ofiguard.models.Municipio;
import ofiguard.models.Servicio;

import java.io.IOException;
import java.util.List;

public class EditarServicioController extends BarraNavegacionController {


    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtResponsable;
    @FXML private TextField txtUbicacion;
    @FXML private ComboBox<String> comboEstatus;
    @FXML private ComboBox<Estado> comboEstados;
    @FXML private ComboBox<Municipio> comboMunicipios;

    @FXML private TextField txtFraccionamiento;
    @FXML private TextField txtCoPostal;

    @FXML
    private ImageView imagenBoton;

    @FXML private ImageView imgLogo;

    private Servicio servicio;
    private final ImpInteServicio servicioService = new ImpInteServicio();


    @FXML
    public void initialize() {
        comboEstatus.getItems().addAll("Activo", "Inactivo");

        List<Estado> estados = servicioService.obtenerEstados();
        comboEstados.getItems().addAll(estados);

        comboEstados.getSelectionModel().selectedItemProperty().addListener((obs, oldE, newE) -> {
            if (newE != null) {
                comboMunicipios.getItems().setAll(
                        servicioService.obtenerMunicipiosPorEstado(newE.getId()));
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


    public void setServicio(Servicio servicio) {
        this.servicio = servicio;

        txtNombre.setText(servicio.getNombre());
        txtUbicacion.setText(servicio.getDireccion());
        txtTelefono.setText(servicio.getTelefono());
        txtResponsable.setText(servicio.getResponsable());
        comboEstatus.setValue(servicio.getEstatus());

        txtFraccionamiento.setText(servicio.getFraccionamiento());
        txtCoPostal.setText(servicio.getCodigoPostal());

        Integer idMunicipio = null;
        if (servicio.getIdMunicipio() > 0) {
            idMunicipio = servicio.getIdMunicipio();
        } else {
            idMunicipio = servicioService.obtenerMunicipioIdPorServicio(servicio.getId());
        }

        if (idMunicipio == null) {
            mostrarAlerta("No se pudo recuperar el municipio del servicio.");
            return;
        }

        Estado estado = servicioService.obtenerEstadoPorMunicipio(idMunicipio);
        if (estado == null) {
            mostrarAlerta("No se pudo recuperar el estado del municipio seleccionado.");
            return;
        }

        comboEstados.getSelectionModel().clearSelection();
        for (Estado e : comboEstados.getItems()) {
            if (e.getId() == estado.getId()) {
                comboEstados.getSelectionModel().select(e);
                break;
            }
        }

        List<Municipio> municipios = servicioService.obtenerMunicipiosPorEstado(estado.getId());
        comboMunicipios.getItems().setAll(municipios);

        Municipio muni = servicioService.obtenerMunicipioPorId(idMunicipio);
        if (muni != null) {
            for (Municipio m : municipios) {
                if (m.getId() == muni.getId()) {
                    comboMunicipios.getSelectionModel().select(m);
                    break;
                }
            }
        }
    }


    @FXML
    private void actualizarServicio() {
        if (servicio == null) return;

        servicio.setNombre(txtNombre.getText());
        servicio.setDireccion(txtUbicacion.getText());
        servicio.setTelefono(txtTelefono.getText());
        servicio.setResponsable(txtResponsable.getText());
        servicio.setEstatus(comboEstatus.getValue());


        servicio.setFraccionamiento(txtFraccionamiento.getText());
        servicio.setCodigoPostal(txtCoPostal.getText());

        Municipio municipioSeleccionado = comboMunicipios.getValue();
        if (municipioSeleccionado == null) {
            mostrarAlerta("Debe seleccionar un municipio.");
            return;
        }



        String nombre = txtNombre.getText().trim();
        String ubicacion = txtUbicacion.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String responsable = txtResponsable.getText().trim();
        String estatus = comboEstatus.getValue();
        Estado estadoSeleccionado = comboEstados.getValue();
        String codigoPostal = txtCoPostal.getText().trim();



        if (nombre.isEmpty() || ubicacion.isEmpty() || telefono.isEmpty() || responsable.isEmpty() || estatus == null || estadoSeleccionado == null || municipioSeleccionado == null) {
            mostrarAlerta("Llene todos los campos obligatorios.");
            return;
        }


        if (!telefono.matches("\\d{10}")) {
            mostrarAlerta("El teléfono debe contener exactamente 10 dígitos numéricos.");
            return;
        }

        if (!codigoPostal.matches("\\d{5}")) {
            mostrarAlerta("El Código Postal debe contener exactamente 5 dígitos numéricos.");
            return;
        }

        boolean exito = servicioService.actualizarServicio(servicio, municipioSeleccionado.getId());

        if (exito) {
            mostrarAlerta("Servicio actualizado correctamente.");
            irAGestionServicio();
        } else {
            mostrarAlerta("Error al actualizar el servicio.");
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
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
