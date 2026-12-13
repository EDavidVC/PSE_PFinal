package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private static final String SELECT_BASE =
            "SELECT id_cliente, nombre, ruc_dni, telefono, email, activo FROM cliente ";

    public List<Cliente> listar(boolean incluirInactivos) throws SQLException {
        String sql = SELECT_BASE + (incluirInactivos ? "" : "WHERE activo = 1 ")
                   + "ORDER BY id_cliente";
        List<Cliente> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE id_cliente = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public void insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nombre, ruc_dni, telefono, email) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, cliente);
            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombre = ?, ruc_dni = ?, telefono = ?, email = ? "
                   + "WHERE id_cliente = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, cliente);
            ps.setInt(5, cliente.getId());
            ps.executeUpdate();
        }
    }

    private void cargarParametros(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNombre());
        ps.setString(2, c.getRucDni() == null || c.getRucDni().isBlank() ? null : c.getRucDni());
        ps.setString(3, c.getTelefono() == null || c.getTelefono().isBlank() ? null : c.getTelefono());
        ps.setString(4, c.getEmail() == null || c.getEmail().isBlank() ? null : c.getEmail());
    }

    public void darDeBaja(int id) throws SQLException {
        if (id == Cliente.ID_PUBLICO_GENERAL) {
            throw new SQLException("El cliente 'Público en general' no se puede dar de baja");
        }
        cambiarEstado(id, false);
    }

    public void reactivar(int id) throws SQLException {
        cambiarEstado(id, true);
    }

    private void cambiarEstado(int id, boolean activo) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE cliente SET activo = ? WHERE id_cliente = ?")) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nombre"),
                nvl(rs.getString("ruc_dni")),
                nvl(rs.getString("telefono")),
                nvl(rs.getString("email")),
                rs.getBoolean("activo"));
    }

    private String nvl(String valor) {
        return valor == null ? "" : valor;
    }
}
