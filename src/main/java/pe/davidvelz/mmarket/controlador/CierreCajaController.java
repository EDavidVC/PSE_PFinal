package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.CierreCajaDAO;
import pe.davidvelz.mmarket.model.CierreCaja;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CierreCajaController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final CierreCajaDAO dao = new CierreCajaDAO();

    public CierreCaja cerrarCaja(int idUsuario, String observacion) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("No hay un usuario válido para cerrar caja.");
        }
        return dao.registrar(idUsuario, observacion);
    }

    public CierreCajaDAO.Resumen resumenPendiente(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("No hay un usuario válido.");
        }
        return dao.resumirVentasPendientes(idUsuario);
    }

    public CierreCajaDAO.Resumen resumenVentas(int idUsuario, LocalDate desde, LocalDate hasta)
            throws SQLException {
        validarRango(desde, hasta);
        return dao.resumirVentas(idUsuario, desde, hasta);
    }

    public List<CierreCaja> listar(int idUsuario, LocalDate desde, LocalDate hasta)
            throws SQLException {
        validarRango(desde, hasta);
        return dao.listar(idUsuario, desde, hasta);
    }

    public Path guardarInforme(String vendedor, LocalDate desde, LocalDate hasta,
                               CierreCajaDAO.Resumen resumen, List<CierreCaja> cierres)
            throws IOException {
        return guardarInforme(vendedor, desde, hasta, resumen, cierres, Paths.get("informes"));
    }

    public Path guardarInforme(String vendedor, LocalDate desde, LocalDate hasta,
                               CierreCajaDAO.Resumen resumen, List<CierreCaja> cierres,
                               Path carpeta) throws IOException {
        if (resumen == null || cierres == null) {
            throw new IllegalArgumentException("Genere el informe antes de exportarlo.");
        }
        Files.createDirectories(carpeta);
        String nombre = "informe_caja_" + fechaNombre(desde) + "_a_" + fechaNombre(hasta) + "_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        Path archivo = carpeta.resolve(nombre);
        Files.writeString(archivo, formatearInforme(vendedor, desde, hasta, resumen, cierres),
                StandardCharsets.UTF_8);
        return archivo;
    }

    public String formatearInforme(String vendedor, LocalDate desde, LocalDate hasta,
                                   CierreCajaDAO.Resumen resumen, List<CierreCaja> cierres) {
        StringBuilder sb = new StringBuilder();
        String linea = "------------------------------------------------";
        sb.append("            MINIMARKET DAVIDVELZ").append('\n');
        sb.append("          INFORME DE VENTAS Y CAJA").append('\n');
        sb.append(linea).append('\n');
        sb.append(String.format("Vendedor: %s%n", vendedor == null || vendedor.isBlank() ? "Todos los vendedores" : vendedor));
        sb.append(String.format("Desde   : %s%n", desde == null ? "-" : desde.format(FORMATO_FECHA)));
        sb.append(String.format("Hasta   : %s%n", hasta == null ? "-" : hasta.format(FORMATO_FECHA)));
        sb.append(String.format("Generado: %s%n", LocalDateTime.now().format(FORMATO_FECHA_HORA)));
        sb.append(linea).append('\n');
        sb.append(String.format("%-16s %-20s %7s %10s%n", "FECHA CIERRE", "VENDEDOR", "VENTAS", "TOTAL"));
        sb.append(linea).append('\n');
        if (cierres.isEmpty()) {
            sb.append("No hay cierres registrados en el periodo.").append('\n');
        } else {
            for (CierreCaja c : cierres) {
                String nombre = c.getNombreUsuario() == null ? "" : c.getNombreUsuario();
                if (nombre.length() > 20) {
                    nombre = nombre.substring(0, 20);
                }
                sb.append(String.format("%-16s %-20s %7d %10.2f%n",
                        c.getFechaCierre().format(FORMATO_FECHA_HORA),
                        nombre,
                        c.getCantidadVentas(),
                        c.getTotalVentas()));
            }
        }
        sb.append(linea).append('\n');
        sb.append(String.format("%-37s %10d%n", "VENTAS DEL PERIODO", resumen.cantidad));
        sb.append(String.format("%-37s %10.2f%n", "TOTAL GENERADO", resumen.total));
        sb.append(String.format("%-37s %10d%n", "CIERRES REGISTRADOS", cierres.size()));
        sb.append(linea).append('\n');
        sb.append("  Gracias por su compra - David Velz MINI MARKET");
        return sb.toString();
    }

    private String fechaNombre(LocalDate fecha) {
        return fecha == null ? "inicio" : fecha.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser mayor que la final.");
        }
    }
}
