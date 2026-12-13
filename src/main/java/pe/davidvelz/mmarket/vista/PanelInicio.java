package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.controlador.Seguridad;
import pe.davidvelz.mmarket.model.Modulo;
import pe.davidvelz.mmarket.model.Rol;
import pe.davidvelz.mmarket.model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class PanelInicio extends JPanel implements PanelModulo {

    private final Navegador nav;
    private final JPanel accesos = new JPanel(new GridLayout(0, 2, 12, 12));
    private final JLabel lblResumen = new JLabel(" ", SwingConstants.CENTER);
    private Usuario usuario;

    public PanelInicio(Navegador nav) {
        this.nav = nav;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 22));
        add(new JScrollPane(accesos), BorderLayout.CENTER);
        add(lblResumen, BorderLayout.SOUTH);
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public void alMostrar() {
        construir();
    }

    private void construir() {
        accesos.removeAll();
        if (usuario == null) {
            return;
        }
        Rol rol = usuario.getRol();
        JLabel titulo = new JLabel("Bienvenido, " + usuario.getNombre(), SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));

        java.util.List<Modulo> modulos = Seguridad.modulosAutorizados(rol);
        int cantidad = 0;
        for (Modulo modulo : modulos) {
            if ("INICIO".equals(modulo.getCodigo())) {
                continue;
            }
            String codigo = modulo.getCodigo();
            String html = "<html><b style='font-size:14px'>" + modulo.getNombre() + "</b><br>"
                        + "<small>" + modulo.getDescripcion() + "</small></html>";
            JButton boton = new JButton(html);
            boton.setHorizontalAlignment(SwingConstants.LEFT);
            boton.addActionListener(e -> {
                try {
                    nav.abrir(codigo);
                } catch (SecurityException ex) {
                    UiUtil.advertir(this, ex.getMessage());
                }
            });
            accesos.add(boton);
            cantidad++;
        }
        if (cantidad == 0) {
            JLabel sinAccesos = new JLabel(
                    "Su rol no tiene módulos habilitados. Solicite permisos al administrador.",
                    SwingConstants.CENTER);
            accesos.add(sinAccesos);
        }

        removeAll();
        JPanel norte = new JPanel(new BorderLayout(4, 4));
        norte.add(titulo, BorderLayout.NORTH);
        norte.add(new JLabel("Perfil activo: " + rol.getEtiqueta()
                + "  ·  Accesos configurados en la base de datos", SwingConstants.CENTER),
                BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(accesos), BorderLayout.CENTER);
        add(lblResumen, BorderLayout.SOUTH);

        String estado = ConexionBD.probarConexion() ? "● Conectado a MySQL" : "● Sin conexión a MySQL";
        lblResumen.setText(estado + "   |   Usuario: " + usuario.getUsername()
                + "   |   Módulos disponibles: " + cantidad);
        revalidate();
        repaint();
    }
}
