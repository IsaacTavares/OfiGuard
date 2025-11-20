package ofiguard.Interfaces;

import ofiguard.models.Municipio;
import ofiguard.models.Servicio;
import java.util.List;

public interface GestionServicio {

    boolean guardarServicio(Servicio servicio, int idMunicipio, int idAdmin);
    boolean eliminarServicio(int idServicio);
    boolean actualizarServicio(Servicio servicio, int idMunicipio);
}
