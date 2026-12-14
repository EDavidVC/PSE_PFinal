package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.PermisoDAO;
import pe.davidvelz.mmarket.model.Modulo;
import pe.davidvelz.mmarket.model.Rol;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class Seguridad {

    public enum ModuloSistema {
        INICIO("INICIO"),
        VENTAS("VENTAS"),
        CLIENTES("CLIENTES"),
        CATEGORIAS("CATEGORIAS"),
        PRODUCTOS("PRODUCTOS"),
        BOLETA("BOLETA"),
        CAJA("CAJA"),
        USUARIOS("USUARIOS");

        private final String codigo;

        ModuloSistema(String codigo) {
            this.codigo = codigo;
        }

        public String getCodigo() {
            return codigo;
        }

        public static ModuloSistema fromCodigo(String codigo) {
            for (ModuloSistema m : values()) {
                if (m.codigo.equalsIgnoreCase(codigo == null ? "" : codigo.trim())) {
                    return m;
                }
            }
            throw new IllegalArgumentException("Módulo desconocido: " + codigo);
        }
    }

    public static ModuloSistema modulo(String codigo) {
        return ModuloSistema.fromCodigo(codigo);
    }

    private static volatile Map<String, Set<String>> permisos = Map.of();
    private static volatile List<Modulo> catalogo = List.of();
    private static volatile List<String> roles = List.of();

    private Seguridad() {
    }

    public static synchronized void recargar() throws java.sql.SQLException {
        PermisoDAO dao = new PermisoDAO();
        permisos = dao.cargarPermisos();
        catalogo = dao.listarModulos();
        roles = dao.rolesActivos();
    }

    public static synchronized void usarPredeterminados() {
        Map<String, Set<String>> mapa = new java.util.HashMap<>();
        mapa.put("ADMIN", EnumSet.allOf(ModuloSistema.class).stream()
                .map(ModuloSistema::getCodigo).collect(Collectors.toCollection(LinkedHashSet::new)));
        mapa.put("CAJERO", Set.of("INICIO", "VENTAS", "CLIENTES", "CAJA"));
        permisos = mapa;
        catalogo = List.of(
                new Modulo("INICIO", "Inicio", "Panel de acciones"),
                new Modulo("VENTAS", "Ventas", "Carrito y cobro"),
                new Modulo("CLIENTES", "Clientes", "Mantenimiento"),
                new Modulo("CATEGORIAS", "Categorías", "Mantenimiento"),
                new Modulo("PRODUCTOS", "Productos", "Mantenimiento"),
                new Modulo("BOLETA", "Boleta", "Consulta e impresión"),
                new Modulo("CAJA", "Cierre de caja", "Cierre de turno e informe de ventas"),
                new Modulo("USUARIOS", "Usuarios", "Administración"));
        roles = List.of("ADMIN", "CAJERO");
    }

    private static void asegurarCargado() {
        if (!permisos.isEmpty()) {
            return;
        }
        try {
            recargar();
        } catch (java.sql.SQLException e) {
            usarPredeterminados();
        }
    }

    public static boolean tieneAcceso(Rol rol, ModuloSistema modulo) {
        if (rol == null || modulo == null) {
            return false;
        }
        asegurarCargado();
        Set<String> delRol = permisos.get(rol.name());
        return delRol != null && delRol.contains(modulo.getCodigo());
    }

    public static List<Modulo> modulosAutorizados(Rol rol) {
        asegurarCargado();
        List<Modulo> lista = new ArrayList<>();
        for (Modulo m : catalogo) {
            if (tieneAcceso(rol, ModuloSistema.fromCodigo(m.getCodigo()))) {
                lista.add(m);
            }
        }
        return lista;
    }

    public static List<Modulo> modulosDisponibles() {
        asegurarCargado();
        return Collections.unmodifiableList(catalogo);
    }

    public static List<Rol> rolesActivos() {
        asegurarCargado();
        List<Rol> lista = new ArrayList<>();
        for (String nombre : roles) {
            try {
                lista.add(Rol.valueOf(nombre.trim().toUpperCase()));
            } catch (IllegalArgumentException ignorado) {
            }
        }
        return lista;
    }

    public static Set<String> permisosDe(Rol rol) {
        asegurarCargado();
        Set<String> delRol = permisos.get(rol.name());
        return delRol == null ? Set.of() : Collections.unmodifiableSet(delRol);
    }

    public static void guardarPermisos(Rol rol, Collection<String> codigos) throws java.sql.SQLException {
        if (rol == null) {
            throw new IllegalArgumentException("Seleccione un rol.");
        }
        new PermisoDAO().reemplazarPermisos(rol.name(), codigos);
        recargar();
    }

    public static void verificar(Rol rol, ModuloSistema modulo) {
        if (!tieneAcceso(rol, modulo)) {
            throw new SecurityException("Su rol no tiene acceso al módulo " + modulo.getCodigo());
        }
    }
}
