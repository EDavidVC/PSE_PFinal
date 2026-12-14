package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.Seguridad;
import pe.davidvelz.mmarket.controlador.UsuarioController;
import pe.davidvelz.mmarket.model.Modulo;
import pe.davidvelz.mmarket.model.Rol;
import pe.davidvelz.mmarket.model.Turno;
import pe.davidvelz.mmarket.model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PanelUsuario extends JPanel implements PanelModulo {

    private final Navegador nav;
    private final UsuarioController controlador = new UsuarioController();

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtClave = new JPasswordField(18);
    private final JPasswordField txtConfirmar = new JPasswordField(18);
    private final JTextField txtNombre = new JTextField(22);
    private final JComboBox<Turno> cboTurno = new JComboBox<>(Turno.values());
    private final JTextField txtTurnoInicio = new JTextField(5);
    private final JTextField txtTurnoFin = new JTextField(5);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    /** Tiempo límite de inactividad en minutos (por usuario). */
    private final JTextField txtTiempoInactividad = new JTextField(8);
    /** Tiempo total de sesión en minutos (por usuario). */
    private final JTextField txtTiempoSesion = new JTextField(8);
    private final JComboBox<Rol> cboRol = new JComboBox<>();
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);

    /** Configuración general de tiempos (valores por defecto del sistema). */
    private final JTextField txtTiempoInactividadDefault = new JTextField(8);
    private final JTextField txtTiempoSesionDefault = new JTextField(8);
    private final JButton btnGuardarConfiguracion = new JButton("Guardar configuración");
    private final JButton btnAplicarATodos = new JButton("Aplicar a todos los usuarios");

    private final javax.swing.table.DefaultTableModel modelo = UiUtil.modelo(
            "ID", "Usuario", "Nombre", "Rol", "Turno", "Estado", "Bloqueado");
    private final JTable tabla = UiUtil.tabla(modelo);

    private final JButton btnNuevo = new JButton("Nuevo");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnCancelar = new JButton("Cancelar");
    private final JButton btnModificar = new JButton("Modificar");
    private final JButton btnBaja = new JButton("Dar de baja");
    private final JButton btnReactivar = new JButton("Reactivar");
    private final JButton btnDesbloquear = new JButton("Desbloquear");
    private final JButton btnClave = new JButton("Cambiar clave");
    private final JButton btnPermisos = new JButton("Guardar permisos");
    private final JButton btnSalir = new JButton("Volver al inicio");

    private final JPanel panelPermisos = new JPanel(new GridLayout(0, 1, 10, 10));
    private final List<Rol> roles = new ArrayList<>();
    private final Map<Rol, List<JCheckBox>> casillas = new HashMap<>();

    private List<Usuario> usuarios = new ArrayList<>();
    private Usuario seleccionado;
    private boolean editando;
    private boolean nuevoRegistro;

    public PanelUsuario(Navegador nav) {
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
        pestanas.addTab("Usuarios", crearUsuarios());
        pestanas.addTab("Permisos por rol", crearPermisos());
        pestanas.addTab("Configuración de sesiones", crearConfiguracion());
        for (int i = 0; i < pestanas.getTabCount(); i++) {
            pestanas.setForegroundAt(i, Estilo.TEXTO_GRIS_CLARO);
        }
        add(pestanas, BorderLayout.CENTER);
        registrarEventos();
        recargar();
        estadoInicial();
        // Estilos de campos, combos y botones del módulo Usuarios
        UiUtil.estiloCampoTexto(txtUsuario);
        UiUtil.estiloCampoTexto(txtClave);
        UiUtil.estiloCampoTexto(txtConfirmar);
        UiUtil.estiloCampoTexto(txtNombre);
        UiUtil.estiloCampoTexto(txtTurnoInicio);
        UiUtil.estiloCampoTexto(txtTurnoFin);
        UiUtil.estiloCampoTexto(txtTiempoInactividad);
        UiUtil.estiloCampoTexto(txtTiempoSesion);
        UiUtil.estiloCampoTexto(txtTiempoInactividadDefault);
        UiUtil.estiloCampoTexto(txtTiempoSesionDefault);
        UiUtil.estiloCombo(cboRol);
        UiUtil.estiloCombo(cboTurno);
        cboTurno.setToolTipText("Mañana 07:00–13:00 · Tarde 13:00–21:00 · "
                + "Personalizado para reemplazos. Acceso: 10 min antes y 20 min después.");
        UiUtil.estiloCheck(chkActivo);
        UiUtil.estiloBotonPrimario(btnGuardar);
        UiUtil.estiloBotonSecundario(btnNuevo);
        UiUtil.estiloBotonSecundario(btnCancelar);
        UiUtil.estiloBotonSecundario(btnModificar);
        UiUtil.estiloBotonPeligro(btnBaja);
        UiUtil.estiloBotonExito(btnReactivar);
        UiUtil.estiloBotonSecundario(btnDesbloquear);
        UiUtil.estiloBotonSecundario(btnClave);
        UiUtil.estiloBotonSecundario(btnPermisos);
        UiUtil.estiloBotonSecundario(btnSalir);
        // Estilos de botones de configuración general
        UiUtil.estiloBotonPrimario(btnGuardarConfiguracion);
        UiUtil.estiloBotonSecundario(btnAplicarATodos);
    }

    private JPanel crearUsuarios() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("ADMINISTRACIÓN DE USUARIOS", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(17f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Estilo.FONDO_TARJETA);
        formulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                "Datos del usuario",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                Estilo.fuente(13f, true),
                Estilo.TEXTO_GRIS_CLARO));
        JPanel horarioTurno = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        horarioTurno.setOpaque(false);
        horarioTurno.add(txtTurnoInicio);
        JLabel separadorHora = new JLabel("a");
        separadorHora.setForeground(Estilo.TEXTO_GRIS_CLARO);
        horarioTurno.add(separadorHora);
        horarioTurno.add(txtTurnoFin);
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(formulario, gbc, 0, "Usuario:", txtUsuario);
        UiUtil.agregarFila(formulario, gbc, 1, "Nombre:", txtNombre);
        UiUtil.agregarFila(formulario, gbc, 2, "Rol:", cboRol);
        UiUtil.agregarFila(formulario, gbc, 3, "Contraseña:", txtClave);
        UiUtil.agregarFila(formulario, gbc, 4, "Confirmar contraseña:", txtConfirmar);
        UiUtil.agregarFila(formulario, gbc, 5, "Turno:", cboTurno);
        UiUtil.agregarFila(formulario, gbc, 6, "Horario (HH:mm):", horarioTurno);
        UiUtil.agregarFila(formulario, gbc, 7, "Estado:", chkActivo);
        UiUtil.agregarFila(formulario, gbc, 8, "Límite inactividad (min):", txtTiempoInactividad);
        UiUtil.agregarFila(formulario, gbc, 9, "Tiempo sesión (min):", txtTiempoSesion);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilo.FONDO_PANEL);
        centro.add(formulario, BorderLayout.NORTH);
        centro.add(UiUtil.scroll(tabla), BorderLayout.CENTER);
        principal.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 4));
        botones.setBackground(Estilo.FONDO_PANEL);
        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnCancelar);
        botones.add(btnModificar);
        botones.add(btnBaja);
        botones.add(btnReactivar);
        botones.add(btnDesbloquear);
        botones.add(btnClave);
        botones.add(btnSalir);
        principal.add(botones, BorderLayout.SOUTH);
        return principal;
    }

    private JPanel crearPermisos() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel titulo = new JLabel("PERMISOS CONFIGURADOS EN LA BASE DE DATOS", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(16f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);
        panelPermisos.setBackground(Estilo.FONDO_PANEL);
        principal.add(UiUtil.scroll(panelPermisos, Estilo.FONDO_PANEL), BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        sur.setBackground(Estilo.FONDO_PANEL);
        sur.add(new JLabel("Marque los módulos permitidos y guarde:"));
        sur.add(btnPermisos);
        principal.add(sur, BorderLayout.SOUTH);
        return principal;
    }

    /** Pestaña de configuración general de tiempos de sesión. */
    private JPanel crearConfiguracion() {
        JPanel principal = new JPanel(new BorderLayout(10, 8));
        principal.setBackground(Estilo.FONDO_PANEL);
        principal.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel titulo = new JLabel("CONFIGURACIÓN GENERAL DE TIEMPOS DE SESIÓN", JLabel.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(16f));
        titulo.setForeground(Estilo.PRIMARIO_CLARO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Estilo.FONDO_TARJETA);
        formulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                "Valores por defecto para nuevos usuarios",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                Estilo.fuente(13f, true),
                Estilo.TEXTO_GRIS_CLARO));
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(formulario, gbc, 0,
                "Límite inactividad por defecto (min):", txtTiempoInactividadDefault);
        UiUtil.agregarFila(formulario, gbc, 1,
                "Tiempo sesión por defecto (min):", txtTiempoSesionDefault);
        principal.add(formulario, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        botones.setBackground(Estilo.FONDO_PANEL);
        btnGuardarConfiguracion.addActionListener(e -> guardarConfiguracionGeneral());
        btnAplicarATodos.addActionListener(e -> aplicarATodosUsuarios());
        botones.add(btnGuardarConfiguracion);
        botones.add(btnAplicarATodos);
        principal.add(botones, BorderLayout.CENTER);

        JLabel nota = new JLabel(
                "<html>Estos valores se aplican a los usuarios <b>nuevos</b> al crearlos. "
                + "Use «Aplicar a todos» para actualizar también a los usuarios ya existentes."
                + "<br>Los turnos se asignan por usuario en la pestaña «Usuarios»."
                + "<br>El sistema permite ingresar 10 min antes y salir hasta 20 min después del turno.</html>");
        nota.setFont(Estilo.fuente(11f, false));
        nota.setForeground(Estilo.TEXTO_GRIS);
        principal.add(nota, BorderLayout.SOUTH);

        return principal;
    }

    private void registrarEventos() {
        btnNuevo.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> cancelar());
        btnModificar.addActionListener(e -> modificar());
        btnBaja.addActionListener(e -> cambiarEstado(false));
        btnReactivar.addActionListener(e -> cambiarEstado(true));
        btnDesbloquear.addActionListener(e -> desbloquear());
        btnClave.addActionListener(e -> cambiarClave());
        btnPermisos.addActionListener(e -> guardarPermisos());
        btnSalir.addActionListener(e -> nav.abrir("INICIO"));
        cboTurno.addActionListener(e -> actualizarHorarioTurno());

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

    @Override
    public void alMostrar() {
        recargar();
        cargarPermisos();
        cargarConfiguracionGeneral();
        estadoInicial();
    }

    /** Carga los valores actuales de configuración general desde la BD. */
    private void cargarConfiguracionGeneral() {
        try {
            txtTiempoInactividadDefault.setText(
                    String.valueOf(controlador.obtenerTiempoInactividadDefault()));
            txtTiempoSesionDefault.setText(
                    String.valueOf(controlador.obtenerTiempoSesionDefault()));
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo cargar la configuración general", e);
        }
    }

    /** Guarda los valores generales por defecto en la BD. */
    private void guardarConfiguracionGeneral() {
        try {
            String inact = txtTiempoInactividadDefault.getText().trim();
            String sesion = txtTiempoSesionDefault.getText().trim();
            if (inact.isEmpty() || sesion.isEmpty()) {
                UiUtil.advertir(this, "Complete ambos campos de configuración general.");
                return;
            }
            int inactividad = Integer.parseInt(inact);
            int tiempo = Integer.parseInt(sesion);
            if (inactividad < 0 || tiempo < 0) {
                UiUtil.advertir(this, "Los tiempos no pueden ser negativos.");
                return;
            }
            controlador.guardarTiemposDefault(inactividad, tiempo);
            UiUtil.informar(this, "Configuración general guardada correctamente.");
        } catch (NumberFormatException e) {
            UiUtil.advertir(this, "Ingrese valores numéricos válidos.");
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo guardar la configuración general", e);
        }
    }

    /** Aplica los valores actuales de configuración general a TODOS los usuarios existentes. */
    private void aplicarATodosUsuarios() {
        try {
            String inact = txtTiempoInactividadDefault.getText().trim();
            String sesion = txtTiempoSesionDefault.getText().trim();
            if (inact.isEmpty() || sesion.isEmpty()) {
                UiUtil.advertir(this, "Complete ambos campos antes de aplicar a todos.");
                return;
            }
            int inactividad = Integer.parseInt(inact);
            int tiempo = Integer.parseInt(sesion);
            if (inactividad < 0 || tiempo < 0) {
                UiUtil.advertir(this, "Los tiempos no pueden ser negativos.");
                return;
            }
            if (!UiUtil.confirmar(this,
                "¿Aplicar estos tiempos a TODOS los usuarios existentes?\n" + "Inactividad: " + inactividad + " min | Sesión: " + tiempo + " min", "Confirmar aplicación masiva")) {
                return;
            }
            controlador.aplicarTiemposATodos(inactividad, tiempo);
            recargar();
            UiUtil.informar(this, "Tiempos aplicados a todos los usuarios.");
        } catch (NumberFormatException e) {
            UiUtil.advertir(this, "Ingrese valores numéricos válidos.");
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron aplicar los tiempos", e);
        }
    }

    /** Carga la lista de usuarios en la tabla. */
    private void recargar() {
        modelo.setRowCount(0);
        cboRol.removeAllItems();
        try {
            for (Rol rol : controlador.rolesDisponibles()) {
                cboRol.addItem(rol);
            }
            usuarios = controlador.listar(true);
            for (Usuario u : usuarios) {
                modelo.addRow(new Object[]{u.getId(), u.getUsername(), u.getNombre(),
                        u.getRol().getEtiqueta(), u.describirTurno(),
                        u.isActivo() ? "Activo" : "Inactivo",
                        u.isBloqueado() ? "Sí" : "No"});
            }
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron cargar los usuarios o los roles", e);
        }
    }

    /** Carga los permisos de cada rol en la pestaña de permisos. */
    private void cargarPermisos() {
        panelPermisos.removeAll();
        casillas.clear();
        roles.clear();
        List<Modulo> modulos = Seguridad.modulosDisponibles();
        for (Rol rol : controlador.rolesDisponibles()) {
            roles.add(rol);
            JPanel bloque = new JPanel(new GridLayout(0, 1, 4, 4));
            bloque.setBackground(Estilo.FONDO_TARJETA);
            bloque.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                    "Rol " + rol.getEtiqueta(),
                    javax.swing.border.TitledBorder.LEFT,
                    javax.swing.border.TitledBorder.TOP,
                    Estilo.fuente(13f, true),
                    Estilo.TEXTO_GRIS_CLARO));
            Set<String> activos = Seguridad.permisosDe(rol);
            List<JCheckBox> lista = new ArrayList<>();
            for (Modulo modulo : modulos) {
                JCheckBox caja = new JCheckBox(modulo.getNombre() + "  (" + modulo.getCodigo() + ")",
                        activos.contains(modulo.getCodigo()));
                UiUtil.estiloCheck(caja);
                bloque.add(caja);
                lista.add(caja);
            }
            casillas.put(rol, lista);
            panelPermisos.add(bloque);
        }
        panelPermisos.revalidate();
        panelPermisos.repaint();
    }

    private void estadoInicial() {
        editando = false;
        txtUsuario.setEditable(false);
        txtNombre.setEnabled(false);
        cboRol.setEnabled(false);
        cboTurno.setEnabled(false);
        chkActivo.setEnabled(false);
        txtTiempoInactividad.setEnabled(false);
        txtTiempoSesion.setEnabled(false);
        txtClave.setEnabled(false);
        txtConfirmar.setEnabled(false);
        btnNuevo.setEnabled(true);
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        btnModificar.setEnabled(seleccionado != null);
        btnBaja.setEnabled(seleccionado != null && seleccionado.isActivo());
        btnReactivar.setEnabled(seleccionado != null && !seleccionado.isActivo());
        btnDesbloquear.setEnabled(seleccionado != null && seleccionado.isBloqueado());
        btnClave.setEnabled(seleccionado != null);
        btnSalir.setEnabled(true);
        tabla.setEnabled(true);
        actualizarHorarioTurno();
    }

    private void estadoEdicion() {
        editando = true;
        txtUsuario.setEditable(nuevoRegistro);
        txtNombre.setEnabled(true);
        cboRol.setEnabled(true);
        cboTurno.setEnabled(true);
        chkActivo.setEnabled(true);
        txtTiempoInactividad.setEnabled(true);
        txtTiempoSesion.setEnabled(true);
        txtClave.setEnabled(true);
        txtConfirmar.setEnabled(true);
        btnNuevo.setEnabled(false);
        btnGuardar.setEnabled(true);
        btnCancelar.setEnabled(true);
        btnModificar.setEnabled(false);
        btnBaja.setEnabled(false);
        btnReactivar.setEnabled(false);
        btnDesbloquear.setEnabled(false);
        btnClave.setEnabled(false);
        btnSalir.setEnabled(false);
        tabla.setEnabled(false);
        actualizarHorarioTurno();
        txtNombre.requestFocus();
    }

    private void seleccionarFila() {
        int fila = UiUtil.filaModelo(tabla);
        if (editando || fila < 0) {
            return;
        }
        int id = (int) modelo.getValueAt(fila, 0);
        seleccionado = usuarios.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
        btnModificar.setEnabled(seleccionado != null);
        btnBaja.setEnabled(seleccionado != null && seleccionado.isActivo());
        btnReactivar.setEnabled(seleccionado != null && !seleccionado.isActivo());
        btnDesbloquear.setEnabled(seleccionado != null && seleccionado.isBloqueado());
        btnClave.setEnabled(seleccionado != null);
    }

    private void nuevo() {
        seleccionado = null;
        nuevoRegistro = true;
        txtUsuario.setText("");
        txtNombre.setText("");
        cboRol.setSelectedIndex(0);
        cboTurno.setSelectedItem(Turno.SIN_TURNO);
        txtTurnoInicio.setText("");
        txtTurnoFin.setText("");
        // Usar valores por defecto de la configuración general si están disponibles
        try {
            txtTiempoInactividad.setText(
                    String.valueOf(controlador.obtenerTiempoInactividadDefault()));
            txtTiempoSesion.setText(
                    String.valueOf(controlador.obtenerTiempoSesionDefault()));
        } catch (SQLException e) {
            txtTiempoInactividad.setText("10");
            txtTiempoSesion.setText("10");
        }
        txtClave.setText("");
        txtConfirmar.setText("");
        chkActivo.setSelected(true);
        estadoEdicion();
    }

    private void modificar() {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un usuario de la tabla.");
            return;
        }
        nuevoRegistro = false;
        txtUsuario.setText(seleccionado.getUsername());
        txtNombre.setText(seleccionado.getNombre());
        cboRol.setSelectedItem(seleccionado.getRol());
        cboTurno.setSelectedItem(seleccionado.getTurno());
        if (seleccionado.getTurno() == Turno.PERSONALIZADO) {
            txtTurnoInicio.setText(formatearHora(seleccionado.getTurnoInicio()));
            txtTurnoFin.setText(formatearHora(seleccionado.getTurnoFin()));
        }
        txtTiempoInactividad.setText(
                seleccionado.getTiempoLimiteInactividad() == null ? ""
                        : String.valueOf(seleccionado.getTiempoLimiteInactividad()));
        txtTiempoSesion.setText(
                seleccionado.getTiempoTotalSesion() == null ? ""
                        : String.valueOf(seleccionado.getTiempoTotalSesion()));
        txtClave.setText("");
        txtConfirmar.setText("");
        chkActivo.setSelected(seleccionado.isActivo());
        estadoEdicion();
    }

    private void guardar() {
        Rol rol = cboRol.getItemAt(cboRol.getSelectedIndex());
        Turno turno = (Turno) cboTurno.getSelectedItem();
        if (turno == null) {
            turno = Turno.SIN_TURNO;
        }
        try {
            LocalTime inicioTurno = null;
            LocalTime finTurno = null;
            if (turno == Turno.PERSONALIZADO) {
                inicioTurno = parsearHora(txtTurnoInicio.getText(), "ingreso");
                finTurno = parsearHora(txtTurnoFin.getText(), "salida");
                if (inicioTurno.equals(finTurno)) {
                    throw new IllegalArgumentException(
                            "La hora de ingreso y salida del turno no pueden ser iguales.");
                }
            }
            if (nuevoRegistro) {
                int idCreado = controlador.guardar(txtUsuario.getText(),
                        new String(txtClave.getPassword()), txtNombre.getText(), rol);
                Integer tiempoInactividad = parsearTiempo(txtTiempoInactividad.getText());
                Integer tiempoSesion = parsearTiempo(txtTiempoSesion.getText());
                controlador.actualizarTiemposSesion(idCreado, tiempoInactividad, tiempoSesion);
                controlador.actualizarTurno(idCreado, turno, inicioTurno, finTurno);
            } else {
                controlador.actualizar(seleccionado, txtNombre.getText(), rol,
                        chkActivo.isSelected(), nav.getUsuario());
                Integer tiempoInactividad = parsearTiempo(txtTiempoInactividad.getText());
                Integer tiempoSesion = parsearTiempo(txtTiempoSesion.getText());
                controlador.actualizarTiemposSesion(seleccionado.getId(), tiempoInactividad,
                        tiempoSesion);
                controlador.actualizarTurno(seleccionado.getId(), turno, inicioTurno, finTurno);
            }
            recargar();
            seleccionado = null;
            estadoInicial();
            UiUtil.informar(this, "Usuario guardado correctamente.");
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo guardar el usuario", e);
        }
    }

    private void actualizarHorarioTurno() {
        Turno turno = (Turno) cboTurno.getSelectedItem();
        boolean personalizado = turno == Turno.PERSONALIZADO;
        boolean habilitado = editando && personalizado;
        txtTurnoInicio.setEnabled(habilitado);
        txtTurnoFin.setEnabled(habilitado);
        if (turno == null || personalizado) {
            return;
        }
        if (turno == Turno.SIN_TURNO) {
            txtTurnoInicio.setText("");
            txtTurnoFin.setText("");
        } else {
            txtTurnoInicio.setText(turno.getInicio().format(FORMATO_HORA));
            txtTurnoFin.setText(turno.getFin().format(FORMATO_HORA));
        }
    }

    private LocalTime parsearHora(String texto, String campo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException(
                    "Indique la hora de " + campo + " del turno (HH:mm).");
        }
        try {
            return LocalTime.parse(valor, FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "La hora de " + campo + " debe tener el formato HH:mm (ejemplo: 07:00).");
        }
    }

    private String formatearHora(LocalTime hora) {
        return hora == null ? "" : hora.format(FORMATO_HORA);
    }

    /** Parsea un campo de texto a entero. Si está vacío, usa el valor por defecto general de la BD. */
    private Integer parsearTiempo(String texto) {
        String t = texto.trim();
        if (t.isEmpty()) {
            try {
                return controlador.obtenerTiempoInactividadDefault();
            } catch (SQLException e) {
                return 10;
            }
        }
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El tiempo debe ser un número entero.");
        }
    }

    private void cambiarEstado(boolean activar) {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un usuario de la tabla.");
            return;
        }
        String accion = activar ? "reactivar" : "dar de baja";
        if (!UiUtil.confirmar(this,
                "¿Desea " + accion + " al usuario '" + seleccionado.getUsername() + "'?", "Confirmar")) {
            return;
        }
        try {
            if (activar) {
                controlador.reactivar(seleccionado);
            } else {
                controlador.darDeBaja(seleccionado, nav.getUsuario());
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

    private void desbloquear() {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un usuario de la tabla.");
            return;
        }
        try {
            controlador.desbloquear(seleccionado);
            recargar();
            estadoInicial();
            UiUtil.informar(this, "El usuario " + seleccionado.getUsername()
                    + " puede volver a ingresar.");
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo desbloquear el usuario", e);
        }
    }

    private void cambiarClave() {
        if (seleccionado == null) {
            UiUtil.advertir(this, "Seleccione un usuario de la tabla.");
            return;
        }
        try {
            controlador.cambiarClave(seleccionado, new String(txtClave.getPassword()),
                    new String(txtConfirmar.getPassword()));
            txtClave.setText("");
            txtConfirmar.setText("");
            recargar();
            estadoInicial();
            UiUtil.informar(this, "Contraseña actualizada. El bloqueo quedó eliminado.");
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudo cambiar la contraseña", e);
        }
    }

    private void guardarPermisos() {
        try {
            for (Rol rol : roles) {
                Set<String> codigos = new LinkedHashSet<>();
                for (JCheckBox caja : casillas.get(rol)) {
                    if (caja.isSelected()) {
                        String texto = caja.getText();
                        codigos.add(texto.substring(texto.lastIndexOf('(') + 1, texto.length() - 1));
                    }
                }
                Seguridad.guardarPermisos(rol, codigos);
            }
            nav.actualizarMenu();
            UiUtil.informar(this, "Permisos guardados en la base de datos.\n"
                    + "El menú se actualizó con la nueva configuración.");
        } catch (IllegalArgumentException e) {
            UiUtil.advertir(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.errorBD(this, "No se pudieron guardar los permisos", e);
        }
    }

    private void cancelar() {
        if (editando) {
            if (!UiUtil.confirmar(this,
                "¿Descartar los cambios?", "Cancelar")) {
                return;
            }
        }
        estadoInicial();
    }
}
