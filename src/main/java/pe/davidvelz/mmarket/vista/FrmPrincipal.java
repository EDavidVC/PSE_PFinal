package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.Seguridad;
import pe.davidvelz.mmarket.dao.UsuarioDAO;
import pe.davidvelz.mmarket.model.Modulo;
import pe.davidvelz.mmarket.model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

public class FrmPrincipal extends JFrame implements Navegador {

    private static final String LOGIN = "LOGIN";
    private static final String INICIO = "INICIO";

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel area = new JPanel(tarjetas);
    private final JPanel barra = new JPanel(new GridLayout(0, 1, 6, 6));
    private final JLabel lblusuario = new JLabel("Sesión: —", SwingConstants.CENTER);
    /** Muestra el tiempo restante para la siguiente validación de sesión. */
    private final JLabel lblTiempoRestante = new JLabel("Tiempo restante: —", SwingConstants.CENTER);
    private final PanelLogin panelLogin = new PanelLogin(this);
    private final PanelInicio panelInicio = new PanelInicio(this);
    private final Map<String, JPanel> paneles = new HashMap<>();

    private Usuario usuario;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    /** Temporizador que verifica la sesión cada minuto. */
    private Timer timerSesion;

    public FrmPrincipal() {
        setTitle("Minimarket Davidvelz");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        area.add(panelLogin, LOGIN);
        area.add(panelInicio, INICIO);
        setContentPane(crearContenido());
        setSize(1180, 760);
        setLocationRelativeTo(null);
        registrarEventos();
        actualizarMenu();
        mostrar(LOGIN);
        iniciarTemporizadorSesion();

        /** Cualquier tecla o clic en la ventana renueva la sesión (evita cierre por inactividad). */
        KeyAdapter keyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                registrarActividad();
            }
        };
        MouseAdapter mouseListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                registrarActividad();
            }
        };
        addKeyListener(keyListener);
        addMouseListener(mouseListener);
        // También propagar a los paneles hijos para que capten eventos aunque tengan foco
        addKeyListener(keyListener);
        barra.addKeyListener(keyListener);
        barra.addMouseListener(mouseListener);
        area.addKeyListener(keyListener);
        area.addMouseListener(mouseListener);
    }

    private JPanel crearContenido() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setOpaque(true);
        raiz.setBackground(Estilo.FONDO_PANEL);

        JPanel lateral = new JPanel(new BorderLayout(8, 10));
        lateral.setPreferredSize(new Dimension(230, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        lateral.setOpaque(true);
        lateral.setBackground(Estilo.FONDO_LATERAL);

        JLabel marca = new JLabel("MINIMARKET DAVIDVELZ", SwingConstants.CENTER);
        marca.setFont(Estilo.fuenteTitulo(15f));
        marca.setForeground(Estilo.PRIMARIO);
        marca.setBorder(new EmptyBorder(0, 0, 16, 0));
        lateral.add(marca, BorderLayout.NORTH);

        JPanel contenedorBotones = new JPanel(new BorderLayout(4, 4));
        contenedorBotones.setOpaque(false);
        contenedorBotones.add(barra, BorderLayout.CENTER);
        barra.setOpaque(false);
        barra.setBackground(Estilo.FONDO_LATERAL);
        lateral.add(contenedorBotones, BorderLayout.CENTER);

        lblusuario.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));
        lblusuario.setOpaque(false);
        lblusuario.setFont(Estilo.fuente(13f, true));
        lblusuario.setForeground(Estilo.TEXTO_OSCURO);

        lblTiempoRestante.setOpaque(false);
        lblTiempoRestante.setFont(Estilo.fuente(12f, false));
        lblTiempoRestante.setForeground(Estilo.TEXTO_GRIS);
        lblTiempoRestante.setBorder(new EmptyBorder(4, 4, 10, 4));

        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        UiUtil.estiloBotonSecundario(btnCerrarSesion);
        JPanel pie = new JPanel(new BorderLayout(4, 4));
        pie.setOpaque(false);
        pie.add(lblusuario, BorderLayout.NORTH);
        pie.add(lblTiempoRestante, BorderLayout.CENTER);
        pie.add(btnCerrarSesion, BorderLayout.SOUTH);
        lateral.add(pie, BorderLayout.SOUTH);

        raiz.add(lateral, BorderLayout.WEST);
        raiz.add(area, BorderLayout.CENTER);
        return raiz;
    }

    private void registrarEventos() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int opcion = JOptionPane.showConfirmDialog(FrmPrincipal.this,
                        "¿Desea salir del sistema?", "Salir", JOptionPane.YES_NO_OPTION);
                if (opcion == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }

    /**
     * Inicia el temporizador que revisa la sesión cada minuto.
     * Si excede el tiempo de inactividad o el tiempo total de sesión, cierra automáticamente.
     */
    private void iniciarTemporizadorSesion() {
        timerSesion = new Timer(60_000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (usuario != null) {
                    verificarSesion();
                }
            }
        });
        timerSesion.setRepeats(true);
        timerSesion.start();
    }

    /** Detiene el temporizador de sesión (al cerrar sesión o salir). */
    private void detenerTemporizadorSesion() {
        if (timerSesion != null) {
            timerSesion.stop();
            timerSesion = null;
        }
    }

    /** Verifica si la sesión ha expirado por inactividad o por tiempo total. */
    private void verificarSesion() {
        if (usuario == null) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();

        // 1. Verificar tiempo total de sesión
        if (usuario.getTiempoTotalSesion() != null
                && usuario.getFechaInicioSesion() != null) {
            long minutosTranscurridos = ChronoUnit.MINUTES.between(
                    usuario.getFechaInicioSesion(), ahora);
            if (minutosTranscurridos >= usuario.getTiempoTotalSesion()) {
                cerrarSesionPorTiempo("Se ha agotado el tiempo total de su sesión "
                        + "(" + usuario.getTiempoTotalSesion() + " minutos).");
                return;
            }
        }

        // 2. Verificar inactividad
        if (usuario.getTiempoLimiteInactividad() != null
                && usuario.getFechaUltimaActividad() != null) {
            long minutosInactivo = ChronoUnit.MINUTES.between(
                    usuario.getFechaUltimaActividad(), ahora);
            if (minutosInactivo >= usuario.getTiempoLimiteInactividad()) {
                cerrarSesionPorTiempo("Sesión inactiva por más de "
                        + usuario.getTiempoLimiteInactividad() + " minutos.");
                return;
            }
        }

        actualizarTiempoRestante();
    }

    /** Cierra la sesión por expiración de tiempo y avisa al usuario. */
    private void cerrarSesionPorTiempo(String motivo) {
        detenerTemporizadorSesion();
        usuario = null;
        limpiarPaneles();
        panelInicio.setUsuario(null);
        lblusuario.setText("Sesión: —");
        lblTiempoRestante.setText("Tiempo restante: —");
        setTitle("Minimarket Davidvelz");
        panelLogin.reiniciar();
        actualizarMenu();
        mostrar(LOGIN);
        JOptionPane.showMessageDialog(this,
                motivo + "\n\nPor favor, inicie sesión de nuevo.",
                "Sesión expirada", JOptionPane.WARNING_MESSAGE);
    }

    /** Registra actividad del usuario: actualiza la fecha de última actividad en BD y en memoria. */
    public void registrarActividad() {
        if (usuario == null) {
            return;
        }
        try {
            usuarioDAO.actualizarActividad(usuario.getId());
            // Actualizar en memoria para no depender de la BD en el siguiente chequeo
            usuario = usuario.conUltimaActividad(LocalDateTime.now());
            actualizarTiempoRestante();
        } catch (Exception e) {
            // No interrumpir el flujo de la aplicación por un fallo de registro de actividad
            e.printStackTrace();
        }
    }

    /** Calcula y muestra el tiempo restante para la próxima validación de sesión. */
    private void actualizarTiempoRestante() {
        if (usuario == null) {
            lblTiempoRestante.setText("Tiempo restante: —");
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();
        Long restanteInactividad = null;
        Long restanteSesion = null;

        if (usuario.getTiempoLimiteInactividad() != null
                && usuario.getFechaUltimaActividad() != null) {
            long transcurrido = ChronoUnit.MINUTES.between(
                    usuario.getFechaUltimaActividad(), ahora);
            restanteInactividad = usuario.getTiempoLimiteInactividad() - transcurrido;
        }
        if (usuario.getTiempoTotalSesion() != null
                && usuario.getFechaInicioSesion() != null) {
            long transcurrido = ChronoUnit.MINUTES.between(
                    usuario.getFechaInicioSesion(), ahora);
            restanteSesion = usuario.getTiempoTotalSesion() - transcurrido;
        }

        StringBuilder sb = new StringBuilder("<html>");
        sb.append("Tiempo restante:<br>");
        boolean alguno = false;
        if (restanteInactividad != null) {
            sb.append("Inactividad: ").append(Math.max(restanteInactividad, 0)).append(" min<br>");
            alguno = true;
        }
        if (restanteSesion != null) {
            sb.append("Sesión: ").append(Math.max(restanteSesion, 0)).append(" min<br>");
            alguno = true;
        }
        if (!alguno) {
            sb.append("—<br>");
        }
        sb.append("</html>");
        lblTiempoRestante.setText(sb.toString());
    }

    @Override
    public void ingresar(Usuario usuario) {
        this.usuario = usuario;
        panelInicio.setUsuario(usuario);
        limpiarPaneles();
        crearPanelesAutorizados();
        lblusuario.setText("<html><center>" + usuario.getNombre() + "<br>"
                + usuario.getRol().getEtiqueta() + "</center></html>");
        setTitle("Minimarket Davidvelz - " + usuario.getUsername());
        actualizarMenu();
        mostrar(INICIO);
        registrarActividad(); // marca la hora de inicio como última actividad
        actualizarTiempoRestante();
    }

    @Override
    public void abrir(String codigoModulo) {
        if (usuario == null) {
            return;
        }
        if (INICIO.equals(codigoModulo)) {
            if (panelInicio instanceof PanelModulo pm) {
                pm.alMostrar();
            }
            mostrar(INICIO);
            resaltar(INICIO);
            registrarActividad();
            actualizarTiempoRestante();
            return;
        }
        Seguridad.ModuloSistema modulo = Seguridad.modulo(codigoModulo);
        try {
            Seguridad.verificar(usuario.getRol(), modulo);
        } catch (SecurityException e) {
            UiUtil.advertir(this, e.getMessage());
            return;
        }
        JPanel panel = paneles.get(modulo.getCodigo());
        if (panel == null) {
            UiUtil.advertir(this, "Su rol no tiene acceso a este módulo.");
            return;
        }
        if (panel instanceof PanelModulo pm) {
            pm.alMostrar();
        }
        mostrar(modulo.getCodigo());
        resaltar(modulo.getCodigo());
        registrarActividad();
        actualizarTiempoRestante();
    }

    @Override
    public void abrirBoleta(String numero) {
        if (usuario == null || !Seguridad.tieneAcceso(usuario.getRol(),
                Seguridad.ModuloSistema.BOLETA)) {
            return;
        }
        abrir("BOLETA");
        JPanel panel = paneles.get("BOLETA");
        if (panel instanceof PanelBoleta boleta) {
            boleta.cargar(numero);
        }
        registrarActividad();
        actualizarTiempoRestante();
    }

    @Override
    public void actualizarMenu() {
        barra.removeAll();
        barra.add(botonMenu("Inicio", e -> abrir(INICIO), INICIO));
        if (usuario != null) {
            crearPanelesAutorizados();
            for (Modulo modulo : Seguridad.modulosAutorizados(usuario.getRol())) {
                String codigo = modulo.getCodigo();
                if (!INICIO.equals(codigo)) {
                    barra.add(botonMenu(modulo.getNombre(), e -> abrir(codigo), codigo));
                }
            }
        }
        barra.revalidate();
        barra.repaint();
        actualizarTiempoRestante();
    }

    @Override
    public void cerrarSesion() {
        detenerTemporizadorSesion();
        if (usuario == null) {
            mostrar(LOGIN);
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea cerrar la sesión actual?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            // Si cancela, reiniciar el temporizador
            iniciarTemporizadorSesion();
            return;
        }
        usuario = null;
        limpiarPaneles();
        panelInicio.setUsuario(null);
        lblusuario.setText("Sesión: —");
        lblTiempoRestante.setText("Tiempo restante: —");
        setTitle("Minimarket Davidvelz");
        panelLogin.reiniciar();
        actualizarMenu();
        mostrar(LOGIN);
    }

    @Override
    public Usuario getUsuario() {
        return usuario;
    }

    private void limpiarPaneles() {
        for (JPanel panel : paneles.values()) {
            area.remove(panel);
        }
        paneles.clear();
    }

    private void crearPanelesAutorizados() {
        for (Modulo modulo : Seguridad.modulosAutorizados(usuario.getRol())) {
            String codigo = modulo.getCodigo();
            if (INICIO.equals(codigo) || paneles.containsKey(codigo)) {
                continue;
            }
            JPanel panel = switch (codigo) {
                case "VENTAS" -> new PanelVenta(this);
                case "CLIENTES" -> new PanelCliente(this);
                case "CATEGORIAS" -> new PanelCategoria(this);
                case "PRODUCTOS" -> new PanelProducto(this);
                case "BOLETA" -> new PanelBoleta(this);
                case "USUARIOS" -> new PanelUsuario(this);
                default -> null;
            };
            if (panel != null) {
                paneles.put(codigo, panel);
                area.add(panel, codigo);
            }
        }
    }

    private JButton botonMenu(String texto, java.awt.event.ActionListener accion, String codigo) {
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setName(codigo);
        boton.addActionListener(accion);
        boton.setFont(Estilo.fuente(13f, false));
        boton.setForeground(Estilo.TEXTO_OSCURO);
        boton.setBackground(null);
        boton.setOpaque(false);
        boton.setBorder(new EmptyBorder(10, 12, 10, 12));
        return boton;
    }

    private void resaltar(String codigo) {
        for (java.awt.Component c : barra.getComponents()) {
            if (c instanceof JButton b) {
                boolean activo = codigo.equals(b.getName());
                b.setBackground(activo ? new Color(223, 240, 254) : null);
                b.setForeground(activo ? Estilo.PRIMARIO : Estilo.TEXTO_OSCURO);
                b.setFont(Estilo.fuente(13f, activo));
                b.setOpaque(activo);
            }
        }
    }

    private void mostrar(String codigo) {
        tarjetas.show(area, codigo);
    }
}
