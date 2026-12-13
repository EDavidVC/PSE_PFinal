package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.CategoriaDAO;
import pe.davidvelz.mmarket.dao.ProductoDAO;
import pe.davidvelz.mmarket.model.Categoria;
import pe.davidvelz.mmarket.model.Producto;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductoController {

    private final ProductoDAO dao = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    public List<Categoria> categoriasActivas() throws SQLException {
        return categoriaDAO.listar(false);
    }

    public List<Producto> listar(boolean incluirInactivos) throws SQLException {
        return dao.listar(incluirInactivos);
    }

    public List<Producto> buscar(String texto) throws SQLException {
        return dao.buscar(texto == null ? "" : texto);
    }

    public Producto buscarPorCodigo(String codigoBarras) throws SQLException {
        return dao.buscarPorCodigo(codigoBarras.trim());
    }

    public String siguienteCodigo() throws SQLException {
        return dao.siguienteCodigo();
    }

    public void guardar(String codigo, String nombre, Categoria categoria,
                        String precio, String stock) throws SQLException {
        String cod = codigo == null || codigo.trim().isEmpty()
                ? dao.siguienteCodigo() : codigo.trim();
        Producto producto = construir(0, cod, nombre, categoria, precio, stock, true);
        try {
            dao.insertar(producto);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Ya existe un producto con el código " + producto.getCodigoBarras(), e);
            }
            throw e;
        }
    }

    public void actualizar(int id, String codigo, String nombre, Categoria categoria,
                           String precio, String stock, boolean activo) throws SQLException {
        Producto producto = construir(id, codigo, nombre, categoria, precio, stock, activo);
        try {
            dao.actualizar(producto);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Ya existe un producto con el código " + producto.getCodigoBarras(), e);
            }
            throw e;
        }
    }

    public void darDeBaja(Producto producto) throws SQLException {
        if (producto == null) {
            throw new IllegalArgumentException("Seleccione un producto.");
        }
        dao.darDeBaja(producto.getId());
    }

    public void reactivar(Producto producto) throws SQLException {
        if (producto == null) {
            throw new IllegalArgumentException("Seleccione un producto.");
        }
        dao.reactivar(producto.getId());
    }

    private Producto construir(int id, String codigo, String nombre, Categoria categoria,
                               String precio, String stock, boolean activo) {
        String cod = codigo == null ? "" : codigo.trim();
        if (cod.isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        if (cod.length() > 30) {
            throw new IllegalArgumentException("El código no puede superar 30 caracteres.");
        }
        String nom = nombre == null ? "" : nombre.trim();
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (nom.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede superar 100 caracteres.");
        }
        if (categoria == null || categoria.getId() <= 0) {
            throw new IllegalArgumentException("Seleccione una categoría válida.");
        }
        BigDecimal prec;
        try {
            prec = new BigDecimal(precio == null ? "" : precio.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio debe ser un número, por ejemplo 12.50.", e);
        }
        if (prec.signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        if (prec.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("El precio solo admite dos decimales.");
        }
        int st;
        try {
            st = Integer.parseInt(stock == null ? "" : stock.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El stock debe ser un número entero.", e);
        }
        if (st < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        return new Producto(id, cod, nom, categoria, prec.setScale(2), st, activo);
    }
}
