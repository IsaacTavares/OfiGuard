package ofiguard.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ofiguard.models.Admin;

import java.io.IOException;


public abstract class BarraNavegacionController {

    protected Admin admin;

    @FXML
    private ImageView imagenBoton;

    @FXML
    protected Label nombreAdmin;

    protected <T> T cargarPantalla(ActionEvent event, String fxmlPath, String titulo) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();

        T controller = loader.getController();

        if (controller instanceof BarraNavegacionController b) {
            b.setAdmin(this.admin);
        }
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(titulo);
        stage.setResizable(false);
        stage.show();

        return controller;
    }

    public void cerrarSesion(ActionEvent event) throws IOException {
        cargarPantalla(event, "/ofiguard/views/Login.fxml", "OfiGuard - Iniciar Sesión");
    }

    public void irGuardias(ActionEvent event) throws IOException {
        GuardiaController controller = cargarPantalla(event, "/ofiguard/views/GuardiasHome.fxml", "OfiGuard - Gestión de Guardias");
    }


    public void irServicio(ActionEvent event) throws IOException {
        cargarPantalla(event, "/ofiguard/views/ServiciosHome.fxml", "OfiGuard - Gestión de Servicios");
    }

    public void irReporte(ActionEvent event) throws IOException {
        cargarPantalla(event, "/ofiguard/views/HomeReportes.fxml", "OfiGuard - Gestión de Reportes");
    }


    public void irAdmin(ActionEvent event) throws IOException {
        cargarPantalla(event, "/ofiguard/views/AdminHome.fxml", "OfiGuard - Gestión de Administradores");
    }

    public void irHome(ActionEvent event) throws IOException {
        cargarPantalla(event, "/ofiguard/views/Home.fxml", "OfiGuard - Home");
    }



    protected void mostrarNombreAdmin(Admin admin) {
        if (nombreAdmin != null && admin != null) {
            System.out.println("Mostrando admin: " + admin.getNombreCompleto());
            nombreAdmin.setText(admin.getNombreCompleto() + " (Admin)");
        } else {
            System.out.println("nombreAdmin o admin es null");
        }
    }


    @FXML
    protected void mostrarAlertas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/Alertas.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Alertas de Guardia");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
        mostrarNombreAdmin(admin);
    }

    protected <T> T cambiarPantallaConAdmin(Node node, String fxmlPath, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            T controller = loader.getController();
            if (controller instanceof BarraNavegacionController b) {
                b.setAdmin(this.admin);
            }

            Stage stage = (Stage) node.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.show();

            return controller;
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("No se pudo cambiar la pantalla.");
            return null;
        }
    }
}
