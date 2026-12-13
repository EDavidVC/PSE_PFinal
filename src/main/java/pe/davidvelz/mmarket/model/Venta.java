package pe.davidvelz.mmarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Venta {

    private final int idCliente;
    private final int idUsuario;
    private final LocalDateTime fecha;
    private final BigDecimal subtotal;
    private final BigDecimal igv;
    private final BigDecimal total;
    private final List<ItemCarrito> items;

    public Venta(int idCliente, int idUsuario, LocalDateTime fecha, BigDecimal subtotal,
                 BigDecimal igv, BigDecimal total, List<ItemCarrito> items) {
        this.idCliente = idCliente;
        this.idUsuario = idUsuario;
        this.fecha = fecha;
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
        this.items = items;
    }

    public int getIdCliente() { return idCliente; }
    public int getIdUsuario() { return idUsuario; }
    public LocalDateTime getFecha() { return fecha; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getIgv() { return igv; }
    public BigDecimal getTotal() { return total; }
    public List<ItemCarrito> getItems() { return items; }
}
