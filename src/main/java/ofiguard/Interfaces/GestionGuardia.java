package ofiguard.Interfaces;

import ofiguard.models.Guardia;

import java.util.List;

public interface GestionGuardia {
    List<String> obtenerServiciosActivos(List<Integer> idServicios);
    boolean guardarGuardia(Guardia guardia, int idServicio, String rutaImagen, int idAdmin);
    boolean actualizarGuardia(Guardia guardia, int idServicio);
    void eliminarGuardia(int idGuardia);

    Guardia obtenerGuardiaPorId(int id);
}

