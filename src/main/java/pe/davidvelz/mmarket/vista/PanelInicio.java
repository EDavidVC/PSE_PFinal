package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.config.ConexionBD;
import pe.davidvelz.mmarket.controlador.Seguridad;
import pe.davidvelz.mmarket.model.Modulo;
import pe.davidvelz.mmarket.model.Rol;
import pe.davidvelz.mmarket.model.Usuario;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class PanelInicio extends JPanel implements PanelModulo {

    private final Navegador nav;
    private final JPanel accesos = new JPanel(new GridLayout(0, 2, 14, 14));
    private final JLabel lblTitulo = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblPerfil = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblResumen = new JLabel(" ", SwingConstants.CENTER);
    private Usuario usuario;

    public PanelInicio(Navegador nav) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        setOpaque(true);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(24, 24, 20, 24));

        accesos.setBackground(Estilo.FONDO_PANEL);
        accesos.setOpaque(true);

        lblTitulo.setFont(Estilo.fuenteTitulo(24f));
        lblTitulo.setForeground(Estilo.TEXTO_BLANCO);
        lblPerfil.setFont(Estilo.fuentePequeña(12f));
        lblPerfil.setForeground(Estilo.TEXTO_GRIS);
        lblResumen.setFont(Estilo.fuentePequeña(11f));
        lblResumen.setForeground(Estilo.TEXTO_GRIS);

        JPanel norte = new JPanel(new GridLayout(2, 1, 0, 4));
        norte.setOpaque(false);
        norte.add(lblTitulo);
        norte.add(lblPerfil);

        add(norte, BorderLayout.NORTH);
        add(UiUtil.scroll(accesos, Estilo.FONDO_PANEL), BorderLayout.CENTER);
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
            accesos.revalidate();
            accesos.repaint();
            return;
        }
        Rol rol = usuario.getRol();
        lblTitulo.setText("Bienvenido, " + usuario.getNombre());
        lblPerfil.setText("Perfil activo: " + rol.getEtiqueta()
                + "  ·  Accesos configurados en la base de datos");

        List<Modulo> modulos = Seguridad.modulosAutorizados(rol);
        int cantidad = 0;
        for (Modulo modulo : modulos) {
            if ("INICIO".equals(modulo.getCodigo())) {
                continue;
            }
            String codigo = modulo.getCodigo();
            String html = "<html><b style='font-size:14px'>" + modulo.getNombre() + "</b><br>"
                    + "<span style='font-size:11px'>" + modulo.getDescripcion() + "</span></html>";
            JButton boton = new JButton(html);
            boton.addActionListener(e -> {
                try {
                    nav.abrir(codigo);
                } catch (SecurityException ex) {
                    UiUtil.advertir(this, ex.getMessage());
                }
            });
            UiUtil.estiloBotonTarjeta(boton);
            accesos.add(boton);
            cantidad++;
        }
        if (cantidad == 0) {
            JLabel sinAccesos = new JLabel(
                    "<html><center>Su rol no tiene módulos habilitados.<br>"
                            + "Solicite permisos al administrador.</center></html>",
                    SwingConstants.CENTER);
            sinAccesos.setFont(Estilo.fuente(14f, false));
            sinAccesos.setForeground(Estilo.TEXTO_GRIS);
            accesos.add(sinAccesos);
        }

        String estado = ConexionBD.probarConexion()
                ? "● Conectado a MySQL" : "● Sin conexión a MySQL";
        lblResumen.setText(estado + "   |   Usuario: " + usuario.getUsername()
                + "   |   Módulos disponibles: " + cantidad);
        accesos.revalidate();
        accesos.repaint();
    }
}
