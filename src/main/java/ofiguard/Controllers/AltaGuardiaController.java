package ofiguard.Controllers;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ofiguard.Interfaces.GestionAdmin;
import ofiguard.Interfaces.GestionGuardia;
import ofiguard.Services.ImpInteAdmin;
import ofiguard.Services.ImpInteGuardia;
import ofiguard.models.Admin;
import ofiguard.models.Guardia;
import ofiguard.utils.Sesion;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AltaGuardiaController extends BarraNavegacionController {

    @FXML private TextField TxtRutaImagen;
    @FXML private Button escogerImagen;
    @FXML private TextField txtNombre, txtApellidoPaterno, txtApellidoMaterno;
    @FXML private TextField txtCurp, txtRfc, txtNss, txtTelefono, txtEdad, txtDireccion;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private ComboBox<String> cmbEstatus;
    @FXML private ComboBox<String> cmbServicio;

    private final ArrayList<Integer> idServicios = new ArrayList<>();
    private final ImpInteGuardia servicioGuardia = new ImpInteGuardia();
    private File archivoImagen;

    private Admin admin;

    @FXML
    private ImageView imagenBoton;

    @FXML private ImageView imgLogo;

    private final GestionGuardia guardiaService = new ImpInteGuardia();

    @FXML
    public void initialize() {
        List<String> servicios = servicioGuardia.obtenerServiciosActivos(idServicios);
        cmbServicio.setItems(FXCollections.observableArrayList(servicios));
        cmbEstatus.getItems().addAll("Activo", "Inactivo");
        dpFechaIngreso.setValue(LocalDate.now());
        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/GuardiasHome.fxml",
                    "OfiGuard - Gestión de Guardias"
            );
        });


        dpFechaIngreso.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isAfter(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #DBDBDB;");
                }
            }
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




    @FXML
    private void seleccionarImagen(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Imagen");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos de Imagen", "*.jpg", "*.jpeg", "*.png")
        );

        archivoImagen = fileChooser.showOpenDialog(null);
        if (archivoImagen != null) {
            TxtRutaImagen.setText(archivoImagen.getAbsolutePath());
        }
    }
    @FXML
    private void guardarGuardia() {
        if (archivoImagen == null || !archivoImagen.exists()) {
            mostrarAlerta("Selecciona una imagen válida.");
            return;
        }

        int indexServicio = cmbServicio.getSelectionModel().getSelectedIndex();
        if (indexServicio == -1) {
            mostrarAlerta("Selecciona un servicio válido.");
            return;
        }

        int indexEstatus = cmbEstatus.getSelectionModel().getSelectedIndex();
        if(indexEstatus == -1){
            mostrarAlerta("Selecciona un estatus válido.");
            return;
        }

        String nombre = txtNombre.getText().trim();
        String paterno = txtApellidoPaterno.getText().trim();
        String materno = txtApellidoMaterno.getText().trim();
        String curp = txtCurp.getText().trim();
        String rfc = txtRfc.getText().trim();
        String nss = txtNss.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String edadText = txtEdad.getText().trim();
        String direccion = txtDireccion.getText().trim();
        LocalDate fechaIngreso = dpFechaIngreso.getValue();
        String estatus = cmbEstatus.getValue();



        if (nombre.isEmpty() || edadText.isEmpty() || fechaIngreso == null) {
            mostrarAlerta("Llene todos los campos obligatorios.");
            return;
        }

        if (archivoImagen == null || !archivoImagen.exists()) {
            mostrarAlerta("Selecciona una imagen válida.");
            return;
        }

        if (nombre.isEmpty() || paterno.isEmpty() || materno.isEmpty() || curp.isEmpty() ||
                rfc.isEmpty() || nss.isEmpty() || telefono.isEmpty() || edadText.isEmpty() ||
                direccion.isEmpty() || fechaIngreso == null) {
            mostrarAlerta("Todos los campos son obligatorios.");
            return;
        }

        if (curp.length() != 18) {
            mostrarAlerta("El CURP debe tener 18 caracteres.");
            return;
        }

        if (rfc.length() != 13) {
            mostrarAlerta("El RFC debe tener 13 caracteres.");
            return;
        }

        if (nss.length() != 11) {
            mostrarAlerta("El NSS debe tener 11 caracteres.");
            return;
        }

        if (!telefono.matches("\\d{10}")) {
            mostrarAlerta("El teléfono debe contener exactamente 10 dígitos numéricos.");
            return;
        }

        int edad;
        try {
            edad = Integer.parseInt(edadText);
            if (edad < 0) {
                mostrarAlerta("La edad no puede ser un número negativo.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("La edad debe ser un número entero válido.");
            return;
        }


        File carpetaDestino = new File("imagenesGuardia");

        if (!carpetaDestino.exists()) carpetaDestino.mkdirs();

        String nombreArchivo = archivoImagen.getName();
        File archivoDestino = new File(carpetaDestino, nombreArchivo);
        try {
            Files.copy(
                    archivoImagen.toPath(),
                    archivoDestino.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("No se pudo copiar la imagen.");
            return;
        }

        String rutaRelativa = "imagenesGuardia/" + nombreArchivo;

        Guardia guardia = new Guardia(
                nombre, paterno, materno, curp, rfc, nss, telefono, edad,
                direccion, fechaIngreso, estatus, rutaRelativa
        );

        int idAdministrador = Sesion.getAdminActual().getId();

        boolean exito = servicioGuardia.guardarGuardia(
                guardia, idServicios.get(indexServicio), rutaRelativa, idAdministrador
        );

        if (exito) {
            mostrarAlerta("Guardia registrado correctamente.");
            volverAGestionGuardia();
        } else {
            mostrarAlerta("Error al guardar el guardia.");
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void volverAGestionGuardia() {
        cambiarPantallaConAdmin(
                txtNombre,
                "/ofiguard/views/GuardiasHome.fxml",
                "OfiGuard - Gestión de Guardias"
        );
    }


}