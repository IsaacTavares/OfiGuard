package ofiguard.Controllers;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import ofiguard.Services.ImpInteAdmin;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class AdminController extends BarraNavegacionController {

    @FXML private TableView<Admin> tablaAdmins;
    @FXML private TableColumn<Admin, String> colNombre;
    @FXML private TableColumn<Admin, String> colUsuario;

    @FXML private TableColumn<Admin, LocalDate> colFecha;
    @FXML private TableColumn<Admin, Void> colAcciones;
    @FXML private TextField campoBusqueda;

    private final ImpInteAdmin adminService = new ImpInteAdmin();

    private ObservableList<Admin> listaAdmins = FXCollections.observableArrayList();
    private FilteredList<Admin> filtroAdmins;

    @FXML private ImageView imagenBoton;
    @FXML private ImageView imgLogo;




    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> {
            Admin admin = c.getValue();
            String fullName = admin.getNombre() + " " + admin.getApellidoPaterno() + " " + admin.getApellidoMaterno();
            return new ReadOnlyStringWrapper(fullName);
        });
        colUsuario.setCellValueFactory(c -> c.getValue().usuarioProperty());

        colFecha.setCellValueFactory(c -> c.getValue().fechaCreacionProperty());

        cargarAdminsDesdeBD();

        filtroAdmins = new FilteredList<>(listaAdmins, p -> true);
        tablaAdmins.setItems(filtroAdmins);

        agregarFiltroBusqueda();
        agregarBotonesAcciones();

        colNombre.setResizable(false);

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


    private void cargarAdminsDesdeBD() {
        listaAdmins.clear();
        String sql = "SELECT nombre_administrador, apellido_paterno_administrador, apellido_materno_administrador, usuario_administrador, contraseña_administrador, fecha_creacion_administrador FROM administrador";

        try (Connection conn = new Conexion().conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String nombre = rs.getString("nombre_administrador");
                String apellidoPaterno = rs.getString("apellido_paterno_administrador");
                String apellidoMaterno = rs.getString("apellido_materno_administrador");
                String usuario = rs.getString("usuario_administrador");
                String contraseña = rs.getString("contraseña_administrador");
                LocalDate fecha = rs.getDate("fecha_creacion_administrador").toLocalDate();

                listaAdmins.add(new Admin(nombre, apellidoPaterno, apellidoMaterno, usuario, contraseña, fecha));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void agregarFiltroBusqueda() {
        campoBusqueda.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal.toLowerCase();

            filtroAdmins.setPredicate(admin -> {
                if (filtro.isBlank()) return true;

                String fullName = (admin.getNombre() + " " + admin.getApellidoPaterno() + " " + admin.getApellidoMaterno()).toLowerCase();

                return fullName.contains(filtro)
                        || admin.getUsuario().toLowerCase().contains(filtro);
            });
        });
    }

    private void agregarBotonesAcciones() {
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEditar.setOnAction(event -> {
                    Admin adminSeleccionado = getTableView().getItems().get(getIndex());

                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/EditarAdmin.fxml"));
                        Parent root = loader.load();

                        EditarAdminController controller = loader.getController();

                        controller.setAdmin(admin);
                        // 2) Admin que se va a editar (para el formulario)
                        controller.setAdminActual(adminSeleccionado);

                        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Editar administrador");
                        stage.show();

                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });


                btnEliminar.setOnAction(event -> {
                    Admin admin = getTableView().getItems().get(getIndex());

                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Confirmar eliminación");
                    confirm.setHeaderText("¿Deseas eliminar este administrador?");
                    confirm.setContentText(admin.getNombre() + " (" + admin.getUsuario() + ")");

                    confirm.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.OK) {
                            adminService.eliminarAdmin(admin.getUsuario());
                            cargarAdminsDesdeBD();
                        }
                    });
                });

                {
                    btnEditar.getStyleClass().add("boton-editar");
                    btnEliminar.getStyleClass().add("boton-baja");
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5, btnEditar, btnEliminar);
                    setGraphic(hbox);
                }
            }
        });
    }

    public void irNuevoAdmin(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ofiguard/views/AltaAdmin.fxml"));
        Parent root = loader.load();

        AdminAltaController controller = loader.getController();
        controller.setAdmin(this.admin);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }


    public void onAdminCreado(Admin admin) {
        if (admin != null) {
            listaAdmins.add(admin);
            tablaAdmins.refresh();
        }
    }


    /*@FXML
    private void volverHome(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/ofiguard/views/Home.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }*/
}
