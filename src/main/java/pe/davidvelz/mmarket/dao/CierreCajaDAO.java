package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.CierreCaja;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CierreCajaDAO {

    public CierreCaja registrar(int idUsuario, String observacion) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                LocalDateTime ahora = LocalDateTime.now();
                LocalDateTime ultimo = obtenerUltimoCierre(cn, idUsuario);
                Resumen resumen = resumirVentas(cn, idUsuario, ultimo, ahora);
                String sql = "INSERT INTO cierre_caja (id_usuario, fecha_cierre, cantidad_ventas, total_ventas, observacion) "
                        + "VALUES (?, ?, ?, ?, ?)";
                int id;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idUsuario);
                    ps.setTimestamp(2, Timestamp.valueOf(ahora));
                    ps.setInt(3, resumen.cantidad);
                    ps.setBigDecimal(4, resumen.total);
                    ps.setString(5, normalizar(observacion));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se pudo registrar el cierre de caja.");
                        }
                        id = keys.getInt(1);
                    }
                }
                cn.commit();
                String nombre = obtenerNombreUsuario(cn, idUsuario);
                return new CierreCaja(id, idUsuario, nombre, ahora, resumen.cantidad, resumen.total, normalizar(observacion));
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public List<CierreCaja> listar(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT c.id_cierre, c.id_usuario, u.nombre, c.fecha_cierre, c.cantidad_ventas, c.total_ventas, "
                        + "IFNULL(c.observacion, '') AS observacion "
                        + "FROM cierre_caja c JOIN usuario u ON u.id_usuario = c.id_usuario WHERE 1=1");
        if (idUsuario > 0) {
            sql.append(" AND c.id_usuario = ?");
        }
        if (desde != null) {
            sql.append(" AND DATE(c.fecha_cierre) >= ?");
        }
        if (hasta != null) {
            sql.append(" AND DATE(c.fecha_cierre) <= ?");
        }
        sql.append(" ORDER BY c.fecha_cierre DESC, c.id_cierre DESC");
        List<CierreCaja> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            if (idUsuario > 0) {
                ps.setInt(i++, idUsuario);
            }
            if (desde != null) {
                ps.setDate(i++, java.sql.Date.valueOf(desde));
            }
            if (hasta != null) {
                ps.setDate(i++, java.sql.Date.valueOf(hasta));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Resumen resumirVentas(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS cantidad, COALESCE(SUM(total), 0) AS total FROM venta WHERE 1=1");
        if (idUsuario > 0) {
            sql.append(" AND id_usuario = ?");
        }
        if (desde != null) {
            sql.append(" AND DATE(fecha) >= ?");
        }
        if (hasta != null) {
            sql.append(" AND DATE(fecha) <= ?");
        }
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            if (idUsuario > 0) {
                ps.setInt(i++, idUsuario);
            }
            if (desde != null) {
                ps.setDate(i++, java.sql.Date.valueOf(desde));
            }
            if (hasta != null) {
                ps.setDate(i++, java.sql.Date.valueOf(hasta));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Resumen(rs.getInt("cantidad"), rs.getBigDecimal("total"));
                }
                return new Resumen(0, BigDecimal.ZERO);
            }
        }
    }

    public Resumen resumirVentasPendientes(int idUsuario) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            LocalDateTime ultimo = obtenerUltimoCierre(cn, idUsuario);
            return resumirVentas(cn, idUsuario, ultimo, LocalDateTime.now());
        }
    }

    private LocalDateTime obtenerUltimoCierre(Connection cn, int idUsuario) throws SQLException {
        String sql = "SELECT MAX(fecha_cierre) FROM cierre_caja WHERE id_usuario = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp(1);
                    return ts == null ? null : ts.toLocalDateTime();
                }
                return null;
            }
        }
    }

    private Resumen resumirVentas(Connection cn, int idUsuario, LocalDateTime desde, LocalDateTime hasta)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS cantidad, COALESCE(SUM(total), 0) AS total FROM venta WHERE id_usuario = ?");
        if (desde != null) {
            sql.append(" AND fecha > ?");
        }
        if (hasta != null) {
            sql.append(" AND fecha <= ?");
        }
        try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setInt(i++, idUsuario);
            if (desde != null) {
                ps.setTimestamp(i++, Timestamp.valueOf(desde));
            }
            if (hasta != null) {
                ps.setTimestamp(i++, Timestamp.valueOf(hasta));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Resumen(rs.getInt("cantidad"), rs.getBigDecimal("total"));
                }
                return new Resumen(0, BigDecimal.ZERO);
            }
        }
    }

    private LocalDateTime obtenerFecha(Connection cn, int idCierre) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT fecha_cierre FROM cierre_caja WHERE id_cierre = ?")) {
            ps.setInt(1, idCierre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getTimestamp(1).toLocalDateTime();
                }
                return LocalDateTime.now();
            }
        }
    }

    private String obtenerNombreUsuario(Connection cn, int idUsuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT nombre FROM usuario WHERE id_usuario = ?")) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "";
            }
        }
    }

    private CierreCaja mapear(ResultSet rs) throws SQLException {
        return new CierreCaja(
                rs.getInt("id_cierre"),
                rs.getInt("id_usuario"),
                rs.getString("nombre"),
                rs.getTimestamp("fecha_cierre").toLocalDateTime(),
                rs.getInt("cantidad_ventas"),
                rs.getBigDecimal("total_ventas"),
                rs.getString("observacion"));
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String valor = texto.trim();
        return valor.length() > 200 ? valor.substring(0, 200) : valor;
    }

    public static class Resumen {
        public final int cantidad;
        public final BigDecimal total;

        public Resumen(int cantidad, BigDecimal total) {
            this.cantidad = cantidad;
            this.total = total == null ? BigDecimal.ZERO : total;
        }
    }
}
