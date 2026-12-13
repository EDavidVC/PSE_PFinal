package pe.davidvelz.mmarket.model;

public class Categoria {

    private final int id;
    private final String nombre;
    private final boolean activo;

    public Categoria(int id, String nombre) {
        this(id, nombre, true);
    }

    public Categoria(int id, String nombre, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        return activo ? nombre : nombre + " (inactiva)";
    }
}
