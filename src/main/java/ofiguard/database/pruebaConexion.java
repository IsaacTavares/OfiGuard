package ofiguard.database;

public class pruebaConexion {
    public static void main(String[] args) {
        Conexion con = new Conexion();


        con.conectar();

        if(con.cadena != null){
            System.out.println("Conexion exitosa");
        }else{
            System.out.println("Conexion fallida");
        }
    }

}
