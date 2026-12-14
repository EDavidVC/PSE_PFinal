package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.CierreCajaController;
import pe.davidvelz.mmarket.dao.CierreCajaDAO;
import pe.davidvelz.mmarket.dao.UsuarioDAO;
import pe.davidvelz.mmarket.model.CierreCaja;
import pe.davidvelz.mmarket.model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Path;

public class PanelCierreCaja extends JPanel implements PanelModulo {

    private final Navegador nav;
    private final CierreCajaController controlador = new CierreCajaController();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private final JLabel lblPendientes = new JLabel();
    private final JLabel lblResultadoCierre = new JLabel(" ");

    private final JComboBox<ItemUsuario> cboUsuarioInforme = new JComboBox<>();
    private final JTextField txtDesde = new JTextField(10);
    private final JTextField txtHasta = new JTextField(10);
    private final JLabel lblResumenInforme = new JLabel(" ");

    private final DefaultTableModel modeloCierres = UiUtil.modelo(
            "Fecha cierre", "Usuario", "Ventas", "Total", "Observación");
    private final JTable tablaCierres = UiUtil.tabla(modeloCierres);

    private final JButton btnCerrarCaja = new JButton("Cerrar caja");
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JButton btnGenerarInforme = new JButton("Generar informe");
    private final JButton btnExportarInforme = new JButton("Exportar informe (.txt)");
    private final JButton btnHoy = new JButton("Hoy");
    private final JButton btnVolver = new JButton("Volver al inicio");

    private List<Usuario> usuarios = new ArrayList<>();
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public PanelCierreCaja(Navegador nav) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        setOpaque(true);
        setLayout(new BorderLayout());
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setUI(new TabbedPaneOscuro());
        pestanas.setBackground(Estilo.FONDO_PANEL);
        pestanas.setForeground(Estilo.TEXTO_GRIS_CLARO);
        pestanas.setFont(Estilo.fuente(13f, true));
        pestanas.setOpaque(true);
        pestanas.addTab("Mi cierre de caja", crearMiCierre());
        pestanas.addTab("Informe por vendedor", crearInforme());
        pestanas.setEnabledAt(1, esAdmin());
        add(pestanas, BorderLayout.CENTER);

        UiUtil.estiloBotonPrimario(btnCerrarCaja);
        UiUtil.estiloBotonSecundario(btnActualizar);
        UiUtil.estiloBotonPrimario(btnGenerarInforme);
        UiUtil.estiloBotonSecundario(btnExportarInforme);
        UiUtil.estiloBotonSecundario(btnHoy);
        UiUtil.estiloBotonSecundario(btnVolver);
        UiUtil.estiloCampoTexto(txtDesde);
        UiUtil.estiloCampoTexto(txtHasta);
        UiUtil.estiloCombo(cboUsuarioInforme);

