package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.Boleta;
import pe.davidvelz.mmarket.model.DetalleVenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BoletaDAO {

    private static final String SELECT_CABECERA =
            "SELECT b.numero, b.fecha, b.subtotal, b.igv, b.total, b.id_venta, "
          + "       c.nombre AS cliente, IFNULL(c.ruc_dni, '') AS ruc_dni, u.nombre AS usuario "
          + "FROM boleta b "
          + "JOIN venta v ON v.id_venta = b.id_venta "
          + "JOIN cliente c ON c.id_cliente = b.id_cliente "
          + "JOIN usuario u ON u.id_usuario = b.id_usuario ";

    public Boleta buscarPorNumero(String numero) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_CABECERA + "WHERE b.numero = ?")) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapear(cn, rs);
            }
        }
    }

    public Boleta buscarPorVenta(int idVenta) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_CABECERA + "WHERE b.id_venta = ?")) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapear(cn, rs);
            }
        }
    }

    public List<Boleta> listarUltimas(int limite) throws SQLException {
        List<Boleta> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     SELECT_CABECERA + "ORDER BY b.id_boleta DESC LIMIT ?")) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(cn, rs));
                }
            }
        }
        return lista;
    }

    private Boleta mapear(Connection cn, ResultSet rs) throws SQLException {
        int idVenta = rs.getInt("id_venta");
        return new Boleta(
                rs.getString("numero"),
                rs.getTimestamp("fecha").toLocalDateTime(),
                rs.getString("cliente"),
                rs.getString("ruc_dni"),
                rs.getString("usuario"),
                rs.getBigDecimal("subtotal"),
                rs.getBigDecimal("igv"),
                rs.getBigDecimal("total"),
                listarDetalle(cn, idVenta));
    }

    private List<DetalleVenta> listarDetalle(Connection cn, int idVenta) throws SQLException {
        String sql = "SELECT p.nombre, d.cantidad, d.precio_unitario, d.importe "
                   + "FROM detalle_venta d JOIN producto p ON p.id_producto = d.id_producto "
                   + "WHERE d.id_venta = ? ORDER BY d.id_detalle";
        List<DetalleVenta> detalles = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleVenta(
                            rs.getString("nombre"),
                            rs.getInt("cantidad"),
                            rs.getBigDecimal("precio_unitario"),
                            rs.getBigDecimal("importe")));
                }
            }
        }
        return detalles;
    }
}
