package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.UsuarioDAO;
import pe.davidvelz.mmarket.model.Rol;
import pe.davidvelz.mmarket.model.Turno;
import pe.davidvelz.mmarket.model.Usuario;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

public class UsuarioController {

    private static final String USUARIO_REGEX = "[A-Za-z0-9_.-]{3,30}";

    private final UsuarioDAO dao = new UsuarioDAO();

    public List<Usuario> listar(boolean incluirInactivos) throws SQLException {
        return dao.listar(incluirInactivos);
    }

    public List<Rol> rolesDisponibles() {
        return Seguridad.rolesActivos();
    }

    public int guardar(String username, String clave, String nombre, Rol rol) throws SQLException {
        String user = validarUsername(username);
        String pass = validarClave(clave, null);
        String nom = validarNombre(nombre);
        validarRol(rol);
        try {
            return dao.insertar(user, LoginController.sha256(pass), nom, rol);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe un usuario con ese nombre.", e);
            }
            throw e;
        }
    }

    public void actualizar(Usuario usuario, String nombre, Rol rol, boolean activo,
                           Usuario actual) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        String nom = validarNombre(nombre);
        validarRol(rol);
        protegerAdmin(usuario, rol, activo, actual);
        dao.actualizar(usuario.getId(), nom, rol, activo);
    }

    public void darDeBaja(Usuario usuario, Usuario actual) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        protegerAdmin(usuario, usuario.getRol(), false, actual);
        dao.actualizar(usuario.getId(), usuario.getNombre(), usuario.getRol(), false);
    }

    public void reactivar(Usuario usuario) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        dao.actualizar(usuario.getId(), usuario.getNombre(), usuario.getRol(), true);
    }

    public void cambiarClave(Usuario usuario, String nueva, String confirmacion) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        dao.cambiarClave(usuario.getId(), LoginController.sha256(validarClave(nueva, confirmacion)));
    }

    public void desbloquear(Usuario usuario) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        dao.desbloquear(usuario.getId());
    }

    public void actualizarTiemposSesion(int idUsuario, Integer tiempoInactividad,
                                        Integer tiempoSesion) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        if (tiempoInactividad != null && tiempoInactividad < 0) {
            throw new IllegalArgumentException("El límite de inactividad no puede ser negativo.");
        }
        if (tiempoSesion != null && tiempoSesion < 0) {
            throw new IllegalArgumentException("El tiempo de sesión no puede ser negativo.");
        }
        dao.actualizarTiemposSesion(idUsuario, tiempoInactividad, tiempoSesion);
    }

    public void actualizarTurno(int idUsuario, Turno turno, LocalTime inicio, LocalTime fin)
            throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Seleccione un usuario.");
        }
        if (turno == null) {
            throw new IllegalArgumentException("Seleccione un turno.");
        }
        if (turno == Turno.PERSONALIZADO) {
            if (inicio == null || fin == null) {
                throw new IllegalArgumentException(
                        "Indique la hora de ingreso y salida del turno personalizado.");
            }
            if (inicio.equals(fin)) {
                throw new IllegalArgumentException(
                        "La hora de ingreso y salida del turno no pueden ser iguales.");
            }
        } else {
            inicio = null;
            fin = null;
        }
        dao.actualizarTurno(idUsuario, turno, inicio, fin);
    }

    /** Lee el valor general por defecto de inactividad (minutos). */
    public Integer obtenerTiempoInactividadDefault() throws SQLException {
        return dao.obtenerTiempoInactividadDefault();
    }

    /** Lee el valor general por defecto de tiempo total de sesión (minutos). */
    public Integer obtenerTiempoSesionDefault() throws SQLException {
        return dao.obtenerTiempoSesionDefault();
    }

    /** Guarda los valores generales por defecto en la tabla configuracion. */
    public void guardarTiemposDefault(Integer inactividad, Integer sesion) throws SQLException {
        if (inactividad < 0 || sesion < 0) {
            throw new IllegalArgumentException("Los tiempos no pueden ser negativos.");
        }
        dao.guardarTiemposDefault(inactividad, sesion);
    }

    /** Aplica los tiempos dados a TODOS los usuarios existentes en la BD. */
    public void aplicarTiemposATodos(int inactividad, int sesion) throws SQLException {
        if (inactividad < 0 || sesion < 0) {
            throw new IllegalArgumentException("Los tiempos no pueden ser negativos.");
        }
        dao.aplicarTiemposATodosUsuarios(inactividad, sesion);
    }

    private void protegerAdmin(Usuario usuario, Rol nuevoRol, boolean activo, Usuario actual)
            throws SQLException {
        if (actual != null && actual.getId() == usuario.getId() && !activo) {
            throw new IllegalArgumentException("No puede desactivar su propio usuario.");
        }
        boolean seguiráSiendoAdmin = nuevoRol == Rol.ADMIN && activo;
        if (usuario.getRol() == Rol.ADMIN && !seguiráSiendoAdmin
                && dao.contarAdminsActivos() <= 1) {
            throw new IllegalArgumentException(
                    "Debe quedar al menos un administrador activo en el sistema.");
        }
    }

    private String validarUsername(String username) {
        String valor = username == null ? "" : username.trim();
        if (!valor.matches(USUARIO_REGEX)) {
            throw new IllegalArgumentException(
                    "El usuario debe tener de 3 a 30 caracteres (letras, números, _, . o -).");
        }
        return valor;
    }

    private String validarClave(String clave, String confirmacion) {
        String valor = clave == null ? "" : clave;
        if (valor.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (confirmacion != null && !valor.equals(confirmacion)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
        return valor;
    }

    private String validarNombre(String nombre) {
        String valor = nombre == null ? "" : nombre.trim();
        if (valor.isEmpty() || valor.length() > 100) {
            throw new IllegalArgumentException("El nombre es obligatorio (máximo 100 caracteres).");
        }
        return valor;
    }

    private void validarRol(Rol rol) {
        if (rol == null || !rolesDisponibles().contains(rol)) {
            throw new IllegalArgumentException(
                    "El rol seleccionado no está habilitado en la base de datos.");
        }
    }
}
