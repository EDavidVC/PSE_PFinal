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
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PanelInicio extends JPanel implements PanelModulo {

    private final Navegador nav;
    private final JPanel accesos = new JPanel(new GridLayout(0, 2, 14, 14));
    private final JLabel lblResumen = new JLabel(" ", SwingConstants.CENTER);
    private Usuario usuario;

    public PanelInicio(Navegador nav) {
        this.nav = nav;
        setBackground(Estilo.FONDO_PANEL);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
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
        titulo.setFont(Estilo.fuenteTitulo(24f));
        titulo.setForeground(Estilo.PRIMARIO_MUY_OSCURO);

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
            // Estilo de botón de acceso
            boton.setFont(Estilo.fuente(14f, false));
            boton.setForeground(Estilo.TEXTO_OSCURO);
            boton.setBackground(Estilo.FONDO_TARJETA);
            boton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)));
            boton.setFocusPainted(false);
            boton.setOpaque(true);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            boton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evt) {
                    boton.setBackground(new Color(223, 240, 254));
                }

                @Override
                public void mouseExited(MouseEvent evt) {
                    boton.setBackground(Estilo.FONDO_TARJETA);
                }
            });
            accesos.add(boton);
            cantidad++;
        }
        if (cantidad == 0) {
            JLabel sinAccesos = new JLabel(
                    "<html><center>Su rol no tiene módulos habilitados.<br>Solicite permisos al administrador.</center></html>",
                    SwingConstants.CENTER);
            sinAccesos.setFont(Estilo.fuente(14f, false));
            sinAccesos.setForeground(Estilo.TEXTO_GRIS);
            accesos.add(sinAccesos);
        }

        removeAll();
        JPanel norte = new JPanel(new BorderLayout(4, 4));
        norte.setBackground(Estilo.FONDO_PANEL);
        norte.add(titulo, BorderLayout.NORTH);
        JLabel perfil = new JLabel("Perfil activo: " + rol.getEtiqueta()
                + "  ·  Accesos configurados en la base de datos", SwingConstants.CENTER);
        perfil.setFont(Estilo.fuentePequeña(12f));
        perfil.setForeground(Estilo.TEXTO_GRIS);
        norte.add(perfil, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);
        accesos.setBackground(Estilo.FONDO_PANEL);
        add(new JScrollPane(accesos), BorderLayout.CENTER);
        add(lblResumen, BorderLayout.SOUTH);

        String estado = ConexionBD.probarConexion() ? "● Conectado a MySQL" : "● Sin conexión a MySQL";
        lblResumen.setFont(Estilo.fuentePequeña(11f));
        lblResumen.setForeground(Estilo.TEXTO_GRIS);
        lblResumen.setText(estado + "   |   Usuario: " + usuario.getUsername()
                + "   |   Módulos disponibles: " + cantidad);
        revalidate();
        repaint();
    }
}
