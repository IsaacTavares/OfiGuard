package ofiguard.models;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Alerta {
    private final SimpleIntegerProperty idAlerta;
    private final SimpleStringProperty nombreGuardia;
    private final SimpleStringProperty tipoAlerta;
    private final SimpleStringProperty fechaCreacion;
    private final SimpleStringProperty descripcion;

    public Alerta(int idAlerta, String nombreGuardia, String tipoAlerta, String fechaCreacion, String descripcion) {
        this.idAlerta = new SimpleIntegerProperty(idAlerta);
        this.nombreGuardia = new SimpleStringProperty(nombreGuardia);
        this.tipoAlerta = new SimpleStringProperty(tipoAlerta);
        this.fechaCreacion = new SimpleStringProperty(fechaCreacion);
        this.descripcion = new SimpleStringProperty(descripcion);
    }

    public int getIdAlerta() { return idAlerta.get(); }
    public SimpleIntegerProperty idAlertaProperty() { return idAlerta; }

    public String getNombreGuardia() { return nombreGuardia.get(); }
    public SimpleStringProperty nombreGuardiaProperty() { return nombreGuardia; }

    public String getTipoAlerta() { return tipoAlerta.get(); }
    public SimpleStringProperty tipoAlertaProperty() { return tipoAlerta; }

    public String getFechaCreacion() { return fechaCreacion.get(); }
    public SimpleStringProperty fechaCreacionProperty() { return fechaCreacion; }

    public String getDescripcion(){return descripcion.get();}
}
