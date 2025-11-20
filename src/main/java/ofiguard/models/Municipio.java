package ofiguard.models;

import java.util.Objects;

public class Municipio {
    private int id;
    private String nombre;
    private int estadoId;

    public Municipio(int id, String nombre, int estadoId) {
        this.id = id;
        this.nombre = nombre;
        this.estadoId = estadoId;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getEstadoId() { return estadoId; }

    @Override
    public String toString() {
        return nombre;
    }
}

