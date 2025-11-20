package ofiguard.Services;

import ofiguard.database.Conexion;

import java.sql.Connection;

public abstract class ConBD {

    protected Connection obtenerConexion(){
        return new Conexion().conectar();
    }

}
