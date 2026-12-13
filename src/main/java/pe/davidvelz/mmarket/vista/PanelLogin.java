package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.controlador.LoginController;
import pe.davidvelz.mmarket.model.ResultadoLogin;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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
        add(crearContenido(), BorderLayout.CENTER);
        registrarEventos();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setOpaque(false);
        principal.setBorder(new EmptyBorder(40, 60, 40, 60));

        JLabel titulo = new JLabel("MINIMARKET DAVIDVELZ", SwingConstants.CENTER);
        titulo.setFont(Estilo.fuenteTitulo(24f));
        titulo.setForeground(Estilo.PRIMARIO_MUY_OSCURO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel subtituloPanel = new JPanel(new BorderLayout());
        subtituloPanel.setOpaque(false);
        JLabel subtitulo = new JLabel("Sistema de Punto de Venta", SwingConstants.CENTER);
        subtitulo.setFont(Estilo.fuentePequeña(13f));
        subtitulo.setForeground(Estilo.TEXTO_GRIS);
        subtituloPanel.add(subtitulo, BorderLayout.CENTER);
        principal.add(subtituloPanel, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        formulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                "Acceso al sistema",
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                Estilo.fuente(14f, true),
                Estilo.TEXTO_GRIS));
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

        // Aplicar estilos a componentes
        UiUtil.estiloCampoTexto(txtUsuario);
        UiUtil.estiloCampoTexto(txtClave);
        UiUtil.estiloBotonPrimario(btnIngresar);
        UiUtil.estiloBotonSecundario(btnSalir);

        txtUsuario.setPreferredSize(new java.awt.Dimension(250, 36));
        txtClave.setPreferredSize(new java.awt.Dimension(250, 36));
        btnIngresar.setPreferredSize(new java.awt.Dimension(120, 38));
        btnSalir.setPreferredSize(new java.awt.Dimension(120, 38));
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
                case USUARIO_NO_EXISTE, CLAVE_INCORRECTA -> registrarFallo(resultado);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1045) {
                JOptionPane.showMessageDialog(this,
                        "MySQL rechazó al usuario de la aplicación 'davidvelz'.\n\n"
                                + "Ejecute: mysql -u davidvelz -p < sql/01_crear_base_datos.sql",
                        "Configuración de base de datos pendiente", JOptionPane.ERROR_MESSAGE);
            } else {
                UiUtil.errorBD(this, "No se pudo validar el ingreso", e);
            }
        } finally {
            if (!bloqueado) {
                btnIngresar.setEnabled(true);
            }
        }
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
        JOptionPane.showMessageDialog(this, mensaje, "Acceso bloqueado", JOptionPane.ERROR_MESSAGE);
    }

    private void confirmarSalida() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea salir del sistema?", "Salir", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
