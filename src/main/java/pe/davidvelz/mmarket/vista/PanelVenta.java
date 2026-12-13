package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.BoletaController;
import pe.davidvelz.mmarket.controlador.VentaController;
import pe.davidvelz.mmarket.model.Carrito;
import pe.davidvelz.mmarket.model.Cliente;
import pe.davidvelz.mmarket.model.ItemCarrito;
import pe.davidvelz.mmarket.model.Producto;
import pe.davidvelz.mmarket.model.StockInsuficienteException;
import pe.davidvelz.mmarket.model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import pe.davidvelz.mmarket.vista.Estilo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PanelVenta extends JPanel implements PanelModulo {

    private final VentaController controlador = new VentaController();
    private final Carrito carrito = new Carrito();
    private final Usuario usuario;

    private final JTextField txtCodigo = new JTextField(20);
    private final JLabel lblSugerencia = new JLabel();
    private List<Producto> catalogo = new ArrayList<>();
    private List<Producto> coincidencias = new ArrayList<>();

    private final JComboBox<Cliente> cboCliente = new JComboBox<>();
    private final JTextField txtCliente = (JTextField) cboCliente.getEditor().getEditorComponent();
    private List<Cliente> clientes = new ArrayList<>();
    private boolean filtrandoClientes;

    private final JTextField txtCantidad = new JTextField("1", 6);

    private final DefaultTableModel modelo = UiUtil.modelo(
            "Código", "Producto", "Cant.", "P. Unit.", "Importe");
    private final JTable tabla = UiUtil.tabla(modelo);

    private final JLabel lblSubtotal = new JLabel(UiUtil.money(null));
    private final JLabel lblIgv = new JLabel(UiUtil.money(null));
    private final JLabel lblTotal = new JLabel(UiUtil.money(null));

    private final JButton btnAgregar = new JButton("Agregar al carrito");
    private final JButton btnCambiar = new JButton("Cambiar cantidad");
    private final JButton btnQuitar = new JButton("Quitar renglón");
    private final JButton btnConfirmar = new JButton("Confirmar venta");
    private final JButton btnLimpiar = new JButton("Limpiar carrito");
    private final JButton btnSalir = new JButton("Volver al inicio");

    private final Navegador nav;

    public PanelVenta(Navegador nav) {
        this.nav = nav;
        this.usuario = nav.getUsuario();
        lblSugerencia.setFont(lblSugerencia.getFont().deriveFont(Font.ITALIC, 11f));
        lblSugerencia.setForeground(Estilo.PRIMARIO);
        lblSugerencia.setPreferredSize(new Dimension(280, 18));
        cboCliente.setEditable(true);
        cboCliente.setRenderer(new ClienteCellRenderer());
        txtCliente.setColumns(18);
        UiUtil.estiloCampoTexto(txtCodigo);
        UiUtil.estiloCampoTexto(txtCantidad);
        UiUtil.estiloCampoTexto(txtCliente);
        UiUtil.estiloComboBase(cboCliente);
        setLayout(new BorderLayout());
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
        cargarClientes();
        cargarCatalogo();
        actualizarCarrito();
        // Estilos de botones
        UiUtil.estiloBotonPrimario(btnAgregar);
        UiUtil.estiloBotonSecundario(btnCambiar);
        UiUtil.estiloBotonSecundario(btnQuitar);
        UiUtil.estiloBotonExito(btnConfirmar);
        UiUtil.estiloBotonSecundario(btnLimpiar);
        UiUtil.estiloBotonSecundario(btnSalir);
    }

    @Override
    public void alMostrar() {
        cargarClientes();
        cargarCatalogo();
        actualizarCarrito();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("REGISTRO DE VENTA", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setBackground(Estilo.FONDO_TARJETA);
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(datos, gbc, 0, "Código o Nombre:", txtCodigo);
        UiUtil.agregarFila(datos, gbc, 1, "", lblSugerencia);
        UiUtil.agregarFila(datos, gbc, 2, "Cliente (ID o nombre):", cboCliente);
        UiUtil.agregarFila(datos, gbc, 3, "Cantidad:", txtCantidad);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        acciones.setBackground(Estilo.FONDO_TARJETA);
        acciones.add(btnAgregar);
        acciones.add(btnCambiar);
        acciones.add(btnQuitar);

        JPanel datosPanel = new JPanel(new BorderLayout(8, 8));
        datosPanel.setBackground(Estilo.FONDO_TARJETA);
        datosPanel.add(datos, BorderLayout.NORTH);
        datosPanel.add(acciones, BorderLayout.SOUTH);

        JPanel carritoPanel = new JPanel(new BorderLayout(6, 6));
        carritoPanel.setBackground(Estilo.FONDO_TARJETA);
        carritoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        carritoPanel.add(acciones, BorderLayout.NORTH);
        carritoPanel.add(UiUtil.scroll(tabla), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilo.FONDO_PANEL);
        centro.add(datosPanel, BorderLayout.NORTH);
        centro.add(carritoPanel, BorderLayout.CENTER);
        principal.add(centro, BorderLayout.CENTER);

        JPanel resumen = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        resumen.setBackground(Estilo.FONDO_TARJETA);
        resumen.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        resumen.add(new JLabel("Subtotal:"));
        lblSubtotal.setFont(Estilo.fuente(13f, true));
        lblSubtotal.setForeground(Estilo.TEXTO_BLANCO);
        resumen.add(lblSubtotal);
        resumen.add(new JLabel("IVA (16%):"));
        lblIgv.setFont(Estilo.fuente(13f, true));
        lblIgv.setForeground(Estilo.TEXTO_BLANCO);
        resumen.add(lblIgv);
        JLabel etiquetaTotal = new JLabel("TOTAL:");
        etiquetaTotal.setFont(Estilo.fuente(14f, true));
        etiquetaTotal.setForeground(Estilo.TEXTO_GRIS_CLARO);
        resumen.add(etiquetaTotal);
        lblTotal.setFont(Estilo.fuente(16f, true));
        lblTotal.setForeground(Estilo.PRIMARIO_CLARO);
        resumen.add(lblTotal);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        botones.setBackground(Estilo.FONDO_TARJETA);
        botones.add(btnConfirmar);
        botones.add(btnLimpiar);
        botones.add(btnSalir);

        JPanel sur = new JPanel(new BorderLayout(4, 4));
        sur.setBackground(Estilo.FONDO_PANEL);
        sur.add(resumen, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);
        principal.add(sur, BorderLayout.SOUTH);
        return principal;
    }

    private void registrarEventos() {
        btnAgregar.addActionListener(e -> agregar());
        txtCodigo.addActionListener(e -> agregar());
        txtCodigo.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarSugerencia(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarSugerencia(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarSugerencia(); }
        });
        txtCliente.getDocument().addDocumentListener(new DocumentListener() {
            private void programar() {
                if (!filtrandoClientes) {
                    SwingUtilities.invokeLater(PanelVenta.this::filtrarClientes);
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { programar(); }
            @Override public void removeUpdate(DocumentEvent e) { programar(); }
            @Override public void changedUpdate(DocumentEvent e) { programar(); }
        });
        btnCambiar.addActionListener(e -> cambiarCantidad());
        btnQuitar.addActionListener(e -> quitar());
        btnConfirmar.addActionListener(e -> confirmar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnSalir.addActionListener(e -> salir());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = UiUtil.filaModelo(tabla);
                if (fila >= 0 && fila < carrito.getItems().size()) {
                    txtCantidad.setText(String.valueOf(carrito.getItems().get(fila).getCantidad()));
                }
            }
        });
    }

    private void cargarClientes() {
        try {
            clientes = controlador.clientesActivos();
        } catch (SQLException e) {
            clientes = new ArrayList<>();
            UiUtil.errorBD(this, "No se pudieron cargar los clientes", e);
        }
        filtrandoClientes = true;
        cboCliente.removeAllItems();
        Cliente publico = null;
        for (Cliente c : clientes) {
            cboCliente.addItem(c);
            if (c.esPublicoGeneral()) {
                publico = c;
            }
        }
        if (publico == null && !clientes.isEmpty()) {
            publico = clientes.get(0);
        }
        if (publico != null) {
            cboCliente.setSelectedItem(publico);
        }
        txtCliente.setText(publico == null ? "" : publico.getNombre());
        filtrandoClientes = false;
    }

    private void filtrarClientes() {
        if (filtrandoClientes) {
            return;
        }
        filtrandoClientes = true;
        String texto = txtCliente.getText().trim();
        String busqueda = texto.toLowerCase(Locale.ROOT);
        cboCliente.removeAllItems();
        int coincidencias = 0;
        for (Cliente c : clientes) {
            if (busqueda.isEmpty()
                    || c.getNombre().toLowerCase(Locale.ROOT).contains(busqueda)
                    || String.valueOf(c.getId()).contains(busqueda)
                    || (!c.getRucDni().isEmpty()
                        && c.getRucDni().toLowerCase(Locale.ROOT).contains(busqueda))) {
                cboCliente.addItem(c);
                coincidencias++;
            }
        }
        txtCliente.setText(texto);
        filtrandoClientes = false;

        if (!GraphicsEnvironment.isHeadless() && coincidencias > 0 && !busqueda.isEmpty()) {
            cboCliente.showPopup();
        } else {
            cboCliente.hidePopup();
        }
    }

    private Cliente clienteSeleccionado() {
        Cliente seleccionado = (Cliente) cboCliente.getSelectedItem();
        String texto = txtCliente.getText().trim();
        if (seleccionado != null && texto.equalsIgnoreCase(seleccionado.getNombre())) {
            return seleccionado;
        }
        try {
            int id = Integer.parseInt(texto);
            for (Cliente c : clientes) {
                if (c.getId() == id) {
                    return c;
                }
            }
        } catch (NumberFormatException ignorado) {
        }
        for (Cliente c : clientes) {
            if (c.getNombre().equalsIgnoreCase(texto)) {
                return c;
            }
        }
        return cboCliente.getItemCount() == 1 ? cboCliente.getItemAt(0) : null;
    }

    private void cargarCatalogo() {
        try {
            catalogo = controlador.buscarProductos("");
        } catch (SQLException e) {
            catalogo = new ArrayList<>();
            UiUtil.errorBD(this, "No se pudo cargar el catálogo de productos", e);
        }
        actualizarSugerencia();
    }

    private void actualizarSugerencia() {
        String texto = txtCodigo.getText().trim().toLowerCase(Locale.ROOT);
        coincidencias = new ArrayList<>();
        lblSugerencia.setText("");
        if (texto.isEmpty()) {
            return;
        }
        for (Producto producto : catalogo) {
            if (producto.getNombre().toLowerCase(Locale.ROOT).contains(texto)
                    || producto.getCodigoBarras().toLowerCase(Locale.ROOT).contains(texto)) {
                coincidencias.add(producto);
            }
        }
        if (coincidencias.size() == 1) {
            Producto producto = coincidencias.get(0);
            lblSugerencia.setText("→ " + producto.getCodigoBarras() + " - " + producto.getNombre());
        }
    }

    private int leerCantidad() {
        String texto = txtCantidad.getText().trim();
        if (texto.isEmpty()) {
            return 1;
        }
        try {
            int cantidad = Integer.parseInt(texto);
            if (cantidad <= 0) {
                throw new NumberFormatException();
            }
            return cantidad;
        } catch (NumberFormatException e) {
            UiUtil.advertir(this, "La cantidad debe ser un número entero mayor a cero.");
            return -1;
        }
    }

    private void agregar() {
        try {
            String texto = txtCodigo.getText().trim();
            if (texto.isEmpty()) {
                UiUtil.advertir(this, "Ingrese el código o el nombre del producto.");
                return;
            }
            int cantidad = leerCantidad();
            if (cantidad < 1) {
                return;
            }
            Producto producto = controlador.buscarProducto(texto);
            if (producto == null) {
                if (coincidencias.size() == 1) {
                    producto = coincidencias.get(0);
                } else if (coincidencias.size() > 1) {
                    UiUtil.advertir(this, "Hay " + coincidencias.size()
                            + " productos coincidentes. Escriba el código exacto o el nombre completo.");
                    return;
                } else {
                    UiUtil.advertir(this, "No existe un producto con ese código o nombre.");
                    return;
                }
            }
            if (!producto.isActivo()) {
                UiUtil.advertir(this, "El producto está dado de baja.");
                return;
            }

            int disponible = carrito.disponible(producto);
            if (cantidad > disponible) {
                UiUtil.advertir(this, "Stock insuficiente: solo hay " + disponible
                        + " unidades disponibles de " + producto.getNombre() + ".");
                return;
            }
            carrito.agregar(producto, cantidad);
            txtCodigo.setText("");
            txtCantidad.setText("1");
            actualizarCarrito();
            txtCodigo.requestFocus();
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo buscar el producto", e);
        }
    }

    private void cambiarCantidad() {
        int fila = UiUtil.filaModelo(tabla);
        if (fila < 0 && carrito.getItems().size() == 1) {
            fila = 0;
        }
        if (fila < 0 || fila >= carrito.getItems().size()) {
            UiUtil.advertir(this, "Seleccione un renglón del carrito.");
            return;
        }
        int cantidad = leerCantidad();
        if (cantidad < 1) {
            return;
        }
        try {
            ItemCarrito item = carrito.getItems().get(fila);
            carrito.cambiarCantidad(item.getProducto().getId(), cantidad);
            modelo.setValueAt(cantidad, fila, 2);
            modelo.setValueAt(UiUtil.money(item.getImporte()), fila, 4);
            txtCantidad.setText(String.valueOf(cantidad));
            actualizarTotales();
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        }
    }

    private void quitar() {
        int fila = UiUtil.filaModelo(tabla);
        if (fila < 0) {
            UiUtil.advertir(this, "Seleccione un renglón del carrito.");
            return;
        }
        carrito.quitar(carrito.getItems().get(fila).getProducto().getId());
        actualizarCarrito();
    }

    private void confirmar() {
        if (carrito.estaVacio()) {
            UiUtil.advertir(this, "El carrito está vacío.");
            return;
        }
        Cliente cliente = clienteSeleccionado();
        if (cliente == null) {
            UiUtil.advertir(this,
                    "Seleccione un cliente de la lista o escriba su ID/nombre exacto.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Confirmar venta por " + UiUtil.money(carrito.getTotal()) + " para "
                + cliente.getNombre() + "?", "Confirmar venta", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int idVenta = controlador.confirmarVenta(cliente.getId(), usuario.getId(), carrito);
            String numero = BoletaController.numeroBoleta(idVenta);
            UiUtil.informar(this, "Venta registrada correctamente.\nBoleta: " + numero);
            carrito.limpiar();
            actualizarCarrito();
            nav.abrirBoleta(numero);
        } catch (StockInsuficienteException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo registrar la venta", e);
        }
    }

    private void limpiar() {
        if (!carrito.estaVacio()) {
            int opcion = JOptionPane.showConfirmDialog(this,
                    "¿Vaciar el carrito?", "Limpiar", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
        }
        carrito.limpiar();
        actualizarCarrito();
    }

    private void actualizarCarrito() {
        modelo.setRowCount(0);
        for (ItemCarrito item : carrito.getItems()) {
            modelo.addRow(new Object[]{
                    item.getProducto().getCodigoBarras(),
                    item.getProducto().getNombre(),
                    item.getCantidad(),
                    UiUtil.money(item.getProducto().getPrecio()),
                    UiUtil.money(item.getImporte())});
        }
        actualizarTotales();
    }

    private void actualizarTotales() {
        lblSubtotal.setText(UiUtil.money(carrito.getSubtotal()));
        lblIgv.setText(UiUtil.money(carrito.getIgv()));
        lblTotal.setText(UiUtil.money(carrito.getTotal()));

        boolean vacio = carrito.estaVacio();
        btnConfirmar.setEnabled(!vacio);
        btnLimpiar.setEnabled(!vacio);
        btnCambiar.setEnabled(!vacio);
        btnQuitar.setEnabled(!vacio);
        if (vacio) {
            txtCantidad.setText("1");
        }
    }

    private void salir() {
        if (!carrito.estaVacio()) {
            int opcion = JOptionPane.showConfirmDialog(this,
                    "Hay productos en el carrito. ¿Desea salir sin vender?",
                    "Salir", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
        }
        nav.abrir("INICIO");
    }

    private static class ClienteCellRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Cliente cliente) {
                setText(cliente.getId() + " - " + cliente.getNombre());
            }
            setOpaque(true);
            setBorder(new EmptyBorder(4, 8, 4, 8));
            if (isSelected) {
                setBackground(Estilo.PRIMARIO);
                setForeground(Estilo.TEXTO_BLANCO);
            } else {
                setBackground(Estilo.FONDO_CAMPO);
                setForeground(Estilo.TEXTO_GRIS_CLARO);
            }
            return this;
        }
    }
}
