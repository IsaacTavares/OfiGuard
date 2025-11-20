package ofiguard.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import ofiguard.Interfaces.InterfazLogin;
import ofiguard.Services.ImpInteLogin;
import ofiguard.models.Admin;
import ofiguard.utils.Sesion;

public class LoginController {

    @FXML private TextField usuarioField;
    @FXML private TextField contrasenaField;

    @FXML
    private TextField textoContrasenaField;

    @FXML
    private ImageView ojoImagen;

    @FXML
    private Button verPass;

    private boolean passwordVisible = false;

    private final InterfazLogin loginService = new ImpInteLogin();

    private final Image imagenOjoAbierto = new Image(getClass().getResourceAsStream("/ofiguard/images/ojovisible.png"));
    private final Image imagenOjoCerrado = new Image(getClass().getResourceAsStream("/ofiguard/images/ojocerrado.png"));


    @FXML
    private void initialize() {
        textoContrasenaField.managedProperty().bind(textoContrasenaField.visibleProperty());

        textoContrasenaField.visibleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                textoContrasenaField.setText(contrasenaField.getText());
                textoContrasenaField.requestFocus();
                textoContrasenaField.positionCaret(textoContrasenaField.getText().length());
            }
        });

        contrasenaField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!passwordVisible) {
                textoContrasenaField.setText(newVal);
            }
        });

        textoContrasenaField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (passwordVisible) {
                contrasenaField.setText(newVal);
            }
        });

        ojoImagen.setImage(imagenOjoAbierto);

    }

    @FXML
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            textoContrasenaField.setVisible(true);
            contrasenaField.setVisible(false);
            ojoImagen.setImage(imagenOjoCerrado);
        } else {
            textoContrasenaField.setVisible(false);
            contrasenaField.setVisible(true);
            ojoImagen.setImage(imagenOjoAbierto);
        }
    }

    @FXML
    private void ingresar(ActionEvent event) {
        String usuario = usuarioField.getText();
        String contrasena = contrasenaField.getText();

        if (loginService.autenticar(usuario, contrasena)) {
            Admin admin = loginService.obtenerAdmin(usuario);
            Sesion.setAdminActual(admin);
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/Home.fxml"));
                Parent root = loader.load();

                HomeController homeController = loader.getController();
                homeController.setAdmin(admin);

                Stage stage = (Stage) usuarioField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("OfiGuard - Home");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            mostrarErrorLogin();
        }
    }


    public void mostrarErrorLogin() {
        Alert alerta = new Alert(AlertType.ERROR);
        alerta.setTitle("Error de inicio de sesión");
        alerta.setHeaderText(null);
        alerta.setContentText("Usuario o contraseña incorrectos.");
        alerta.showAndWait();
    }

}