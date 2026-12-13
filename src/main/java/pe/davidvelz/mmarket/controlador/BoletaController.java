package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.BoletaDAO;
import pe.davidvelz.mmarket.model.Boleta;
import pe.davidvelz.mmarket.model.DetalleVenta;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BoletaController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final BoletaDAO dao = new BoletaDAO();

    public static String numeroBoleta(int idVenta) {
        return String.format("B%08d", idVenta);
    }

    public Boleta buscarPorNumero(String numero) throws SQLException {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Ingrese el número de boleta.");
        }
        return dao.buscarPorNumero(numero.trim().toUpperCase());
    }

    public Boleta buscarPorVenta(int idVenta) throws SQLException {
        return dao.buscarPorVenta(idVenta);
    }

    public List<Boleta> listarUltimas(int limite) throws SQLException {
        return dao.listarUltimas(limite);
    }

    public Path guardarEnArchivo(Boleta boleta) throws IOException {
        return guardarEnArchivo(boleta, Paths.get("boletas"));
    }

    public Path guardarEnArchivo(Boleta boleta, Path carpeta) throws IOException {
        if (boleta == null) {
            throw new IllegalArgumentException("Seleccione una boleta.");
        }
        if (boleta.getNumero() == null || boleta.getNumero().isBlank()) {
            throw new IllegalArgumentException("La boleta no tiene número.");
        }
        Files.createDirectories(carpeta);
        String nombre = boleta.getNumero().replaceAll("[^A-Za-z0-9_-]", "_") + ".txt";
        Path archivo = carpeta.resolve(nombre);
        Files.writeString(archivo, formatear(boleta), StandardCharsets.UTF_8);
        return archivo;
    }

    public String formatear(Boleta b) {
        StringBuilder sb = new StringBuilder();
        String linea = "------------------------------------------------";
        sb.append("            MINIMARKET DAVIDVELZ").append('\n');
        sb.append("              BOLETA DE VENTA").append('\n');
        sb.append(linea).append('\n');
        sb.append(String.format("N°      : %s%n", b.getNumero()));
        sb.append(String.format("Fecha   : %s%n", b.getFecha().format(FORMATO_FECHA)));
        sb.append(String.format("Cliente : %s%n", b.getCliente()));
        sb.append(String.format("RUC/DNI : %s%n", b.getRucDni().isEmpty() ? "-" : b.getRucDni()));
        sb.append(String.format("Cajero  : %s%n", b.getUsuario()));
        sb.append(linea).append('\n');
        sb.append(String.format("%-24s %5s %9s %10s%n", "PRODUCTO", "CANT.", "P.UNIT.", "IMPORTE"));
        sb.append(linea).append('\n');
        for (DetalleVenta d : b.getDetalles()) {
            String nombre = d.getNombreProducto().length() > 24
                    ? d.getNombreProducto().substring(0, 24) : d.getNombreProducto();
            sb.append(String.format("%-24s %5d %9.2f %10.2f%n", nombre, d.getCantidad(),
                    d.getPrecioUnitario(), d.getImporte()));
        }
        sb.append(linea).append('\n');
        sb.append(String.format("%-39s %10.2f%n", "SUBTOTAL", b.getSubtotal()));
        sb.append(String.format("%-39s %10.2f%n", "IVA (16%)", b.getIgv()));
        sb.append(String.format("%-39s %10.2f%n", "TOTAL", b.getTotal()));
        sb.append(linea).append('\n');
        sb.append("  Gracias por su compra - David Velz MINI MARKET");
        return sb.toString();
    }
}
