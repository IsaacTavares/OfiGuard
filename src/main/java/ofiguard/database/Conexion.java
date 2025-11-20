package ofiguard.database;


import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {


    private final String URL = "jdbc:mysql://localhost:3306/";
    private final String DB = "ofi3";
    private final String USER = "root";
    private final String PASSWORD = "1234";

    public Connection cadena;

    public Conexion(){
        this.cadena = null;
    }

    public Connection conectar(){
        try {
            //Class.forName(DRIVER);
            this.cadena=DriverManager.getConnection(URL+ DB,USER,PASSWORD);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            System.exit(0);
        }
        return this.cadena;
    }

    public void desconectar(){
        try {
            this.cadena.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }
}
