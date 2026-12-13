package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.BoletaController;
import pe.davidvelz.mmarket.model.Boleta;
import pe.davidvelz.mmarket.model.DetalleVenta;

import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class PanelBoleta extends JPanel implements PanelModulo {

    private final BoletaController controlador = new BoletaController();
    private final JTextField txtNumero = new JTextField(14);
    private final JComboBox<String> cboUltimas = new JComboBox<>();

    private final DefaultTableModel modelo = UiUtil.modelo(
            "Producto", "Cant.", "P. Unit.", "Importe");
    private final JTable tabla = UiUtil.tabla(modelo);
    private final JTextArea txaBoleta = new JTextArea(12, 48);

    private final JLabel lblSubtotal = new JLabel(UiUtil.money(null));
    private final JLabel lblIgv = new JLabel(UiUtil.money(null));
    private final JLabel lblTotal = new JLabel(UiUtil.money(null));

    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnGuardar = new JButton("Guardar boleta (.txt)");
    private final JButton btnCerrar = new JButton("Volver al inicio");

    private Boleta boletaActual;
    private final Navegador nav;

    public PanelBoleta(Navegador nav) {
        this(nav, null);
    }

    public PanelBoleta(Navegador nav, String numero) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        setLayout(new BorderLayout());
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
        cargarUltimas();
        if (numero != null && !numero.isBlank()) {
            cargar(numero);
        }
        // Estilos de componentes
        UiUtil.estiloCampoTexto(txtNumero);
        UiUtil.estiloCombo(cboUltimas);
        UiUtil.estiloBotonPrimario(btnGuardar);
        UiUtil.estiloBotonSecundario(btnBuscar);
        UiUtil.estiloBotonSecundario(btnCerrar);
    }

    @Override
    public void alMostrar() {
        cargarUltimas();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("MÓDULO DE BOLETA", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        busqueda.setBackground(Estilo.FONDO_TARJETA);
        busqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        busqueda.add(new JLabel("Número:"));
        busqueda.add(txtNumero);
        busqueda.add(btnBuscar);
        busqueda.add(new JLabel("Últimas:"));
        busqueda.add(cboUltimas);
        principal.add(busqueda, BorderLayout.NORTH);

        JPanel detalle = new JPanel(new BorderLayout(4, 4));
        detalle.setBackground(Estilo.FONDO_TARJETA);
        detalle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        detalle.add(UiUtil.scroll(tabla), BorderLayout.CENTER);

        txaBoleta.setEditable(false);
        UiUtil.estiloAreaTexto(txaBoleta);
        JPanel vista = new JPanel(new BorderLayout(4, 4));
        vista.setBackground(Estilo.FONDO_TARJETA);
        vista.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        vista.add(UiUtil.scroll(txaBoleta, Estilo.FONDO_LATERAL), BorderLayout.CENTER);

        JSplitPane splitter = new JSplitPane(JSplitPane.VERTICAL_SPLIT, detalle, vista);
        splitter.setResizeWeight(0.4);
        splitter.setBorder(null);
        splitter.setBackground(Estilo.FONDO_PANEL);
        splitter.setDividerSize(8);
        principal.add(splitter, BorderLayout.CENTER);

        JPanel resumen = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 6));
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
        botones.add(btnGuardar);
        botones.add(btnCerrar);

        JPanel sur = new JPanel(new BorderLayout(4, 4));
        sur.setBackground(Estilo.FONDO_PANEL);
        sur.add(resumen, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);
        principal.add(sur, BorderLayout.SOUTH);
        return principal;
    }

    private void registrarEventos() {
        btnBuscar.addActionListener(e -> cargar(txtNumero.getText()));
        txtNumero.addActionListener(e -> cargar(txtNumero.getText()));
        cboUltimas.addActionListener(e -> {
            String numero = (String) cboUltimas.getSelectedItem();
            if (numero != null && !numero.isBlank() && !numero.equals("-- elegir --")) {
                cargar(numero);
            }
        });
        btnGuardar.addActionListener(e -> guardarBoleta());
        btnCerrar.addActionListener(e -> nav.abrir("INICIO"));
    }

    private void cargarUltimas() {
        cboUltimas.removeAllItems();
        cboUltimas.addItem("-- elegir --");
        try {
            List<Boleta> boletas = controlador.listarUltimas(20);
            for (Boleta b : boletas) {
                cboUltimas.addItem(b.getNumero());
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar las boletas", e);
        }
    }

    public void cargar(String numero) {
        if (numero == null || numero.isBlank()) {
            UiUtil.advertir(this, "Ingrese el número de boleta.");
            return;
        }
        try {
            Boleta boleta = controlador.buscarPorNumero(numero);
            if (boleta == null) {
                UiUtil.advertir(this, "No se encontró la boleta " + numero.trim());
                return;
            }
            boletaActual = boleta;
            modelo.setRowCount(0);
            for (DetalleVenta d : boleta.getDetalles()) {
                modelo.addRow(new Object[]{d.getNombreProducto(), d.getCantidad(),
                        UiUtil.money(d.getPrecioUnitario()), UiUtil.money(d.getImporte())});
            }
            lblSubtotal.setText(UiUtil.money(boleta.getSubtotal()));
            lblIgv.setText(UiUtil.money(boleta.getIgv()));
            lblTotal.setText(UiUtil.money(boleta.getTotal()));
            txtNumero.setText(boleta.getNumero());
            txaBoleta.setText(controlador.formatear(boleta));
            txaBoleta.setCaretPosition(0);
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo cargar la boleta", e);
        }
    }

    private void guardarBoleta() {
        if (boletaActual == null) {
            UiUtil.advertir(this, "Primero busque una boleta.");
            return;
        }
        try {
            Path archivo = controlador.guardarEnArchivo(boletaActual);
            UiUtil.informar(this, "Boleta guardada correctamente:\n"
                    + archivo.toAbsolutePath());
        } catch (IOException e) {
            UiUtil.advertir(this, "No se pudo guardar la boleta: " + e.getMessage());
        }
    }
}
