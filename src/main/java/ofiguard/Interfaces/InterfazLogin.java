package ofiguard.Interfaces;

import ofiguard.models.Admin;

public interface InterfazLogin {
    boolean autenticar(String usuario, String contrasena);
    Admin obtenerAdmin(String usuario);
}
