package ofiguard.models;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Reporte {


    private final StringProperty guardia;
    private final StringProperty tipoFalta;
    private final StringProperty gravedad;
    private final StringProperty registradoPor;
    private final ObjectProperty<LocalDate> fecha;


    public Reporte(String guardia, String tipoFalta, String gravedad, String registradoPor, LocalDate fecha) {
        this.guardia = new SimpleStringProperty(guardia);
        this.tipoFalta = new SimpleStringProperty(tipoFalta);
        this.gravedad = new SimpleStringProperty(gravedad);
        this.registradoPor = new SimpleStringProperty(registradoPor);
        this.fecha = new SimpleObjectProperty<>(fecha);
    }

    public StringProperty guardiaProperty() { return guardia; }
    public StringProperty tipoFaltaProperty() { return tipoFalta; }
    public StringProperty gravedadProperty() { return gravedad; }
    public StringProperty registradoPorProperty() { return registradoPor; }
    public ObjectProperty<LocalDate> fechaProperty() { return fecha; }
}
