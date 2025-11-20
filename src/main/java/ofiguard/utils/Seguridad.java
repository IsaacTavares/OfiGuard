package ofiguard.utils;

import org.mindrot.jbcrypt.BCrypt;

public class Seguridad {
    public static String hashear(String contrasenaPlano) {
        return BCrypt.hashpw(contrasenaPlano, BCrypt.gensalt(12));
    }

    public static boolean verificar(String contraseña, String hash) {
        try {
            return BCrypt.checkpw(contraseña, hash);
        } catch (IllegalArgumentException e) {
            System.out.println("Hash inválido: " + e.getMessage());
            return false;
        }
    }
}

