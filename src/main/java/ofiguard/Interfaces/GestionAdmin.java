package ofiguard.Interfaces;

import ofiguard.models.Admin;

public interface GestionAdmin {
    void guardarAdmin(Admin admin);
    void actualizarAdmin(Admin admin, String usuarioOriginal);
    void eliminarAdmin(String usuario);

}
