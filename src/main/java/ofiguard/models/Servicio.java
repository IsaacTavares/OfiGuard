package ofiguard.models;

public class Servicio {
    private int id;
    private String nombre;
    private String direccion;
    private String telefono;
    private String responsable;
    private String estatus;
    private int numGuardiasAsignados;

    private String fraccionamiento;
    private String codigoPostal;
    private int idMunicipio;

    public Servicio(int id, String nombre, String direccion, String telefono,
                    String responsable, String estatus, int numGuardiasAsignados,
                    String fraccionamiento, String codigoPostal, int idMunicipio) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.responsable = responsable;
        this.estatus = estatus;
        this.numGuardiasAsignados = numGuardiasAsignados;
        this.fraccionamiento = fraccionamiento;
        this.codigoPostal = codigoPostal;
        this.idMunicipio = idMunicipio;
    }

    public Servicio(int id, String nombre, String direccion, String telefono,
                    String responsable, String estatus, int numGuardiasAsignados) {
        this(id, nombre, direccion, telefono, responsable, estatus,
                numGuardiasAsignados, null, null, 0);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public int getNumGuardiasAsignados() { return numGuardiasAsignados; }
    public void setNumGuardiasAsignados(int numGuardiasAsignados) { this.numGuardiasAsignados = numGuardiasAsignados; }

    public String getFraccionamiento() { return fraccionamiento; }
    public void setFraccionamiento(String fraccionamiento) { this.fraccionamiento = fraccionamiento; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }

    public int getIdMunicipio() { return idMunicipio; }
    public void setIdMunicipio(int idMunicipio) { this.idMunicipio = idMunicipio; }
}
