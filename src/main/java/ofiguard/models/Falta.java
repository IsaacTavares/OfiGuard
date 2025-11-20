package ofiguard.models;

public class Falta {
    private int idFalta;
    private String descripcionFalta;

    public Falta(int idFalta, String descripcionFalta) {
        this.idFalta = idFalta;
        this.descripcionFalta = descripcionFalta;
    }

    public int getIdFalta() {
        return idFalta;
    }

    public String getDescripcionFalta() {
        return descripcionFalta;
    }

    @Override
    public String toString() {
        return descripcionFalta;
    }
}
