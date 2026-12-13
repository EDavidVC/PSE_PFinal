package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.CategoriaController;
import pe.davidvelz.mmarket.model.Categoria;

import javax.swing.BorderFactory;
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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelCategoria extends JPanel implements PanelModulo {

    private final CategoriaController controlador = new CategoriaController();
    private final JTextField txtNombre = new JTextField(25);
    private final JCheckBox chkActivo = new JCheckBox("Activa", true);
    private final DefaultTableModel modelo = UiUtil.modelo("ID", "Nombre", "Estado");
    private final JTable tabla = UiUtil.tabla(modelo);

    private final JButton btnNuevo = new JButton("Nuevo");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnCancelar = new JButton("Cancelar");
    private final JButton btnModificar = new JButton("Modificar");
    private final JButton btnBaja = new JButton("Dar de baja");
    private final JButton btnReactivar = new JButton("Reactivar");
    private final JButton btnSalir = new JButton("Volver al inicio");

    private List<Categoria> categorias = new ArrayList<>();
    private Categoria seleccionada;
    private boolean editando;
    private boolean nuevoRegistro;

    private final Navegador nav;

    public PanelCategoria(Navegador nav) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        setLayout(new BorderLayout());
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
        recargar();
        estadoInicial();
        // Estilos de campos y botones
        UiUtil.estiloCampoTexto(txtNombre);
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

        JLabel titulo = new JLabel("MANTENIMIENTO DE CATEGORÍAS", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(18f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setBackground(Estilo.FONDO_TARJETA);
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(datos, gbc, 0, "Nombre:", txtNombre);
        UiUtil.agregarFila(datos, gbc, 1, "Estado:", chkActivo);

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
            categorias = controlador.listar(true);
            for (Categoria c : categorias) {
                modelo.addRow(new Object[]{c.getId(), c.getNombre(),
                        c.isActivo() ? "Activa" : "Inactiva"});
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar las categorías", e);
        }
    }

    private void estadoInicial() {
        editando = false;
        txtNombre.setEnabled(false);
        chkActivo.setEnabled(false);
        btnNuevo.setEnabled(true);
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        btnSalir.setEnabled(true);
        btnModificar.setEnabled(seleccionada != null);
        btnBaja.setEnabled(seleccionada != null && seleccionada.isActivo());
        btnReactivar.setEnabled(seleccionada != null && !seleccionada.isActivo());
        tabla.setEnabled(true);
    }

    private void estadoEdicion() {
        editando = true;
        txtNombre.setEnabled(true);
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
        seleccionada = categorias.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
        btnModificar.setEnabled(seleccionada != null);
        btnBaja.setEnabled(seleccionada != null && seleccionada.isActivo());
        btnReactivar.setEnabled(seleccionada != null && !seleccionada.isActivo());
    }

    private void nuevo() {
        seleccionada = null;
        nuevoRegistro = true;
        txtNombre.setText("");
        chkActivo.setSelected(true);
        estadoEdicion();
    }

    private void modificar() {
        if (seleccionada == null) {
            UiUtil.advertir(this, "Seleccione una categoría de la tabla.");
            return;
        }
        nuevoRegistro = false;
        txtNombre.setText(seleccionada.getNombre());
        chkActivo.setSelected(seleccionada.isActivo());
        estadoEdicion();
    }

    private void guardar() {
        try {
            if (nuevoRegistro) {
                controlador.guardar(txtNombre.getText());
            } else {
                controlador.actualizar(seleccionada, txtNombre.getText());
                if (chkActivo.isSelected() != seleccionada.isActivo()) {
                    if (chkActivo.isSelected()) {
                        controlador.reactivar(seleccionada);
                    } else {
                        controlador.darDeBaja(seleccionada);
                    }
                }
            }
            recargar();
            seleccionada = null;
            estadoInicial();
            UiUtil.informar(this, "Categoría guardada correctamente.");
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo guardar la categoría", e);
        }
    }

    private void cambiarEstado(boolean activar) {
        if (seleccionada == null) {
            UiUtil.advertir(this, "Seleccione una categoría de la tabla.");
            return;
        }
        String accion = activar ? "reactivar" : "dar de baja";
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea " + accion + " la categoría '" + seleccionada.getNombre() + "'?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (activar) {
                controlador.reactivar(seleccionada);
            } else {
                controlador.darDeBaja(seleccionada);
            }
            recargar();
            seleccionada = null;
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
