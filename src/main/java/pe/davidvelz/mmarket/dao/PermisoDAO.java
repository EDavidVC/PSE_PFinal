package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.Modulo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PermisoDAO {

    public List<Modulo> listarModulos() throws SQLException {
        String sql = "SELECT codigo, nombre, descripcion FROM modulo ORDER BY codigo";
        List<Modulo> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Modulo(rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("descripcion")));
            }
        }
        return lista;
    }

    public List<String> rolesActivos() throws SQLException {
        String sql = "SELECT nombre FROM rol WHERE activo = 1 ORDER BY nombre";
        List<String> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(rs.getString("nombre"));
            }
        }
        return lista;
    }

    public Map<String, Set<String>> cargarPermisos() throws SQLException {
        String sql = "SELECT rm.rol_nombre, rm.modulo_codigo FROM rol_modulo rm "
                   + "JOIN rol r ON r.nombre = rm.rol_nombre AND r.activo = 1 "
                   + "JOIN modulo m ON m.codigo = rm.modulo_codigo";
        Map<String, Set<String>> resultado = new HashMap<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.computeIfAbsent(rs.getString("rol_nombre"), k -> new LinkedHashSet<>())
                         .add(rs.getString("modulo_codigo"));
            }
        }
        return resultado;
    }

    public void reemplazarPermisos(String rol, Collection<String> codigos) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(
                        "DELETE FROM rol_modulo WHERE rol_nombre = ?")) {
                    ps.setString(1, rol);
                    ps.executeUpdate();
                }
                if (codigos != null && !codigos.isEmpty()) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT IGNORE INTO rol_modulo (rol_nombre, modulo_codigo) VALUES (?, ?)")) {
                        for (String codigo : codigos) {
                            ps.setString(1, rol);
                            ps.setString(2, codigo);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }
}
