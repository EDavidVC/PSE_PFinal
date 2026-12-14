package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.LoginController;
import pe.davidvelz.mmarket.model.ResultadoLogin;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

public class PanelLogin extends JPanel {

    private final Navegador nav;
    private final LoginController controlador = new LoginController();
    private final JTextField txtUsuario = new JTextField(20);
    private final JPasswordField txtClave = new JPasswordField(20);
    private final JButton btnIngresar = new JButton("Ingresar");
    private final JButton btnSalir = new JButton("Salir");
    private final JLabel lblEstado = new JLabel("Ingrese sus credenciales", SwingConstants.CENTER);

    private int intentosSesion;
    private boolean bloqueado;

    public PanelLogin(Navegador nav) {
        this.nav = nav;
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO_PANEL);
        setOpaque(true);
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(10, 18));
        principal.setOpaque(false);
        principal.setBorder(new EmptyBorder(60, 120, 60, 120));

        JLabel titulo = new JLabel("MINIMARKET DAVIDVELZ", SwingConstants.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(28f));
        titulo.setForeground(Estilo.TEXTO_BLANCO);

        JLabel subtitulo = new JLabel("Sistema de Punto de Venta", SwingConstants.CENTER);
        subtitulo.setFont(Estilo.fuentePequeña(14f));
        subtitulo.setForeground(Estilo.TEXTO_GRIS);

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 4));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(subtitulo);
        principal.add(encabezado, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(true);
        formulario.setBackground(Estilo.FONDO_TARJETA);
        formulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                "Acceso al sistema",
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                Estilo.fuente(14f, true),
                Estilo.TEXTO_GRIS_CLARO));
        GridBagConstraints gbc = new GridBagConstraints();
        UiUtil.agregarFila(formulario, gbc, 0, "Usuario:", txtUsuario);
        UiUtil.agregarFila(formulario, gbc, 1, "Contraseña:", txtClave);
        UiUtil.agregarBotones(formulario, gbc, 2, btnIngresar, btnSalir);
        principal.add(formulario, BorderLayout.CENTER);

        lblEstado.setFont(Estilo.fuente(12f, false));
        lblEstado.setForeground(Estilo.TEXTO_GRIS);
        principal.add(lblEstado, BorderLayout.SOUTH);
        return principal;
    }

    private void registrarEventos() {
        btnIngresar.addActionListener(e -> intentarIngresar());
        txtClave.addActionListener(e -> intentarIngresar());
        btnSalir.addActionListener(e -> confirmarSalida());

        UiUtil.estiloCampoTexto(txtUsuario);
        UiUtil.estiloCampoTexto(txtClave);
        UiUtil.estiloBotonPrimario(btnIngresar);
        UiUtil.estiloBotonSecundario(btnSalir);

        txtUsuario.setPreferredSize(new Dimension(250, 38));
        txtClave.setPreferredSize(new Dimension(250, 38));
        btnIngresar.setPreferredSize(new Dimension(130, 40));
        btnSalir.setPreferredSize(new Dimension(130, 40));
    }

    public void reiniciar() {
        bloqueado = false;
        intentosSesion = 0;
        txtUsuario.setText("");
        txtClave.setText("");
        txtUsuario.setEnabled(true);
        txtClave.setEnabled(true);
        btnIngresar.setEnabled(true);
        lblEstado.setText("Ingrese sus credenciales");
        lblEstado.setForeground(Estilo.TEXTO_GRIS);
        txtUsuario.requestFocus();
    }

    private void intentarIngresar() {
        if (bloqueado) {
            return;
        }
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        if (usuario.isEmpty() || clave.isEmpty()) {
            UiUtil.advertir(this, "Ingrese usuario y contraseña.");
            return;
        }

        btnIngresar.setEnabled(false);
        try {
            ResultadoLogin resultado = controlador.iniciarSesion(usuario, clave);
            switch (resultado.getEstado()) {
                case OK -> {
                    nav.ingresar(resultado.getUsuario());
                    return;
                }
                case BLOQUEADO -> bloquear("El usuario está bloqueado. Solicite el desbloqueo al administrador.");
                case INACTIVO -> UiUtil.advertir(this, "El usuario está inactivo.");
                case FUERA_DE_TURNO -> mostrarFueraDeTurno(resultado);
                case USUARIO_NO_EXISTE, CLAVE_INCORRECTA -> registrarFallo(resultado);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1045) {
                UiUtil.mostrarError(this, "Configuración de base de datos pendiente",
                        "MySQL rechazó al usuario de la aplicación 'davidvelz'.\n\n"
                                + "Ejecute: mysql -u davidvelz -p < sql/01_crear_base_datos.sql");
            } else {
                UiUtil.errorBD(this, "No se pudo validar el ingreso", e);
            }
        } finally {
            if (!bloqueado) {
                btnIngresar.setEnabled(true);
            }
        }
    }

    private void mostrarFueraDeTurno(ResultadoLogin resultado) {
        String horario = resultado.getUsuario() == null
                ? "" : resultado.getUsuario().describirVentanaTurno();
        lblEstado.setText("Fuera de su turno");
        lblEstado.setForeground(Estilo.ADVERTENCIA);
        UiUtil.mostrarAviso(this,
                "No puede ingresar fuera de su horario de turno.\n\n"
                        + "Turno asignado: " + horario
                        + "\n\nPuede ingresar desde 10 minutos antes y hasta 20 minutos después para cerrar caja.",
                "Fuera de turno");
    }

    private void registrarFallo(ResultadoLogin resultado) {
        intentosSesion++;
        if (intentosSesion >= 3 || resultado.getIntentosRestantes() == 0) {
            bloquear("Acceso bloqueado después de 3 intentos fallidos.");
            return;
        }
        int restantes = Math.min(resultado.getIntentosRestantes(), 3 - intentosSesion);
        lblEstado.setText("Intentos fallidos: " + intentosSesion + " de 3");
        lblEstado.setForeground(Estilo.PELIGRO);
        UiUtil.advertir(this, "Usuario o contraseña incorrectos.\nIntentos restantes: " + restantes);
        txtClave.setText("");
        txtClave.requestFocus();
    }

    private void bloquear(String mensaje) {
        bloqueado = true;
        txtUsuario.setEnabled(false);
        txtClave.setEnabled(false);
        btnIngresar.setEnabled(false);
        lblEstado.setText("ACCESO BLOQUEADO");
        lblEstado.setForeground(Estilo.PELIGRO);
        UiUtil.mostrarError(this, "Acceso bloqueado", mensaje);
    }

    private void confirmarSalida() {
        if (UiUtil.confirmar(this, "¿Desea salir del sistema?", "Salir")) {
            System.exit(0);
        }
    }
}
