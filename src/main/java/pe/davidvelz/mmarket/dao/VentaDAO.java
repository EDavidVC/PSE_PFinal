package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.ItemCarrito;
import pe.davidvelz.mmarket.model.StockInsuficienteException;
import pe.davidvelz.mmarket.model.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class VentaDAO {

    public int registrar(Venta venta) throws SQLException, StockInsuficienteException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                int idVenta = insertarCabecera(cn, venta);

                for (ItemCarrito item : venta.getItems()) {
                    descontarStock(cn, item);
                    insertarDetalle(cn, idVenta, item);
                }

                String numeroBoleta = String.format("B%08d", idVenta);
                insertarBoleta(cn, venta, idVenta, numeroBoleta);

                cn.commit();
                return idVenta;
            } catch (StockInsuficienteException e) {
                cn.rollback();
                throw e;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    private int insertarCabecera(Connection cn, Venta venta) throws SQLException {
        String sql = "INSERT INTO venta (id_cliente, id_usuario, fecha, subtotal, igv, total) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, venta.getIdCliente());
            ps.setInt(2, venta.getIdUsuario());
            ps.setTimestamp(3, Timestamp.valueOf(venta.getFecha()));
            ps.setBigDecimal(4, venta.getSubtotal());
            ps.setBigDecimal(5, venta.getIgv());
            ps.setBigDecimal(6, venta.getTotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No se pudo obtener el numero de venta");
                }
                return keys.getInt(1);
            }
        }
    }

    private void descontarStock(Connection cn, ItemCarrito item)
            throws SQLException, StockInsuficienteException {
        String sql = "UPDATE producto SET stock = stock - ? "
                   + "WHERE id_producto = ? AND activo = 1 AND stock >= ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, item.getCantidad());
            ps.setInt(2, item.getProducto().getId());
            ps.setInt(3, item.getCantidad());
            if (ps.executeUpdate() != 1) {
                throw new StockInsuficienteException("Stock insuficiente de "
                        + item.getProducto().getNombre() + ". No se registró la venta.");
            }
        }
    }

    private void insertarDetalle(Connection cn, int idVenta, ItemCarrito item) throws SQLException {
        String sql = "INSERT INTO detalle_venta "
                   + "(id_venta, id_producto, cantidad, precio_unitario, importe) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.setInt(2, item.getProducto().getId());
            ps.setInt(3, item.getCantidad());
            ps.setBigDecimal(4, item.getProducto().getPrecio());
            ps.setBigDecimal(5, item.getImporte());
            ps.executeUpdate();
        }
    }

    private void insertarBoleta(Connection cn, Venta venta, int idVenta, String numero)
            throws SQLException {
        String sql = "INSERT INTO boleta "
                   + "(id_venta, numero, fecha, id_cliente, id_usuario, subtotal, igv, total) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.setString(2, numero);
            ps.setTimestamp(3, Timestamp.valueOf(venta.getFecha()));
            ps.setInt(4, venta.getIdCliente());
            ps.setInt(5, venta.getIdUsuario());
            ps.setBigDecimal(6, venta.getSubtotal());
            ps.setBigDecimal(7, venta.getIgv());
            ps.setBigDecimal(8, venta.getTotal());
            ps.executeUpdate();
        }
    }
}
