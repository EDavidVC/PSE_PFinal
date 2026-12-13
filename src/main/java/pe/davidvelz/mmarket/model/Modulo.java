package pe.davidvelz.mmarket.model;

public class Modulo {

    private final String codigo;
    private final String nombre;
    private final String descripcion;

    public Modulo(String codigo, String nombre, String descripcion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion == null ? "" : descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
