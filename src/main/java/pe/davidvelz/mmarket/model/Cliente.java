package pe.davidvelz.mmarket.model;

public class Cliente {

    public static final int ID_PUBLICO_GENERAL = 1;

    private final int id;
    private final String nombre;
    private final String rucDni;
    private final String telefono;
    private final String email;
    private final boolean activo;

    public Cliente(int id, String nombre, String rucDni, String telefono, String email, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.rucDni = rucDni;
        this.telefono = telefono;
        this.email = email;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRucDni() { return rucDni; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public boolean isActivo() { return activo; }
    public boolean esPublicoGeneral() { return id == ID_PUBLICO_GENERAL; }

    @Override
    public String toString() {
        return nombre;
    }
}
