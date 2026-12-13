package pe.davidvelz.mmarket.model;

import java.math.BigDecimal;

public class Producto {

    private final int id;
    private final String codigoBarras;
    private final String nombre;
    private final Categoria categoria;
    private final BigDecimal precio;
    private final int stock;
    private final boolean activo;

    public Producto(int id, String codigoBarras, String nombre, Categoria categoria,
                    BigDecimal precio, int stock, boolean activo) {
        this.id = id;
        this.codigoBarras = codigoBarras;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getCodigoBarras() { return codigoBarras; }
    public String getNombre() { return nombre; }
    public Categoria getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        return codigoBarras + " - " + nombre;
    }
}
