package ofiguard.models;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Guardia {

    private Admin admin;


    private final IntegerProperty id;
    private final StringProperty nombre;
    private final StringProperty servicio;
    private final StringProperty estatus;
    private final IntegerProperty reportes;
    private final ObjectProperty<LocalDate> ingreso;

    private String apellidoPaterno;
    private String apellidoMaterno;
    private String curp;
    private String rfc;
    private String nss;
    private String telefono;
    private int edad;
    private String direccion;
    private String rutaImagen;

    public Guardia(String nombre, String apellidoPaterno, String apellidoMaterno,
                   String curp, String rfc, String nss, String telefono, int edad,
                   String direccion, LocalDate fechaIngreso, String estatus, String rutaImagen) {

        this.id = new SimpleIntegerProperty(0);
        this.nombre = new SimpleStringProperty(nombre);
        this.servicio = new SimpleStringProperty("");
        this.estatus = new SimpleStringProperty(estatus);
        this.reportes = new SimpleIntegerProperty(0);
        this.ingreso = new SimpleObjectProperty<>(fechaIngreso);

        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.curp = curp;
        this.rfc = rfc;
        this.nss = nss;
        this.telefono = telefono;
        this.edad = edad;
        this.direccion = direccion;
        this.rutaImagen = rutaImagen;
    }

    public Guardia(int id, String nombre, String apellidoPaterno, String apellidoMaterno) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.servicio = new SimpleStringProperty("");
        this.estatus = new SimpleStringProperty("Activo");
        this.reportes = new SimpleIntegerProperty(0);
        this.ingreso = new SimpleObjectProperty<>(LocalDate.now());
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.curp = "";
        this.rfc = "";
        this.nss = "";
        this.telefono = "";
        this.edad = 0;
        this.direccion = "";
        this.rutaImagen = "";
    }



    public Guardia(int id, String nombre, String servicio, String estatus, int reportes, LocalDate ingreso) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.servicio = new SimpleStringProperty(servicio != null ? servicio : "Sin asignar");
        this.estatus = new SimpleStringProperty(estatus);
        this.reportes = new SimpleIntegerProperty(reportes);
        this.ingreso = new SimpleObjectProperty<>(ingreso);

        this.apellidoPaterno = "";
        this.apellidoMaterno = "";
        this.curp = "";
        this.rfc = "";
        this.nss = "";
        this.telefono = "";
        this.edad = 0;
        this.direccion = "";
        this.rutaImagen = "";
    }





    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public String getNombre() {
        return nombre.get();
    }

    public void setNombre(String nombre) {
        this.nombre.set(nombre);
    }

    public String getServicio() {
        return servicio.get();
    }

    public void setServicio(String servicio) {
        this.servicio.set(servicio);
    }

    public String getEstatus() {
        return estatus.get();
    }

    public void setEstatus(String estatus) {
        this.estatus.set(estatus);
    }

    public int getReportes() {
        return reportes.get();
    }

    public void setReportes(int reportes) {
        this.reportes.set(reportes);
    }

    public LocalDate getIngreso() {
        return ingreso.get();
    }

    public void setIngreso(LocalDate ingreso) {
        this.ingreso.set(ingreso);
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getCurp() {
        return curp;
    }

    public void setCurp(String curp) {
        this.curp = curp;
    }

    public String getRfc() {
        return rfc;
    }

    public void setRfc(String rfc) {
        this.rfc = rfc;
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public StringProperty nombreProperty() {
        return nombre;
    }

    public StringProperty servicioProperty() {
        return servicio;
    }

    public StringProperty estatusProperty() {
        return estatus;
    }

    public IntegerProperty reportesProperty() {
        return reportes;
    }

    public ObjectProperty<LocalDate> ingresoProperty() {
        return ingreso;
    }


    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Admin getAdmin() {
        return this.admin;
    }


    public int getIdGuardia() {
        return getId();
    }

    @Override
    public String toString() {
        return getNombre() + " " + getApellidoPaterno() + " " +
                (getApellidoMaterno() != null ? getApellidoMaterno() : "");
    }
}
