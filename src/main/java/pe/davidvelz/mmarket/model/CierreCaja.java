package pe.davidvelz.mmarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CierreCaja {

    private final int id;
    private final int idUsuario;
    private final String nombreUsuario;
    private final LocalDateTime fechaCierre;
    private final int cantidadVentas;
    private final BigDecimal totalVentas;
    private final String observacion;

    public CierreCaja(int id, int idUsuario, String nombreUsuario, LocalDateTime fechaCierre,
                      int cantidadVentas, BigDecimal totalVentas, String observacion) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.fechaCierre = fechaCierre;
        this.cantidadVentas = cantidadVentas;
        this.totalVentas = totalVentas;
        this.observacion = observacion;
    }

    public int getId() { return id; }
    public int getIdUsuario() { return idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public int getCantidadVentas() { return cantidadVentas; }
    public BigDecimal getTotalVentas() { return totalVentas; }
    public String getObservacion() { return observacion; }
}
