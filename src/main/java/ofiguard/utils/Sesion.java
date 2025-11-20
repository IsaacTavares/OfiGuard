package ofiguard.utils;

import ofiguard.models.Admin;

public class Sesion {
    private static Admin adminActual;

    public static void setAdminActual(Admin admin) {
        adminActual = admin;
    }

    public static Admin getAdminActual() {
        return adminActual;
    }
}