        btnCerrarCaja.addActionListener(e -> cerrarCaja());
        btnActualizar.addActionListener(e -> cargarMiResumen());
        btnGenerarInforme.addActionListener(e -> generarInforme());
        btnExportarInforme.addActionListener(e -> exportarInforme());
        btnHoy.addActionListener(e -> cargarHoy());
        btnVolver.addActionListener(e -> nav.abrir("INICIO"));
    }

    private JPanel crearMiCierre() {
        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("CIERRE DE CAJA", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Estilo.FONDO_TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel ayuda = new JLabel("<html>Cierra tu caja al final del turno o cuando lo necesites.<br>"
                + "Se registrarán las ventas realizadas desde tu último cierre.</html>");
        ayuda.setForeground(Estilo.TEXTO_GRIS_CLARO);
        ayuda.setFont(Estilo.fuente(13f, false));
        tarjeta.add(ayuda, gbc);

        gbc.gridy++;
        gbc.insets = new java.awt.Insets(14, 0, 0, 0);
        lblPendientes.setForeground(Estilo.TEXTO_BLANCO);
        lblPendientes.setFont(Estilo.fuente(15f, true));
        tarjeta.add(lblPendientes, gbc);

        gbc.gridy++;
        gbc.insets = new java.awt.Insets(10, 0, 0, 0);
        lblResultadoCierre.setForeground(Estilo.TEXTO_GRIS_CLARO);
        lblResultadoCierre.setFont(Estilo.fuente(13f, false));
        tarjeta.add(lblResultadoCierre, gbc);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnCerrarCaja);
        acciones.add(btnActualizar);
        acciones.add(btnVolver);
        gbc.gridy++;
        gbc.insets = new java.awt.Insets(18, 0, 0, 0);
        tarjeta.add(acciones, gbc);

        principal.add(tarjeta, BorderLayout.CENTER);
        return principal;
    }

    private JPanel crearInforme() {
        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("INFORME DE VENTAS Y CIERRES", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filtros.setBackground(Estilo.FONDO_TARJETA);
        filtros.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        filtros.add(etiqueta("Vendedor:"));
        cboUsuarioInforme.setPreferredSize(new java.awt.Dimension(220, 30));
        filtros.add(cboUsuarioInforme);
        filtros.add(etiqueta("Desde:"));
        txtDesde.setColumns(9);
        filtros.add(txtDesde);
        filtros.add(etiqueta("Hasta:"));
        txtHasta.setColumns(9);
        filtros.add(txtHasta);
        filtros.add(btnHoy);
        filtros.add(btnGenerarInforme);
        filtros.add(btnExportarInforme);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilo.FONDO_PANEL);
        centro.add(filtros, BorderLayout.NORTH);
        centro.add(UiUtil.scroll(tablaCierres), BorderLayout.CENTER);

        lblResumenInforme.setForeground(Estilo.TEXTO_BLANCO);
        lblResumenInforme.setFont(Estilo.fuente(13f, true));
        lblResumenInforme.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 4));
        centro.add(lblResumenInforme, BorderLayout.SOUTH);

        principal.add(centro, BorderLayout.CENTER);
        return principal;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Estilo.TEXTO_GRIS_CLARO);
        l.setFont(Estilo.fuente(12f, false));
        return l;
    }

    @Override
    public void alMostrar() {
        cargarMiResumen();
        cargarUsuarios();
        cargarHoy();
        generarInforme();
    }

    private void cargarMiResumen() {
        Usuario usuario = nav.getUsuario();
        if (usuario == null) {
            return;
        }
        try {
            CierreCajaDAO.Resumen resumen = controlador.resumenPendiente(usuario.getId());
            lblPendientes.setText("Ventas desde el último cierre: " + resumen.cantidad
                    + "   |   Total generado: " + UiUtil.money(resumen.total));
        } catch (SQLException e) {
            lblPendientes.setText("No se pudo cargar el resumen de caja.");
            UiUtil.errorBD(this, "No se pudo cargar el resumen de caja", e);
        }
    }

    private void cerrarCaja() {
        Usuario usuario = nav.getUsuario();
        if (usuario == null) {
            return;
        }
        try {
            CierreCajaDAO.Resumen pendiente = controlador.resumenPendiente(usuario.getId());
            String mensaje = "Se cerrará la caja de " + usuario.getNombre() + ".\n\n"
                    + "Ventas desde el último cierre: " + pendiente.cantidad + "\n"
                    + "Total generado: " + UiUtil.money(pendiente.total) + "\n\n"
                    + "¿Desea continuar?";
            if (!UiUtil.confirmar(this, mensaje, "Cerrar caja")) {
                return;
            }
            CierreCaja cierre = controlador.cerrarCaja(usuario.getId(), "");
            lblResultadoCierre.setText("Último cierre: " + cierre.getFechaCierre().format(FORMATO_FECHA_HORA)
                    + "   |   Ventas: " + cierre.getCantidadVentas()
                    + "   |   Total: " + UiUtil.money(cierre.getTotalVentas()));
            cargarMiResumen();
            if (esAdmin()) {
                generarInforme();
            }
            UiUtil.informar(this, "Caja cerrada correctamente.\n\nVentas: "
                    + cierre.getCantidadVentas() + "\nTotal: " + UiUtil.money(cierre.getTotalVentas()));
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo cerrar la caja", e);
        }
    }

    private void cargarUsuarios() {
        if (!esAdmin()) {
            return;
        }
        try {
            usuarios = usuarioDAO.listar(true);
            Object seleccionado = cboUsuarioInforme.getSelectedItem();
            cboUsuarioInforme.removeAllItems();
            cboUsuarioInforme.addItem(new ItemUsuario(0, "Todos los vendedores"));
            for (Usuario u : usuarios) {
                cboUsuarioInforme.addItem(new ItemUsuario(u.getId(), u.getNombre() + " (" + u.getUsername() + ")"));
            }
            if (seleccionado instanceof ItemUsuario) {
                for (int i = 0; i < cboUsuarioInforme.getItemCount(); i++) {
                    if (cboUsuarioInforme.getItemAt(i).id == ((ItemUsuario) seleccionado).id) {
                        cboUsuarioInforme.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar los usuarios", e);
        }
    }

    private void cargarHoy() {
        LocalDate hoy = LocalDate.now();
        txtDesde.setText(hoy.format(FORMATO_FECHA));
        txtHasta.setText(hoy.format(FORMATO_FECHA));
    }

    private void generarInforme() {
        if (!esAdmin()) {
            return;
        }
        try {
            LocalDate desde = parsearFecha(txtDesde.getText(), "desde");
            LocalDate hasta = parsearFecha(txtHasta.getText(), "hasta");
            int idUsuario = 0;
            Object item = cboUsuarioInforme.getSelectedItem();
            if (item instanceof ItemUsuario) {
                idUsuario = ((ItemUsuario) item).id;
            }
            List<CierreCaja> cierres = controlador.listar(idUsuario, desde, hasta);
            modeloCierres.setRowCount(0);
            for (CierreCaja c : cierres) {
                modeloCierres.addRow(new Object[]{
                        c.getFechaCierre().format(FORMATO_FECHA_HORA),
                        c.getNombreUsuario(),
                        c.getCantidadVentas(),
                        UiUtil.money(c.getTotalVentas()),
                        c.getObservacion()
                });
            }
            CierreCajaDAO.Resumen resumen = controlador.resumenVentas(idUsuario, desde, hasta);
            lblResumenInforme.setText("Ventas del periodo: " + resumen.cantidad
                    + "   |   Total generado: " + UiUtil.money(resumen.total)
                    + "   |   Cierres registrados: " + cierres.size());
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo generar el informe", e);
        }
    }

    private void exportarInforme() {
        if (!esAdmin()) {
            return;
        }
        try {
            LocalDate desde = parsearFecha(txtDesde.getText(), "desde");
            LocalDate hasta = parsearFecha(txtHasta.getText(), "hasta");
            int idUsuario = 0;
            String vendedor = "Todos los vendedores";
            Object item = cboUsuarioInforme.getSelectedItem();
            if (item instanceof ItemUsuario) {
                idUsuario = ((ItemUsuario) item).id;
                vendedor = ((ItemUsuario) item).nombre;
            }
            List<CierreCaja> cierres = controlador.listar(idUsuario, desde, hasta);
            CierreCajaDAO.Resumen resumen = controlador.resumenVentas(idUsuario, desde, hasta);
            Path archivo = controlador.guardarInforme(vendedor, desde, hasta, resumen, cierres);
            UiUtil.informar(this, "Informe exportado correctamente:\n" + archivo.toAbsolutePath());
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo exportar el informe", e);
        } catch (IOException e) {
            UiUtil.advertir(this, "No se pudo guardar el informe: " + e.getMessage());
        }
    }

    private LocalDate parsearFecha(String texto, String campo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valor, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha '" + campo + "' debe tener el formato dd/MM/yyyy.");
        }
    }

    private boolean esAdmin() {
        Usuario usuario = nav.getUsuario();
        return usuario != null && usuario.getRol() != null && "ADMIN".equals(usuario.getRol().name());
    }

    private static final class ItemUsuario {
        final int id;
        final String nombre;

        ItemUsuario(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }
}
