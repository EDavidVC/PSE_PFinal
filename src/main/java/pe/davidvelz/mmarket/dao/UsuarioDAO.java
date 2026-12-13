package pe.davidvelz.mmarket.dao;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.model.EstadoLogin;
import pe.davidvelz.mmarket.model.ResultadoLogin;
import pe.davidvelz.mmarket.model.Rol;
import pe.davidvelz.mmarket.model.Turno;
import pe.davidvelz.mmarket.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public static final int MAX_INTENTOS = 100;

    private static final String COLUMNAS = "id_usuario, username, password_hash, nombre, rol, "
                                         + "activo, intentos_fallidos, bloqueado, "
                                         + "tiempo_limite_inactividad, tiempo_total_sesion, "
                                         + "turno, turno_inicio, turno_fin, "
                                         + "fecha_inicio_sesion, fecha_ultima_actividad";

    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE username = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Usuario> listar(boolean incluirInactivos) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuario "
                   + (incluirInactivos ? "" : "WHERE activo = 1 ")
                   + "ORDER BY id_usuario";
        List<Usuario> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public int insertar(String username, String passwordHash, String nombre, Rol rol)
            throws SQLException {
        String sql = "INSERT INTO usuario (username, password_hash, nombre, rol, activo, "
                   + "intentos_fallidos, bloqueado) VALUES (?, ?, ?, ?, 1, 0, 0)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, nombre);
            ps.setString(4, rol.name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void actualizar(int id, String nombre, Rol rol, boolean activo) throws SQLException {
        String sql = "UPDATE usuario SET nombre = ?, rol = ?, activo = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, rol.name());
            ps.setBoolean(3, activo);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void cambiarClave(int id, String passwordHash) throws SQLException {
        String sql = "UPDATE usuario SET password_hash = ?, intentos_fallidos = 0, bloqueado = 0 "
                   + "WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void desbloquear(int id) throws SQLException {
        String sql = "UPDATE usuario SET intentos_fallidos = 0, bloqueado = 0 WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void desbloquear(String username) throws SQLException {
        String sql = "UPDATE usuario SET intentos_fallidos = 0, bloqueado = 0 WHERE username = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    public int contarAdminsActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario WHERE rol = 'ADMIN' AND activo = 1";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public ResultadoLogin verificar(String username, String passwordHash) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                Usuario u = buscarPorUsername(cn, username);
                if (u == null) {
                    cn.rollback();
                    return new ResultadoLogin(EstadoLogin.USUARIO_NO_EXISTE, null, MAX_INTENTOS);
                }
                if (u.isBloqueado()) {
                    cn.rollback();
                    return new ResultadoLogin(EstadoLogin.BLOQUEADO, null, 0);
                }
                if (!u.isActivo()) {
                    cn.rollback();
                    return new ResultadoLogin(EstadoLogin.INACTIVO, null, 0);
                }
                if (!u.getPasswordHash().equalsIgnoreCase(passwordHash)) {
                    int intentos = u.getIntentosFallidos() + 1;
                    boolean bloquear = intentos >= MAX_INTENTOS;
                    String sql = "UPDATE usuario SET intentos_fallidos = ?, bloqueado = ? "
                               + "WHERE id_usuario = ?";
                    try (PreparedStatement ps = cn.prepareStatement(sql)) {
                        ps.setInt(1, intentos);
                        ps.setBoolean(2, bloquear);
                        ps.setInt(3, u.getId());
                        ps.executeUpdate();
                    }
                    cn.commit();
                    if (bloquear) {
                        return new ResultadoLogin(EstadoLogin.BLOQUEADO, null, 0);
                    }
                    return new ResultadoLogin(EstadoLogin.CLAVE_INCORRECTA, null,
                            MAX_INTENTOS - intentos);
                }
                if (!u.estaEnTurno(LocalTime.now())) {
                    cn.rollback();
                    return new ResultadoLogin(EstadoLogin.FUERA_DE_TURNO, u, MAX_INTENTOS);
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE usuario SET intentos_fallidos = 0, "
                                + "fecha_inicio_sesion = NOW(), fecha_ultima_actividad = NOW() "
                                + "WHERE id_usuario = ?")) {
                    ps.setInt(1, u.getId());
                    ps.executeUpdate();
                }
                cn.commit();
                // Devolver el usuario con las fechas de sesión actualizadas
                Usuario usuarioSesion = new Usuario(
                        u.getId(), u.getUsername(), u.getPasswordHash(), u.getNombre(), u.getRol(),
                        u.isActivo(), u.getIntentosFallidos(), u.isBloqueado(),
                        u.getTiempoLimiteInactividad(), u.getTiempoTotalSesion(),
                        u.getTurno(), u.getTurnoInicio(), u.getTurnoFin(),
                        LocalDateTime.now(), LocalDateTime.now());
                return new ResultadoLogin(EstadoLogin.OK, usuarioSesion, MAX_INTENTOS);
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    /** Registra la actividad del usuario en la BD (fecha de última actividad). */
    public void actualizarActividad(int idUsuario) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE usuario SET fecha_ultima_actividad = NOW() WHERE id_usuario = ?")) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Actualiza los tiempos de sesión de un usuario en la BD. */
    public void actualizarTiemposSesion(int idUsuario, Integer tiempoLimiteInactividad,
                                        Integer tiempoTotalSesion) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE usuario SET tiempo_limite_inactividad = ?, "
                             + "tiempo_total_sesion = ? WHERE id_usuario = ?")) {
            ps.setObject(1, tiempoLimiteInactividad);
            ps.setObject(2, tiempoTotalSesion);
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        }
    }

    public void actualizarTurno(int idUsuario, Turno turno, LocalTime inicio, LocalTime fin)
            throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE usuario SET turno = ?, turno_inicio = ?, turno_fin = ? "
                             + "WHERE id_usuario = ?")) {
            ps.setString(1, turno.name());
            ps.setObject(2, inicio);
            ps.setObject(3, fin);
            ps.setInt(4, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Lee el valor por defecto de inactividad desde la tabla configuracion. */
    public Integer obtenerTiempoInactividadDefault() throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT valor FROM configuracion WHERE clave = 'tiempo_limite_inactividad_default'")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("valor") : 10;
            }
        }
    }

    /** Lee el valor por defecto de tiempo total de sesión desde la tabla configuracion. */
    public Integer obtenerTiempoSesionDefault() throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT valor FROM configuracion WHERE clave = 'tiempo_total_sesion_default'")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("valor") : 10;
            }
        }
    }

    /** Guarda los valores generales por defecto en la tabla configuracion. */
    public void guardarTiemposDefault(Integer inactividad, Integer sesion) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO configuracion (clave, valor, descripcion) VALUES (?, ?, ?) "
                                + "ON DUPLICATE KEY UPDATE valor = VALUES(valor)")) {
                    ps.setString(1, "tiempo_limite_inactividad_default");
                    ps.setInt(2, inactividad);
                    ps.setString(3, "Minutos de inactividad por defecto para nuevos usuarios");
                    ps.executeUpdate();
                    ps.setString(1, "tiempo_total_sesion_default");
                    ps.setInt(2, sesion);
                    ps.setString(3, "Tiempo total de sesión por defecto para nuevos usuarios");
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /** Aplica los tiempos dados a TODOS los usuarios existentes en la BD. */
    public void aplicarTiemposATodosUsuarios(Integer inactividad, Integer sesion) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE usuario SET tiempo_limite_inactividad = ?, tiempo_total_sesion = ?")) {
                    ps.setInt(1, inactividad);
                    ps.setInt(2, sesion);
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    private Usuario buscarPorUsername(Connection cn, String username) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE username = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Turno turno = Turno.SIN_TURNO;
        String valorTurno = rs.getString("turno");
        if (valorTurno != null) {
            try {
                turno = Turno.valueOf(valorTurno);
            } catch (IllegalArgumentException e) {
                turno = Turno.SIN_TURNO;
            }
        }
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("nombre"),
                Rol.valueOf(rs.getString("rol")),
                rs.getBoolean("activo"),
                rs.getInt("intentos_fallidos"),
                rs.getBoolean("bloqueado"),
                rs.getObject("tiempo_limite_inactividad", Integer.class),
                rs.getObject("tiempo_total_sesion", Integer.class),
                turno,
                rs.getObject("turno_inicio", LocalTime.class),
                rs.getObject("turno_fin", LocalTime.class),
                rs.getObject("fecha_inicio_sesion", LocalDateTime.class),
                rs.getObject("fecha_ultima_actividad", LocalDateTime.class));
    }
}
