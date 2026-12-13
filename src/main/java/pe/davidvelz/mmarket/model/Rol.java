package pe.davidvelz.mmarket.model;

public enum Rol {
    ADMIN,
    CAJERO;

    public String getEtiqueta() {
        return this == ADMIN ? "Administrador" : "Cajero";
    }
}
