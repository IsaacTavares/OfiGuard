package ofiguard.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import ofiguard.Interfaces.GestionAdmin;
import ofiguard.Services.ImpInteAdmin;
import ofiguard.models.Admin;
import ofiguard.utils.Seguridad;

import java.io.IOException;

public class AdminAltaController extends BarraNavegacionController {

    @FXML private TextField txtNombreAdmin, txtApPAdmin, txtApMAdmin, txtUsuAdmin, txtPassAdmin;
    @FXML private DatePicker fechaIngresoAdmin;
    @FXML private ImageView imagenBoton;

    private final GestionAdmin adminService = new ImpInteAdmin();

    @FXML private ImageView imgLogo;

    @FXML
    private void initialize() {
        imagenBoton.setCursor(Cursor.HAND);
        imagenBoton.setOnMouseClicked(e -> {
            cambiarPantallaConAdmin(
                    (Node) e.getSource(),
                    "/ofiguard/views/AdminHome.fxml",
                    "OfiGuard - Gestión de Administradores"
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

        fechaIngresoAdmin.setValue(java.time.LocalDate.now());
    }

    @Override
    public void setAdmin(Admin admin) {
        super.setAdmin(admin);
    }

    @FXML
    private void guardarAdmin() {
        String nombre = txtNombreAdmin.getText().trim();
        String apellidoP = txtApPAdmin.getText().trim();
        String apellidoM = txtApMAdmin.getText().trim();
        String usuario = txtUsuAdmin.getText().trim();
        String contraseña = txtPassAdmin.getText();

        if (!validarCampos(nombre, apellidoP, apellidoM, usuario, contraseña)) {
            return;
        }

        if (fechaIngresoAdmin.getValue().isAfter(java.time.LocalDate.now())) {
            mostrarAlerta("La fecha de ingreso no puede ser posterior al día de hoy.");
            return;
        }

        try {
            Admin admin = new Admin();
            admin.setNombre(nombre);
            admin.setApellidoPaterno(apellidoP);
            admin.setApellidoMaterno(apellidoM);
            admin.setUsuario(usuario);

            String hash = Seguridad.hashear(contraseña);
            admin.setContrasena(hash);

            admin.setFechaCreacion(fechaIngresoAdmin.getValue());

            adminService.guardarAdmin(admin);

            mostrarAlerta("Admin creado correctamente");
            volverAGestionAdmins();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al guardar el administrador.");
        }
    }


    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void volverAGestionAdmins() {
        cambiarPantallaConAdmin(
                txtNombreAdmin,
                "/ofiguard/views/AdminHome.fxml",
                "OfiGuard - Gestión de Administradores"
        );
    }


    private boolean validarCampos(String nombre, String apellidoP, String apellidoM, String usuario, String contraseña) {
        if (nombre.isBlank() || apellidoP.isBlank() || apellidoM.isBlank() || usuario.isBlank() || contraseña.isBlank()) {
            mostrarAlerta("Todos los campos son obligatorios.");
            return false;
        }

        if (!nombre.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+")) {
            mostrarAlerta("El nombre solo debe contener letras.");
            return false;
        }

        if (!apellidoP.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+")) {
            mostrarAlerta("El apellido paterno solo debe contener letras.");
            return false;
        }

        if (!apellidoM.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+")) {
            mostrarAlerta("El apellido materno solo debe contener letras.");
            return false;
        }

        if (!usuario.matches("^[a-zA-Z][a-zA-Z0-9_.-]{3,}$")) {
            mostrarAlerta("El nombre de usuario debe tener al menos 4 caracteres, comenzar con una letra y puede incluir números, puntos, guiones o guiones bajos.");
            return false;
        }

        if (!contraseña.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{6,}$")) {
            mostrarAlerta("La contraseña debe tener al menos 6 caracteres, una mayúscula, un número y un carácter especial.");
            return false;
        }

        return true;
    }


}
