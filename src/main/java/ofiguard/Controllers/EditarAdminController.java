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

import java.io.IOException;

public class EditarAdminController extends BarraNavegacionController {

    @FXML private TextField txtNombreAdmin, txtApPAdmin, txtApMAdmin, txtUsuAdmin, txtPassAdmin;
    @FXML private DatePicker fechaIngresoAdmin;

    @FXML
    private ImageView imagenBoton;

    private Admin adminActual;
    private final GestionAdmin adminService = new ImpInteAdmin();

    private String usuarioOriginal;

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

        txtPassAdmin.setEditable(false);
        txtPassAdmin.setDisable(true);
    }

    @Override
    public void setAdmin(Admin admin) {
        super.setAdmin(admin);
    }

    public void setAdminActual(Admin adminActual) {
        this.adminActual = adminActual;
        this.usuarioOriginal = adminActual.getUsuario();

        txtNombreAdmin.setText(adminActual.getNombre());
        txtApPAdmin.setText(adminActual.getApellidoPaterno());
        txtApMAdmin.setText(adminActual.getApellidoMaterno());
        txtUsuAdmin.setText(adminActual.getUsuario());
        txtPassAdmin.setText(adminActual.getContrasena());
        fechaIngresoAdmin.setValue(adminActual.getFechaCreacion());
    }


    @FXML
    private void guardarCambios() {
        try {
            adminActual.setNombre(txtNombreAdmin.getText().trim());
            adminActual.setApellidoPaterno(txtApPAdmin.getText().trim());
            adminActual.setApellidoMaterno(txtApMAdmin.getText().trim());
            adminActual.setUsuario(txtUsuAdmin.getText().trim());
            adminActual.setFechaCreacion(fechaIngresoAdmin.getValue());

            adminService.actualizarAdmin(adminActual, usuarioOriginal);

            mostrarAlerta("Administrador actualizado correctamente.");
            volverAAdminHome();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al actualizar el administrador.");
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void volverAAdminHome() {
        cambiarPantallaConAdmin(
                txtNombreAdmin,
                "/ofiguard/views/AdminHome.fxml",
                "OfiGuard - Gestión de Administradores"
        );
    }
}
