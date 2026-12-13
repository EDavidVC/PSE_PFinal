package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.ClienteDAO;
import pe.davidvelz.mmarket.dao.ProductoDAO;
import pe.davidvelz.mmarket.dao.VentaDAO;
import pe.davidvelz.mmarket.model.Carrito;
import pe.davidvelz.mmarket.model.Cliente;
import pe.davidvelz.mmarket.model.Producto;
import pe.davidvelz.mmarket.model.StockInsuficienteException;
import pe.davidvelz.mmarket.model.Venta;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class VentaController {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public List<Cliente> clientesActivos() throws SQLException {
        return clienteDAO.listar(false);
    }

    public List<Producto> productosActivos() throws SQLException {
        return productoDAO.listar(false);
    }

    public List<Producto> buscarProductos(String texto) throws SQLException {
        if (texto == null || texto.isBlank()) {
            return productosActivos();
        }
        return productoDAO.buscar(texto).stream()
                .filter(Producto::isActivo)
                .collect(Collectors.toList());
    }

    public Producto buscarProducto(String codigoBarras) throws SQLException {
        if (codigoBarras == null || codigoBarras.isBlank()) {
            throw new IllegalArgumentException("Ingrese el código del producto.");
        }
        return productoDAO.buscarPorCodigo(codigoBarras.trim());
    }

    public int confirmarVenta(int idCliente, int idUsuario, Carrito carrito)
            throws SQLException, StockInsuficienteException {
        if (carrito == null || carrito.estaVacio()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("No hay usuario autenticado.");
        }
        Venta venta = new Venta(idCliente, idUsuario, LocalDateTime.now(),
                carrito.getSubtotal(), carrito.getIgv(), carrito.getTotal(), carrito.getItems());
        return ventaDAO.registrar(venta);
    }
}
