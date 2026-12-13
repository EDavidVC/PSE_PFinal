package pe.davidvelz.mmarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Carrito {

    public static final BigDecimal TASA_IVA = new BigDecimal("0.16");

    private final List<ItemCarrito> items = new ArrayList<>();

    public void agregar(Producto producto, int cantidad) {
        validarCantidad(cantidad);
        if (!producto.isActivo()) {
            throw new IllegalArgumentException("El producto está dado de baja");
        }
        if (producto.getStock() <= 0) {
            throw new IllegalArgumentException("Sin stock disponible de " + producto.getNombre());
        }
        int nuevaCantidad = cantidadEnCarrito(producto.getId()) + cantidad;
        if (nuevaCantidad > producto.getStock()) {
            throw new IllegalArgumentException("Solo hay " + producto.getStock()
                    + " unidades de " + producto.getNombre());
        }
        ItemCarrito existente = buscarItem(producto.getId());
        if (existente == null) {
            items.add(new ItemCarrito(producto, cantidad));
        } else {
            existente.setCantidad(nuevaCantidad);
        }
    }

    public void cambiarCantidad(int idProducto, int cantidad) {
        validarCantidad(cantidad);
        ItemCarrito item = buscarItem(idProducto);
        if (item == null) {
            throw new IllegalArgumentException("El producto no está en el carrito");
        }
        if (cantidad > item.getProducto().getStock()) {
            throw new IllegalArgumentException("Solo hay " + item.getProducto().getStock()
                    + " unidades de " + item.getProducto().getNombre());
        }
        item.setCantidad(cantidad);
    }

    public int cantidadEnCarrito(int idProducto) {
        ItemCarrito item = buscarItem(idProducto);
        return item == null ? 0 : item.getCantidad();
    }

    public int disponible(Producto producto) {
        return producto.getStock() - cantidadEnCarrito(producto.getId());
    }

    private void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
    }

    public void quitar(int idProducto) {
        items.removeIf(item -> item.getProducto().getId() == idProducto);
    }

    public void limpiar() {
        items.clear();
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public List<ItemCarrito> getItems() {
        return Collections.unmodifiableList(items);
    }

    private ItemCarrito buscarItem(int idProducto) {
        for (ItemCarrito item : items) {
            if (item.getProducto().getId() == idProducto) {
                return item;
            }
        }
        return null;
    }

    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            total = total.add(item.getImporte());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getIgv() {
        return getSubtotal().multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return getSubtotal().add(getIgv()).setScale(2, RoundingMode.HALF_UP);
    }

    public int getUnidades() {
        return items.stream().mapToInt(ItemCarrito::getCantidad).sum();
    }
}
