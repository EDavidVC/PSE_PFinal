package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.Categoria;
import pe.davidvelz.mmarket.model.Producto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_producto, p.codigo_barras, p.nombre, p.precio, p.stock, p.activo, "
          + "       c.id_categoria, c.nombre AS categoria, c.activo AS categoria_activo "
          + "FROM producto p INNER JOIN categoria c ON c.id_categoria = p.id_categoria ";

    public List<Producto> listar(boolean incluirInactivos) throws SQLException {
        String sql = SELECT_BASE + (incluirInactivos ? "" : "WHERE p.activo = 1 ")
                   + "ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Producto> buscar(String texto) throws SQLException {
        String sql = SELECT_BASE
                   + "WHERE p.nombre LIKE ? OR p.codigo_barras LIKE ? ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String patron = "%" + texto.trim() + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Producto buscarPorCodigo(String codigoBarras) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.codigo_barras = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigoBarras);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_producto = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public String siguienteCodigo() throws SQLException {
        int maximo = 0;
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement("SELECT codigo_barras FROM producto");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null && codigo.matches("P\\d+")) {
                    try {
                        maximo = Math.max(maximo, Integer.parseInt(codigo.substring(1)));
                    } catch (NumberFormatException ignorado) {
                    }
                }
            }
        }
        return String.format("P%03d", maximo + 1);
    }

    public void insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto (codigo_barras, nombre, id_categoria, precio, stock) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, producto);
            ps.executeUpdate();
        }
    }

    public void actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE producto SET codigo_barras = ?, nombre = ?, id_categoria = ?, "
                   + "precio = ?, stock = ? WHERE id_producto = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, producto);
            ps.setInt(6, producto.getId());
            ps.executeUpdate();
        }
    }

    private void cargarParametros(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, p.getCodigoBarras());
        ps.setString(2, p.getNombre());
        ps.setInt(3, p.getCategoria().getId());
        ps.setBigDecimal(4, p.getPrecio());
        ps.setInt(5, p.getStock());
    }

    public void darDeBaja(int id) throws SQLException {
        cambiarEstado(id, false);
    }

    public void reactivar(int id) throws SQLException {
        cambiarEstado(id, true);
    }

    private void cambiarEstado(int id, boolean activo) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE producto SET activo = ? WHERE id_producto = ?")) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria(
                rs.getInt("id_categoria"),
                rs.getString("categoria"),
                rs.getBoolean("categoria_activo"));
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("codigo_barras"),
                rs.getString("nombre"),
                categoria,
                rs.getBigDecimal("precio"),
                rs.getInt("stock"),
                rs.getBoolean("activo"));
    }
}
