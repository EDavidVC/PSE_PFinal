package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.CategoriaDAO;
import pe.davidvelz.mmarket.model.Categoria;

import java.sql.SQLException;
import java.util.List;

public class CategoriaController {

    private final CategoriaDAO dao = new CategoriaDAO();

    public List<Categoria> listar(boolean incluirInactivas) throws SQLException {
        return dao.listar(incluirInactivas);
    }

    public void guardar(String nombre) throws SQLException {
        String valor = validarNombre(nombre);
        try {
            dao.insertar(valor);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe una categoría con ese nombre.", e);
            }
            throw e;
        }
    }

    public void actualizar(Categoria categoria, String nombre) throws SQLException {
        if (categoria == null) {
            throw new IllegalArgumentException("Seleccione una categoría.");
        }
        String valor = validarNombre(nombre);
        try {
            dao.actualizar(new Categoria(categoria.getId(), valor, categoria.isActivo()));
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe una categoría con ese nombre.", e);
            }
            throw e;
        }
    }

    public void darDeBaja(Categoria categoria) throws SQLException {
        if (categoria == null) {
            throw new IllegalArgumentException("Seleccione una categoría.");
        }
        dao.darDeBaja(categoria.getId());
    }

    public void reactivar(Categoria categoria) throws SQLException {
        if (categoria == null) {
            throw new IllegalArgumentException("Seleccione una categoría.");
        }
        dao.reactivar(categoria.getId());
    }

    private String validarNombre(String nombre) {
        String valor = nombre == null ? "" : nombre.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        if (valor.length() > 50) {
            throw new IllegalArgumentException("El nombre no puede superar 50 caracteres.");
        }
        return valor;
    }
}
