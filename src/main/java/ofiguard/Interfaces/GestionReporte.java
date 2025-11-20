package ofiguard.Interfaces;

import ofiguard.models.Admin;
import ofiguard.models.Guardia;
import ofiguard.models.Reporte;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface GestionReporte {
    boolean guardarReporte(Guardia guardia, Admin admin, LocalDate fecha, int idFalta, String observaciones) throws SQLException;


    boolean editarReporte(int idReporte, Guardia guardia, Admin admin, LocalDate fecha, int idFalta, String observaciones) throws SQLException;

    int crearNuevaFalta(String descripcion, int categoria, String observaciones) throws SQLException;


}
