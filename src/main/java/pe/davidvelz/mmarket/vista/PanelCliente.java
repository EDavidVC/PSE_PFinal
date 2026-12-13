package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.ClienteController;
import pe.davidvelz.mmarket.model.Cliente;

import javax.swing.BorderFactory;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelCliente extends JPanel implements PanelModulo {

    private final ClienteController controlador = new ClienteController();
    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtRucDni = new JTextField(16);
    private final JTextField txtTelefono = new JTextField(16);
    private final JTextField txtEmail = new JTextField(25);
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);

    private final DefaultTableModel modelo = UiUtil.modelo(
            "ID", "Nombre", "RUC/DNI", "Teléfono", "Email", "Estado");
    private final JTable tabla = UiUtil.tabla(modelo);

    private final JButton btnNuevo = new JButton("Nuevo");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnCancelar = new JButton("Cancelar");
    private final JButton btnModificar = new JButton("Modificar");
    private final JButton btnBaja = new JButton("Dar de baja");
    private final JButton btnReactivar = new JButton("Reactivar");
    private final JButton btnSalir = new JButton("Volver al inicio");

    private List<Cliente> clientes = new ArrayList<>();
    private Cliente seleccionado;
    private boolean editando;
    private boolean nuevoRegistro;

    private final Navegador nav;

    public PanelCliente(Navegador nav) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        setLayout(new BorderLayout());
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
        recargar();
        estadoInicial();
        // Aplicar estilos a campos y botones
        UiUtil.estiloCampoTexto(txtNombre);
        UiUtil.estiloCampoTexto(txtRucDni);
        UiUtil.estiloCampoTexto(txtTelefono);
        UiUtil.estiloCampoTexto(txtEmail);
        UiUtil.estiloCheck(chkActivo);
        UiUtil.estiloBotonPrimario(btnGuardar);
        UiUtil.estiloBotonSecundario(btnNuevo);
        UiUtil.estiloBotonSecundario(btnCancelar);
        UiUtil.estiloBotonSecundario(btnModificar);
        UiUtil.estiloBotonPeligro(btnBaja);
        UiUtil.estiloBotonExito(btnReactivar);
        UiUtil.estiloBotonSecundario(btnSalir);
    }

    @Override
    public void alMostrar() {
        recargar();
        estadoInicial();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("MANTENIMIENTO DE CLIENTES", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setBackground(Estilo.FONDO_TARJETA);
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(datos, gbc, 0, "Nombre (obligatorio):", txtNombre);
        UiUtil.agregarFila(datos, gbc, 1, "RUC/DNI (opcional):", txtRucDni);
        UiUtil.agregarFila(datos, gbc, 2, "Teléfono (opcional):", txtTelefono);
        UiUtil.agregarFila(datos, gbc, 3, "Email (opcional):", txtEmail);
        UiUtil.agregarFila(datos, gbc, 4, "Estado:", chkActivo);

        JPanel datosPanel = new JPanel(new BorderLayout(8, 8));
        datosPanel.setBackground(Estilo.FONDO_TARJETA);
        datosPanel.add(datos, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilo.FONDO_PANEL);
        centro.add(datosPanel, BorderLayout.NORTH);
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

    private void recargar() {
        modelo.setRowCount(0);
        try {
            clientes = controlador.listar(true);
            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{c.getId(), c.getNombre(),
                        c.getRucDni().isEmpty() ? "-" : c.getRucDni(), c.getTelefono(),
                        c.getEmail(), c.isActivo() ? "Activo" : "Inactivo"});
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar los clientes", e);
        }
    }

    private void estadoInicial() {
        editando = false;
        txtNombre.setEnabled(false);
        txtRucDni.setEnabled(false);
        txtTelefono.setEnabled(false);
        txtEmail.setEnabled(false);
        chkActivo.setEnabled(false);
        btnNuevo.setEnabled(true);
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        btnSalir.setEnabled(true);
        btnModificar.setEnabled(seleccionado != null);
        btnBaja.setEnabled(seleccionado != null && seleccionado.isActivo()
                && !seleccionado.esPublicoGeneral());
        btnReactivar.setEnabled(seleccionado != null && !seleccionado.isActivo());
        tabla.setEnabled(true);
    }

    private void estadoEdicion() {
        editando = true;
        txtNombre.setEnabled(true);
        txtRucDni.setEnabled(true);
        txtTelefono.setEnabled(true);
        txtEmail.setEnabled(true);
        chkActivo.setEnabled(true);
        btnNuevo.setEnabled(false);
        btnGuardar.setEnabled(true);
        btnCancelar.setEnabled(true);
        btnModificar.setEnabled(false);
        btnBaja.setEnabled(false);
        btnReactivar.setEnabled(false);
        btnSalir.setEnabled(false);
        tabla.setEnabled(false);
        txtNombre.requestFocus();
    }

    private void seleccionarFila() {
        int fila = UiUtil.filaModelo(tabla);
        if (editando || fila < 0) {
            return;
        }
        int id = (int) modelo.getValueAt(fila, 0);
        seleccionado = clientes.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
        btnModificar.setEnabled(seleccionado != null);
        btnBaja.setEnabled(seleccionado != null && seleccionado.isActivo()
                && !seleccionado.esPublicoGeneral());
        btnReactivar.setEnabled(seleccionado != null && !seleccionado.isActivo());
    }

    private void nuevo() {
        seleccionado = null;
        nuevoRegistro = true;
        txtNombre.setText("");
        txtRucDni.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        chkActivo.setSelected(true);
        estadoEdicion();
    }

    private void modificar() {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un cliente de la tabla.");
            return;
        }
        nuevoRegistro = false;
        txtNombre.setText(seleccionado.getNombre());
        txtRucDni.setText(seleccionado.getRucDni());
        txtTelefono.setText(seleccionado.getTelefono());
        txtEmail.setText(seleccionado.getEmail());
        chkActivo.setSelected(seleccionado.isActivo());
        estadoEdicion();
    }

    private void guardar() {
        try {
            if (nuevoRegistro) {
                controlador.guardar(txtNombre.getText(), txtRucDni.getText(),
                        txtTelefono.getText(), txtEmail.getText());
            } else {
                controlador.actualizar(seleccionado, txtNombre.getText(), txtRucDni.getText(),
                        txtTelefono.getText(), txtEmail.getText());
                if (chkActivo.isSelected() != seleccionado.isActivo()) {
                    if (chkActivo.isSelected()) {
                        controlador.reactivar(seleccionado);
                    } else {
                        controlador.darDeBaja(seleccionado);
                    }
                }
            }
            recargar();
            seleccionado = null;
            estadoInicial();
            UiUtil.informar(this, "Cliente guardado correctamente.");
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo guardar el cliente", e);
        }
    }

    private void cambiarEstado(boolean activar) {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un cliente de la tabla.");
            return;
        }
        String accion = activar ? "reactivar" : "dar de baja";
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea " + accion + " el cliente '" + seleccionado.getNombre() + "'?",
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
}
