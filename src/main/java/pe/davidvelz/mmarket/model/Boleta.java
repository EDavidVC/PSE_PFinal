package pe.davidvelz.mmarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Boleta {

    private final String numero;
    private final LocalDateTime fecha;
    private final String cliente;
    private final String rucDni;
    private final String usuario;
    private final BigDecimal subtotal;
    private final BigDecimal igv;
    private final BigDecimal total;
    private final List<DetalleVenta> detalles;

    public Boleta(String numero, LocalDateTime fecha, String cliente, String rucDni, String usuario,
                  BigDecimal subtotal, BigDecimal igv, BigDecimal total, List<DetalleVenta> detalles) {
        this.numero = numero;
        this.fecha = fecha;
        this.cliente = cliente;
        this.rucDni = rucDni;
        this.usuario = usuario;
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
        this.detalles = detalles;
    }

    public String getNumero() { return numero; }
    public LocalDateTime getFecha() { return fecha; }
    public String getCliente() { return cliente; }
    public String getRucDni() { return rucDni; }
    public String getUsuario() { return usuario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getIgv() { return igv; }
    public BigDecimal getTotal() { return total; }
    public List<DetalleVenta> getDetalles() { return detalles; }
}
