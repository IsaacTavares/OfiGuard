package ofiguard.models;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Admin {

    private int id;
    private final StringProperty nombre;
    private final StringProperty apellidoPaterno;
    private final StringProperty apellidoMaterno;
    private final StringProperty usuario;
    private final StringProperty contrasena;
    private final ObjectProperty<LocalDate> fechaCreacion;

    public Admin(String nombre, String apellidoPaterno, String apellidoMaterno,
                 String usuario, String contrasena, LocalDate fechaCreacion) {

        this.nombre = new SimpleStringProperty(nombre);
        this.apellidoPaterno = new SimpleStringProperty(apellidoPaterno);
        this.apellidoMaterno = new SimpleStringProperty(apellidoMaterno);
        this.usuario = new SimpleStringProperty(usuario);
        this.contrasena = new SimpleStringProperty(contrasena);
        this.fechaCreacion = new SimpleObjectProperty<>(fechaCreacion);
    }


    public Admin() {
        this.nombre = new SimpleStringProperty();
        this.apellidoPaterno = new SimpleStringProperty();
        this.apellidoMaterno = new SimpleStringProperty();
        this.usuario = new SimpleStringProperty();
        this.contrasena = new SimpleStringProperty();
        this.fechaCreacion = new SimpleObjectProperty<>();
    }

    public Admin(int id, String nombre, String apellidoPaterno, String apellidoMaterno,
                 String usuario, String contrasena, LocalDate fechaCreacion) {

        this.id=id;
        this.nombre = new SimpleStringProperty(nombre);
        this.apellidoPaterno = new SimpleStringProperty(apellidoPaterno);
        this.apellidoMaterno = new SimpleStringProperty(apellidoMaterno);
        this.usuario = new SimpleStringProperty(usuario);
        this.contrasena = new SimpleStringProperty(contrasena);
        this.fechaCreacion = new SimpleObjectProperty<>(fechaCreacion);

    }

    public String getNombre(){

        return nombre.get();
    }
    public String getApellidoPaterno(){

        return apellidoPaterno.get();
    }
    public String getApellidoMaterno(){

        return apellidoMaterno.get();
    }
    public String getUsuario(){

        return usuario.get();
    }
    public String getContrasena(){

        return contrasena.get();
    }
    public LocalDate getFechaCreacion(){

        return fechaCreacion.get();
    }

    public String getNombreCompleto() {
        return String.format("%s %s %s", getNombre(), getApellidoPaterno(), getApellidoMaterno()).trim();
    }


    public void setNombre(String nombre){

        this.nombre.set(nombre);
    }
    public void setApellidoPaterno(String apellido){

        this.apellidoPaterno.set(apellido);
    }
    public void setApellidoMaterno(String apellido){

        this.apellidoMaterno.set(apellido);
    }
    public void setUsuario(String usuario){

        this.usuario.set(usuario);
    }
    public void setContrasena(String contrasena){

        this.contrasena.set(contrasena);
    }
    public void setFechaCreacion(LocalDate fecha){

        this.fechaCreacion.set(fecha);
    }

    public StringProperty nombreProperty(){

        return nombre;
    }
    public StringProperty apellidoPaternoProperty(){

        return apellidoPaterno;
    }
    public StringProperty apellidoMaternoProperty(){

        return apellidoMaterno;
    }
    public StringProperty usuarioProperty(){

        return usuario;
    }
    public StringProperty contrasenaProperty(){

        return contrasena;
    }
    public ObjectProperty<LocalDate> fechaCreacionProperty() {

        return fechaCreacion;
    }

    public int getId() {
        return id;
    }
}
