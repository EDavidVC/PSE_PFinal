package pe.davidvelz.mmarket.model;

import java.math.BigDecimal;

public class DetalleVenta {

    private final String nombreProducto;
    private final int cantidad;
    private final BigDecimal precioUnitario;
    private final BigDecimal importe;

    public DetalleVenta(String nombreProducto, int cantidad, BigDecimal precioUnitario, BigDecimal importe) {
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.importe = importe;
    }

    public String getNombreProducto() { return nombreProducto; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getImporte() { return importe; }
}
