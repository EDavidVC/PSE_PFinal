package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.ProductoController;
import pe.davidvelz.mmarket.model.Categoria;
import pe.davidvelz.mmarket.model.Producto;

import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelProducto extends JPanel implements PanelModulo {

    private static final int STOCK_BAJO = 5;
    private static final Color COLOR_ALERTA = new Color(255, 110, 110);
    private static final int COLUMNA_STOCK = 5;

    private final ProductoController controlador = new ProductoController();
    private final JTextField txtCodigo = new JTextField(14);
    private final JLabel lblSugerenciaCodigo = new JLabel();
    private final JTextField txtNombre = new JTextField(24);
    private final JComboBox<Categoria> cboCategoria = new JComboBox<>();
    private final JTextField txtPrecio = new JTextField(10);
    private final JTextField txtStock = new JTextField(8);
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private final JTextField txtBuscar = new JTextField(20);

    private final DefaultTableModel modelo = UiUtil.modelo(
            "ID", "Código", "Nombre", "Categoría", "Precio", "Stock", "Estado");
    private final JTable tabla = UiUtil.tabla(modelo);

    private final JButton btnNuevo = new JButton("Nuevo");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnCancelar = new JButton("Cancelar");
    private final JButton btnModificar = new JButton("Modificar");
    private final JButton btnBaja = new JButton("Dar de baja");
    private final JButton btnReactivar = new JButton("Reactivar");
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnTodos = new JButton("Ver todos");
    private final JButton btnSalir = new JButton("Volver al inicio");

    private List<Producto> productos = new ArrayList<>();
    private Producto seleccionado;
    private boolean editando;
    private boolean nuevoRegistro;

    private final Navegador nav;

    public PanelProducto(Navegador nav) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        lblSugerenciaCodigo.setFont(lblSugerenciaCodigo.getFont().deriveFont(Font.ITALIC, 11f));
        lblSugerenciaCodigo.setForeground(Estilo.PRIMARIO_CLARO);
        lblSugerenciaCodigo.setPreferredSize(new Dimension(280, 16));
        tabla.getColumnModel().getColumn(COLUMNA_STOCK).setCellRenderer(new StockRenderer());
        setLayout(new BorderLayout());
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
        cargarCategorias();
        recargar();
        estadoInicial();
        // Estilos de campos y botones
        UiUtil.estiloCampoTexto(txtCodigo);
        UiUtil.estiloCampoTexto(txtNombre);
        UiUtil.estiloCampoTexto(txtPrecio);
        UiUtil.estiloCampoTexto(txtStock);
        UiUtil.estiloCampoTexto(txtBuscar);
        UiUtil.estiloCombo(cboCategoria);
        UiUtil.estiloCheck(chkActivo);
        UiUtil.estiloBotonPrimario(btnGuardar);
        UiUtil.estiloBotonSecundario(btnNuevo);
        UiUtil.estiloBotonSecundario(btnCancelar);
        UiUtil.estiloBotonSecundario(btnModificar);
        UiUtil.estiloBotonPeligro(btnBaja);
        UiUtil.estiloBotonExito(btnReactivar);
        UiUtil.estiloBotonSecundario(btnBuscar);
        UiUtil.estiloBotonSecundario(btnTodos);
        UiUtil.estiloBotonSecundario(btnSalir);
    }

    @Override
    public void alMostrar() {
        cargarCategorias();
        recargar();
        estadoInicial();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("MANTENIMIENTO DE PRODUCTOS", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Estilo.FONDO_TARJETA);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(formulario, gbc, 0, "Código:", txtCodigo);
        UiUtil.agregarFila(formulario, gbc, 1, "", lblSugerenciaCodigo);
        UiUtil.agregarFila(formulario, gbc, 2, "Nombre:", txtNombre);
        UiUtil.agregarFila(formulario, gbc, 3, "Categoría:", cboCategoria);
        UiUtil.agregarFila(formulario, gbc, 4, "Precio (S/):", txtPrecio);
        UiUtil.agregarFila(formulario, gbc, 5, "Stock:", txtStock);
        UiUtil.agregarFila(formulario, gbc, 6, "Estado:", chkActivo);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        busqueda.setBackground(Estilo.FONDO_TARJETA);
        busqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        busqueda.add(new JLabel("Buscar:"));
        busqueda.add(txtBuscar);
        busqueda.add(btnBuscar);
        busqueda.add(btnTodos);

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        formPanel.setBackground(Estilo.FONDO_TARJETA);
        formPanel.add(formulario, BorderLayout.NORTH);
        formPanel.add(busqueda, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilo.FONDO_PANEL);
        centro.add(formPanel, BorderLayout.NORTH);
        centro.add(UiUtil.scroll(tabla), BorderLayout.CENTER);
        principal.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        botones.setBackground(Estilo.FONDO_TARJETA);
        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnCancelar);
        botones.add(btnModificar);
        botones.add(btnBaja);
        botones.add(btnReactivar);
        botones.add(btnSalir);

        JPanel sur = new JPanel(new BorderLayout(4, 4));
        sur.setBackground(Estilo.FONDO_PANEL);
        sur.add(botones, BorderLayout.SOUTH);
        principal.add(sur, BorderLayout.SOUTH);
        return principal;
    }

    private void registrarEventos() {
        btnNuevo.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> cancelar());
        btnModificar.addActionListener(e -> modificar());
        btnBaja.addActionListener(e -> cambiarEstado(false));
        btnReactivar.addActionListener(e -> cambiarEstado(true));
        btnBuscar.addActionListener(e -> buscar());
        txtBuscar.addActionListener(e -> buscar());
        btnTodos.addActionListener(e -> recargar());
        btnSalir.addActionListener(e -> salir());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarFila();
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && !editando) {
                    modificar();
                }
            }
        });
    }

    private void cargarCategorias() {
        cboCategoria.removeAllItems();
        cboCategoria.addItem(new Categoria(0, "-- Seleccione --"));
        try {
            for (Categoria c : controlador.categoriasActivas()) {
                cboCategoria.addItem(c);
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar las categorías", e);
        }
    }

    private void recargar() {
        modelo.setRowCount(0);
        try {
            productos = controlador.listar(true);
            llenarTabla(productos);
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar los productos", e);
        }
    }

    private void buscar() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            recargar();
            return;
        }
        try {
            productos = controlador.buscar(texto);
            llenarTabla(productos);
            if (productos.isEmpty()) {
                UiUtil.informar(this, "No se encontraron productos con '" + texto + "'.");
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo realizar la búsqueda", e);
        }
    }

    private void llenarTabla(List<Producto> lista) {
        modelo.setRowCount(0);
        for (Producto p : lista) {
            modelo.addRow(new Object[]{p.getId(), p.getCodigoBarras(), p.getNombre(),
                    p.getCategoria().getNombre(), UiUtil.money(p.getPrecio()), p.getStock(),
                    p.isActivo() ? "Activo" : "Inactivo"});
        }
    }

    private void estadoInicial() {
        editando = false;
        lblSugerenciaCodigo.setText("");
        txtCodigo.setEnabled(false);
        txtNombre.setEnabled(false);
        cboCategoria.setEnabled(false);
        txtPrecio.setEnabled(false);
        txtStock.setEnabled(false);
        chkActivo.setEnabled(false);
        btnNuevo.setEnabled(true);
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        btnSalir.setEnabled(true);
        btnModificar.setEnabled(seleccionado != null);
        btnBaja.setEnabled(seleccionado != null && seleccionado.isActivo());
        btnReactivar.setEnabled(seleccionado != null && !seleccionado.isActivo());
        tabla.setEnabled(true);
    }

    private void estadoEdicion() {
        editando = true;
        txtCodigo.setEnabled(true);
        txtNombre.setEnabled(true);
        cboCategoria.setEnabled(true);
        txtPrecio.setEnabled(true);
        txtStock.setEnabled(true);
        chkActivo.setEnabled(true);
        btnNuevo.setEnabled(false);
        btnGuardar.setEnabled(true);
        btnCancelar.setEnabled(true);
        btnModificar.setEnabled(false);
        btnBaja.setEnabled(false);
        btnReactivar.setEnabled(false);
        btnSalir.setEnabled(false);
        tabla.setEnabled(false);
        txtCodigo.requestFocus();
    }

    private void seleccionarFila() {
        int fila = UiUtil.filaModelo(tabla);
        if (editando || fila < 0) {
            return;
        }
        int id = (int) modelo.getValueAt(fila, 0);
        seleccionado = productos.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
        btnModificar.setEnabled(seleccionado != null);
        btnBaja.setEnabled(seleccionado != null && seleccionado.isActivo());
        btnReactivar.setEnabled(seleccionado != null && !seleccionado.isActivo());
    }

    private void nuevo() {
        seleccionado = null;
        nuevoRegistro = true;
        try {
            String sugerido = controlador.siguienteCodigo();
            txtCodigo.setText(sugerido);
            lblSugerenciaCodigo.setText("Código asignado automáticamente: " + sugerido
                    + " (puede escribir otro)");
        } catch (SQLException e) {
            txtCodigo.setText("");
            lblSugerenciaCodigo.setText("El código se generará al guardar.");
        }
        txtNombre.setText("");
        cboCategoria.setSelectedIndex(0);
        txtPrecio.setText("");
        txtStock.setText("0");
        chkActivo.setSelected(true);
        estadoEdicion();
        txtNombre.requestFocus();
    }

    private void modificar() {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un producto de la tabla.");
            return;
        }
        nuevoRegistro = false;
        lblSugerenciaCodigo.setText("");
        txtCodigo.setText(seleccionado.getCodigoBarras());
        txtNombre.setText(seleccionado.getNombre());
        seleccionarCategoria(seleccionado.getCategoria());
        txtPrecio.setText(seleccionado.getPrecio().toPlainString());
        txtStock.setText(String.valueOf(seleccionado.getStock()));
        chkActivo.setSelected(seleccionado.isActivo());
        estadoEdicion();
    }

    private void seleccionarCategoria(Categoria categoria) {
        for (int i = 0; i < cboCategoria.getItemCount(); i++) {
            if (cboCategoria.getItemAt(i).getId() == categoria.getId()) {
                cboCategoria.setSelectedIndex(i);
                return;
            }
        }
        cboCategoria.addItem(categoria);
        cboCategoria.setSelectedIndex(cboCategoria.getItemCount() - 1);
    }

    private void guardar() {
        Categoria categoria = cboCategoria.getItemAt(cboCategoria.getSelectedIndex());
        try {
            if (nuevoRegistro) {
                controlador.guardar(txtCodigo.getText(), txtNombre.getText(), categoria,
                        txtPrecio.getText(), txtStock.getText());
            } else {
                controlador.actualizar(seleccionado.getId(), txtCodigo.getText(), txtNombre.getText(),
                        categoria, txtPrecio.getText(), txtStock.getText(), chkActivo.isSelected());
            }
            recargar();
            seleccionado = null;
            estadoInicial();
            UiUtil.informar(this, "Producto guardado correctamente.");
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo guardar el producto", e);
        }
    }

    private void cambiarEstado(boolean activar) {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un producto de la tabla.");
            return;
        }
        String accion = activar ? "reactivar" : "dar de baja";
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea " + accion + " el producto '" + seleccionado.getNombre() + "'?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (activar) {
                controlador.reactivar(seleccionado);
            } else {
                controlador.darDeBaja(seleccionado);
            }
            recargar();
            seleccionado = null;
            estadoInicial();
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo cambiar el estado", e);
        }
    }

    private void cancelar() {
        if (editando) {
            int opcion = JOptionPane.showConfirmDialog(this,
                    "¿Descartar los cambios?", "Cancelar", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
        }
        estadoInicial();
    }

    private void salir() {
        if (editando) {
            int opcion = JOptionPane.showConfirmDialog(this,
                    "Hay cambios sin guardar. ¿Desea salir?", "Salir", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
        }
        nav.abrir("INICIO");
    }

    private static class StockRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                                                       boolean seleccionado, boolean conFoco,
                                                       int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionado, conFoco, fila, columna);
            int stock = valor instanceof Number numero ? numero.intValue() : -1;
            boolean bajo = stock >= 0 && stock < STOCK_BAJO;
            if (bajo) {
                setText("⚠ " + stock);
                setToolTipText("Stock bajo: menos de " + STOCK_BAJO + " unidades");
                if (!seleccionado) {
                    setForeground(COLOR_ALERTA);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
            } else {
                setToolTipText(null);
                setFont(tabla.getFont());
                if (!seleccionado) {
                    setForeground(tabla.getForeground());
                }
            }
            return this;
        }
    }
}
