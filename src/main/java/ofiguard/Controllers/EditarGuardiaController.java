package ofiguard.Controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import ofiguard.Interfaces.GestionGuardia;
import ofiguard.Services.ImpInteGuardia;
import ofiguard.models.Guardia;
import ofiguard.utils.Sesion;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EditarGuardiaController extends BarraNavegacionController {

    @FXML private TextField txtNombre, txtApellidoPaterno, txtApellidoMaterno;
    @FXML private TextField txtCurp, txtRfc, txtNss, txtTelefono, txtEdad, txtDireccion;
    @FXML private TextField txtRutaImagen;
    @FXML private Button btnEscogerImagen;

    @FXML private DatePicker fechaIngreso;
    @FXML private ComboBox<String> comboEstatus;

    @FXML private ImageView imagenGuardia;

    private File archivoImagen;
    private final List<Integer> idServicios = new ArrayList<>();
    private Guardia guardiaActual;
    private final ImpInteGuardia servicioGuardia = new ImpInteGuardia();
    @FXML private ComboBox<String> comboServicio;

    @FXML
    private ImageView imagenBoton;

    @FXML private ImageView imgLogo;




    @FXML
    public void initialize() {
        List<String> servicios = servicioGuardia.obtenerServiciosActivos(idServicios);
        comboServicio.setItems(FXCollections.observableArrayList(servicios));
        comboEstatus.getItems().addAll("Activo", "Inactivo");


        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/GuardiasHome.fxml",
                    "OfiGuard - Gestión de Guardias"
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


        fechaIngreso.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isAfter(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #ffc0cb;");
                }
            }
        });
    }



    public void setGuardiaActual(Guardia guardiaTabla) {
        GestionGuardia servicioGuardia = new ImpInteGuardia();
        Guardia guardia = servicioGuardia.obtenerGuardiaPorId(guardiaTabla.getId());

        if (guardia != null) {
            this.guardiaActual = guardia;
            txtNombre.setText(guardia.getNombre());
            txtApellidoPaterno.setText(guardia.getApellidoPaterno());
            txtApellidoMaterno.setText(guardia.getApellidoMaterno());
            txtCurp.setText(guardia.getCurp());
            txtRfc.setText(guardia.getRfc());
            txtNss.setText(guardia.getNss());
            txtTelefono.setText(guardia.getTelefono());
            txtEdad.setText(String.valueOf(guardia.getEdad()));
            txtDireccion.setText(guardia.getDireccion());
            fechaIngreso.setValue(guardia.getIngreso());
            comboEstatus.setValue(guardia.getEstatus());
            txtRutaImagen.setText(guardia.getRutaImagen());

            String servicioDelGuardia = guardia.getServicio();
            if (servicioDelGuardia != null && !servicioDelGuardia.isEmpty()) {
                for (int i = 0; i < comboServicio.getItems().size(); i++) {
                    String item = comboServicio.getItems().get(i);
                    if (item.trim().equalsIgnoreCase(servicioDelGuardia.trim())) {
                        comboServicio.getSelectionModel().select(i);
                        break;
                    }
                }
            }

            System.out.println("Servicio guardia: '" + servicioDelGuardia + "'");
            System.out.println("Servicios en combo:");
            comboServicio.getItems().forEach(s -> System.out.println("'" + s + "'"));

            if (guardia.getRutaImagen() != null && !guardia.getRutaImagen().isEmpty()) {
                File file = new File("imagenesGuardia/" + guardia.getRutaImagen());
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString());
                    imagenGuardia.setImage(image);
                }
            }
        }
    }

    @FXML
    private void escogerImagen() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Imagen");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos de Imagen", "*.jpg", "*.jpeg", "*.png")
        );

        archivoImagen = fileChooser.showOpenDialog(null);
        if (archivoImagen != null) {
            txtRutaImagen.setText(archivoImagen.getAbsolutePath());
            Image image = new Image(archivoImagen.toURI().toString());
            imagenGuardia.setImage(image);
        }
    }

    @FXML
    private void guardarGuardia() {
        if (archivoImagen == null) {
            archivoImagen = new File(txtRutaImagen.getText());
        }
        if (!archivoImagen.exists()) {
            mostrarAlerta("Selecciona una imagen válida.");
            return;
        }

        int indexServicio = comboServicio.getSelectionModel().getSelectedIndex();
        if (indexServicio == -1) {
            mostrarAlerta("Selecciona un servicio válido.");
            return;
        }

        int indexEstatus = comboEstatus.getSelectionModel().getSelectedIndex();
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
        LocalDate ifechaIngreso = fechaIngreso.getValue();
        String estatus = comboEstatus.getValue();

        if (nombre.isEmpty() || edadText.isEmpty() || ifechaIngreso == null || estatus == null) {
            mostrarAlerta("Llene todos los campos obligatorios.");
            return;
        }



        // Validar imagen
        if (archivoImagen == null || !archivoImagen.exists()) {
            mostrarAlerta("Selecciona una imagen válida.");
            return;
        }


        // Validar campos obligatorios
        if (nombre.isEmpty() || paterno.isEmpty() || materno.isEmpty() || curp.isEmpty() ||
                rfc.isEmpty() || nss.isEmpty() || telefono.isEmpty() || edadText.isEmpty() ||
                direccion.isEmpty() || fechaIngreso == null) {
            mostrarAlerta("Todos los campos son obligatorios.");
            return;
        }


        // Validar CURP
        if (curp.length() != 18) {
            mostrarAlerta("El CURP debe tener 18 caracteres.");
            return;
        }

        // Validar RFC
        if (rfc.length() != 13) {
            mostrarAlerta("El RFC debe tener 13 caracteres.");
            return;
        }

        // Validar NSS
        if (nss.length() != 11) {
            mostrarAlerta("El NSS debe tener 11 caracteres.");
            return;
        }

        // Validar teléfono
        if (!telefono.matches("\\d{10}")) {
            mostrarAlerta("El teléfono debe contener exactamente 10 dígitos numéricos.");
            return;
        }

        // Validar edad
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
                direccion, ifechaIngreso, estatus, rutaRelativa
        );
        guardia.setId(guardiaActual.getId());

        int idServicio = idServicios.get(indexServicio);


        boolean exito = servicioGuardia.actualizarGuardia(guardia, idServicio);
        if (exito) {
            mostrarAlerta("Guardia actualizado correctamente.");
            volverAGestionGuardias();
        } else {
            mostrarAlerta("Error al actualizar el guardia.");
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void volverAGestionGuardias() {
        cambiarPantallaConAdmin(
                txtNombre,
                "/ofiguard/views/GuardiasHome.fxml",
                "OfiGuard - Gestión de Guardias"
        );
    }
}
