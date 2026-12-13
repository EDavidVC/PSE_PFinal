package pe.davidvelz.mmarket.vista;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Locale;

/**
 * Utilidades pequeñas para no repetir codigo en los formularios.
 * Ahora incluye metodos para aplicar estilos visuales consistentes.
 */
public final class UiUtil {

    private UiUtil() {
    }

    public static String money(BigDecimal valor) {
        return String.format(Locale.US, "S/ %,.2f", valor == null ? BigDecimal.ZERO : valor);
    }

    public static void agregarFila(JPanel panel, GridBagConstraints gbc, int fila,
                                   String etiqueta, JComponent control) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.insets = new Insets(6, 8, 6, 2);
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.insets = new Insets(6, 2, 6, 8);
        panel.add(control, gbc);
    }

    public static void agregarBotones(JPanel panel, GridBagConstraints gbc, int fila,
                                      JComponent... botones) {
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(12, 4, 8, 4);
        for (int i = 0; i < botones.length; i++) {
            gbc.gridx = i;
            panel.add(botones[i], gbc);
        }
    }

    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable tabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.setAutoCreateRowSorter(true);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new java.awt.Dimension(0, 0));
        tabla.setBackground(Estilo.FONDO_TARJETA);
        tabla.setForeground(Estilo.TEXTO_OSCURO);
        tabla.setFont(Estilo.fuente(13f, false));
        tabla.getTableHeader().setBackground(Estilo.FONDO_TABLA_ENCABEZADO);
        tabla.getTableHeader().setForeground(Estilo.TEXTO_BLANCO);
        tabla.getTableHeader().setFont(Estilo.fuente(13f, true));
        tabla.getTableHeader().setReorderingAllowed(false);
        return tabla;
    }

    public static int filaModelo(JTable tabla) {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? -1 : tabla.convertRowIndexToModel(fila);
    }

    public static void advertir(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Dato inválido", JOptionPane.WARNING_MESSAGE);
    }

    public static void informar(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void errorBD(Component padre, String contexto, SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(padre,
                contexto + ".\nDetalle técnico: " + e.getMessage(),
                "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }

    // ==================== NUEVOS METODOS DE ESTILO ====================

    /** Estiliza un botón primario (azul corporativo). */
    public static void estiloBotonPrimario(JButton btn) {
        btn.setBackground(Estilo.PRIMARIO);
        btn.setForeground(Estilo.TEXTO_BLANCO);
        btn.setFont(Estilo.fuente(13f, true));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    /** Estiliza un botón secundario (gris suave). */
    public static void estiloBotonSecundario(JButton btn) {
        btn.setBackground(Estilo.PRIMARIO_CLARO);
        btn.setForeground(Estilo.TEXTO_BLANCO);
        btn.setFont(Estilo.fuente(13f, false));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    /** Estiliza un botón de peligro (rojo). */
    public static void estiloBotonPeligro(JButton btn) {
        btn.setBackground(Estilo.PELIGRO);
        btn.setForeground(Estilo.TEXTO_BLANCO);
        btn.setFont(Estilo.fuente(13f, true));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    /** Estiliza un botón de éxito (verde). */
    public static void estiloBotonExito(JButton btn) {
        btn.setBackground(Estilo.EXITO);
        btn.setForeground(Estilo.TEXTO_BLANCO);
        btn.setFont(Estilo.fuente(13f, true));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    /** Aplica borde suave y fondo blanco a un campo de texto. */
    public static void estiloCampoTexto(JTextField campo) {
        campo.setFont(Estilo.fuente(13f, false));
        campo.setBorder(new EmptyBorder(6, 8, 6, 8));
        campo.setBackground(Color.WHITE);
        campo.setForeground(Estilo.TEXTO_OSCURO);
    }

    /** Centra el contenido de las celdas de la tabla (opcional para columnas numéricas). */
    public static DefaultTableCellRenderer rendererCentrado() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.CENTER);
        return renderer;
    }
}
