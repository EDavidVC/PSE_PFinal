package pe.davidvelz.mmarket.vista;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Locale;

/**
 * Utilidades pequeñas para no repetir codigo en los formularios.
 * Incluye el tema oscuro global y metodos para aplicar estilos visuales
 * consistentes a botones, campos, combos, tablas, listas y checkboxes.
 */
public final class UiUtil {

    private UiUtil() {
    }

    // ==================== TEMA GLOBAL ====================

    /**
     * Aplica el tema oscuro a todos los componentes Swing mediante los valores
     * por defecto de UIManager. Debe llamarse DESPUES de cambiar el Look and Feel
     * y ANTES de crear la primera ventana.
     */
    public static void aplicarTemaGlobal() {
        Color fondo = Estilo.FONDO_PANEL;
        Color lateral = Estilo.FONDO_LATERAL;
        Color tarjeta = Estilo.FONDO_TARJETA;
        Color campo = Estilo.FONDO_CAMPO;
        Color texto = Estilo.TEXTO_BLANCO;
        Color textoSuave = Estilo.TEXTO_GRIS_CLARO;
        Color textoGris = Estilo.TEXTO_GRIS;
        Color deshabilitado = Estilo.TEXTO_DESHABILITADO;
        Color primario = Estilo.PRIMARIO;
        Color primarioClaro = Estilo.PRIMARIO_CLARO;
        Color borde = Estilo.BORDE_SUAVE;
        Color bordeMedio = Estilo.BORDE_MEDIO;
        Color seleccion = Estilo.FONDO_SELECCION;

        UIManager.put("Panel.background", new ColorUIResource(fondo));
        UIManager.put("Panel.foreground", new ColorUIResource(textoSuave));

        UIManager.put("OptionPane.background", new ColorUIResource(fondo));
        UIManager.put("OptionPane.foreground", new ColorUIResource(texto));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(texto));
        UIManager.put("OptionPane.messageFont", Estilo.fuente(13f, false));
        UIManager.put("OptionPane.buttonFont", Estilo.fuente(13f, false));

        UIManager.put("Viewport.background", new ColorUIResource(tarjeta));
        UIManager.put("Viewport.foreground", new ColorUIResource(textoSuave));
        UIManager.put("ScrollPane.background", new ColorUIResource(fondo));
        UIManager.put("ScrollPane.foreground", new ColorUIResource(texto));
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(borde));
        UIManager.put("ScrollPane.viewportBorder", BorderFactory.createEmptyBorder());

        UIManager.put("Label.background", new ColorUIResource(fondo));
        UIManager.put("Label.foreground", new ColorUIResource(textoSuave));
        UIManager.put("Label.disabledForeground", new ColorUIResource(textoGris));
        UIManager.put("Label.font", Estilo.fuente(13f, false));

        UIManager.put("Button.background", new ColorUIResource(tarjeta));
        UIManager.put("Button.foreground", new ColorUIResource(texto));
        UIManager.put("Button.disabledText", new ColorUIResource(deshabilitado));
        UIManager.put("Button.disabledShadow", new ColorUIResource(fondo));
        UIManager.put("Button.select", new ColorUIResource(primarioClaro));
        UIManager.put("Button.focus", new ColorUIResource(primarioClaro));
        UIManager.put("Button.font", Estilo.fuente(13f, true));
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.is3D", Boolean.FALSE);

        UIManager.put("CheckBox.background", new ColorUIResource(fondo));
        UIManager.put("CheckBox.foreground", new ColorUIResource(textoSuave));
        UIManager.put("CheckBox.disabledText", new ColorUIResource(deshabilitado));
        UIManager.put("CheckBox.font", Estilo.fuente(13f, false));
        UIManager.put("CheckBox.focus", new ColorUIResource(primarioClaro));

        UIManager.put("RadioButton.background", new ColorUIResource(fondo));
        UIManager.put("RadioButton.foreground", new ColorUIResource(textoSuave));
        UIManager.put("RadioButton.disabledText", new ColorUIResource(deshabilitado));

        UIManager.put("ComboBox.background", new ColorUIResource(campo));
        UIManager.put("ComboBox.foreground", new ColorUIResource(texto));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(primario));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(texto));
        UIManager.put("ComboBox.disabledBackground", new ColorUIResource(fondo));
        UIManager.put("ComboBox.disabledForeground", new ColorUIResource(deshabilitado));
        UIManager.put("ComboBox.buttonBackground", new ColorUIResource(bordeMedio));
        UIManager.put("ComboBox.buttonDarkShadow", new ColorUIResource(lateral));
        UIManager.put("ComboBox.buttonHighlight", new ColorUIResource(primarioClaro));
        UIManager.put("ComboBox.buttonShadow", new ColorUIResource(borde));
        UIManager.put("ComboBox.font", Estilo.fuente(13f, false));

        UIManager.put("TextField.background", new ColorUIResource(campo));
        UIManager.put("TextField.foreground", new ColorUIResource(texto));
        UIManager.put("TextField.caretForeground", new ColorUIResource(texto));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(primario));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(texto));
        UIManager.put("TextField.inactiveBackground", new ColorUIResource(Estilo.FONDO_CAMPO_INACTIVO));
        UIManager.put("TextField.inactiveForeground", new ColorUIResource(textoGris));
        UIManager.put("TextField.disabledBackground", new ColorUIResource(Estilo.FONDO_CAMPO_INACTIVO));
        UIManager.put("TextField.disabledForeground", new ColorUIResource(deshabilitado));
        UIManager.put("TextField.font", Estilo.fuente(13f, false));

        UIManager.put("PasswordField.background", new ColorUIResource(campo));
        UIManager.put("PasswordField.foreground", new ColorUIResource(texto));
        UIManager.put("PasswordField.caretForeground", new ColorUIResource(texto));
        UIManager.put("PasswordField.selectionBackground", new ColorUIResource(primario));
        UIManager.put("PasswordField.selectionForeground", new ColorUIResource(texto));
        UIManager.put("PasswordField.inactiveBackground", new ColorUIResource(Estilo.FONDO_CAMPO_INACTIVO));
        UIManager.put("PasswordField.inactiveForeground", new ColorUIResource(textoGris));
        UIManager.put("PasswordField.disabledBackground", new ColorUIResource(Estilo.FONDO_CAMPO_INACTIVO));
        UIManager.put("PasswordField.disabledForeground", new ColorUIResource(deshabilitado));

        UIManager.put("TextArea.background", new ColorUIResource(lateral));
        UIManager.put("TextArea.foreground", new ColorUIResource(texto));
        UIManager.put("TextArea.caretForeground", new ColorUIResource(texto));
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(primario));
        UIManager.put("TextArea.selectionForeground", new ColorUIResource(texto));

        UIManager.put("Table.background", new ColorUIResource(tarjeta));
        UIManager.put("Table.foreground", new ColorUIResource(textoSuave));
        UIManager.put("Table.selectionBackground", new ColorUIResource(seleccion));
        UIManager.put("Table.selectionForeground", new ColorUIResource(texto));
        UIManager.put("Table.gridColor", new ColorUIResource(borde));
        UIManager.put("Table.font", Estilo.fuente(13f, false));
        UIManager.put("Table.focusCellHighlightBorder",
                BorderFactory.createLineBorder(primarioClaro));
        UIManager.put("TableHeader.background", new ColorUIResource(Estilo.FONDO_TABLA_ENCABEZADO));
        UIManager.put("TableHeader.foreground", new ColorUIResource(texto));
        UIManager.put("TableHeader.font", Estilo.fuente(13f, true));
        UIManager.put("TableHeader.cellBorder", BorderFactory.createEmptyBorder(6, 8, 6, 8));

        UIManager.put("TabbedPane.background", new ColorUIResource(fondo));
        UIManager.put("TabbedPane.foreground", new ColorUIResource(textoSuave));
        UIManager.put("TabbedPane.selected", new ColorUIResource(tarjeta));
        UIManager.put("TabbedPane.selectHighlight", new ColorUIResource(primarioClaro));
        UIManager.put("TabbedPane.tabAreaBackground", new ColorUIResource(fondo));
        UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(fondo));
        UIManager.put("TabbedPane.focus", new ColorUIResource(primarioClaro));
        UIManager.put("TabbedPane.light", new ColorUIResource(borde));
        UIManager.put("TabbedPane.highlight", new ColorUIResource(bordeMedio));
        UIManager.put("TabbedPane.shadow", new ColorUIResource(lateral));
        UIManager.put("TabbedPane.darkShadow", new ColorUIResource(lateral));
        UIManager.put("TabbedPane.font", Estilo.fuente(13f, true));

        UIManager.put("SplitPane.background", new ColorUIResource(fondo));
        UIManager.put("SplitPane.foreground", new ColorUIResource(texto));
        UIManager.put("SplitPane.dividerSize", 8);
        UIManager.put("SplitPaneDivider.border", BorderFactory.createLineBorder(borde));
        UIManager.put("SplitPaneDivider.draggingColor", primarioClaro);

        UIManager.put("List.background", new ColorUIResource(campo));
        UIManager.put("List.foreground", new ColorUIResource(textoSuave));
        UIManager.put("List.selectionBackground", new ColorUIResource(primario));
        UIManager.put("List.selectionForeground", new ColorUIResource(texto));
        UIManager.put("List.font", Estilo.fuente(13f, false));

        UIManager.put("TitledBorder.titleColor", new ColorUIResource(textoSuave));
        UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(borde));
        UIManager.put("TitledBorder.font", Estilo.fuente(13f, true));

        UIManager.put("ScrollBar.background", new ColorUIResource(fondo));
        UIManager.put("ScrollBar.foreground", new ColorUIResource(bordeMedio));
        UIManager.put("ScrollBar.thumb", new ColorUIResource(bordeMedio));
        UIManager.put("ScrollBar.track", new ColorUIResource(lateral));
        UIManager.put("ScrollBar.thumbDarkShadow", new ColorUIResource(lateral));
        UIManager.put("ScrollBar.thumbHighlight", new ColorUIResource(bordeMedio));
        UIManager.put("ScrollBar.thumbShadow", new ColorUIResource(lateral));

        UIManager.put("ToolTip.background", new ColorUIResource(tarjeta));
        UIManager.put("ToolTip.foreground", new ColorUIResource(texto));
        UIManager.put("ToolTip.font", Estilo.fuente(12f, false));

        UIManager.put("Separator.background", new ColorUIResource(borde));
        UIManager.put("Separator.foreground", new ColorUIResource(borde));
        UIManager.put("ProgressBar.background", new ColorUIResource(fondo));
        UIManager.put("ProgressBar.foreground", new ColorUIResource(primarioClaro));
    }

    // ==================== UTILIDADES GENERALES ====================

    public static String money(BigDecimal valor) {
        return String.format(Locale.US, "S/ %,.2f", valor == null ? BigDecimal.ZERO : valor);
    }

    /** Mezcla dos colores. factorB = 0 devuelve a, factorB = 1 devuelve b. */
    public static Color mezclar(Color a, Color b, float factorB) {
        float f = Math.max(0f, Math.min(1f, factorB));
        int r = Math.round(a.getRed() * (1f - f) + b.getRed() * f);
        int g = Math.round(a.getGreen() * (1f - f) + b.getGreen() * f);
        int bl = Math.round(a.getBlue() * (1f - f) + b.getBlue() * f);
        return new Color(r, g, bl);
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
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(26);
        tabla.setAutoCreateRowSorter(true);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setBackground(Estilo.FONDO_TARJETA);
        tabla.setForeground(Estilo.TEXTO_GRIS_CLARO);
        tabla.setSelectionBackground(Estilo.FONDO_SELECCION);
        tabla.setSelectionForeground(Estilo.TEXTO_BLANCO);
        tabla.setGridColor(Estilo.BORDE_SUAVE);
        tabla.setFont(Estilo.fuente(13f, false));
        tabla.setOpaque(true);
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(Object.class, new CeldaRenderer());

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(Estilo.FONDO_TABLA_ENCABEZADO);
        header.setForeground(Estilo.TEXTO_BLANCO);
        header.setFont(Estilo.fuente(13f, true));
        header.setReorderingAllowed(false);
        header.setOpaque(true);
        header.setDefaultRenderer(new EncabezadoRenderer());
        return tabla;
    }

    public static int filaModelo(JTable tabla) {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? -1 : tabla.convertRowIndexToModel(fila);
    }

    public static void advertir(Component padre, String mensaje) {
        mostrarMensaje(padre, "Dato inválido", mensaje);
    }

    public static void informar(Component padre, String mensaje) {
        mostrarMensaje(padre, "Información", mensaje);
    }

    public static void mostrarAviso(Component padre, String mensaje, String titulo) {
        mostrarMensaje(padre, titulo, mensaje);
    }

    public static void mostrarError(Component padre, String titulo, String mensaje) {
        mostrarMensaje(padre, titulo, mensaje);
    }

    public static void errorBD(Component padre, String contexto, SQLException e) {
        e.printStackTrace();
        mostrarMensaje(padre, "Error de base de datos",
                contexto + ".\nDetalle técnico: " + e.getMessage());
    }

    /** Muestra un diálogo de confirmación con botones Sí y No. */
    public static boolean confirmar(Component padre, String mensaje, String titulo) {
        return dialogo(padre, titulo, mensaje, true);
    }

    /** Muestra un diálogo informativo con un único botón Aceptar. */
    private static void mostrarMensaje(Component padre, String titulo, String mensaje) {
        dialogo(padre, titulo, mensaje, false);
    }

    private static boolean dialogo(Component padre, String titulo, String mensaje,
                                   boolean confirmacion) {
        Window dueno = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        JDialog dialogo = new JDialog(dueno, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialogo.setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(Estilo.FONDO_PANEL);
        raiz.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel etiqueta = new JLabel("<html><div style='width: 380px'>"
                + escaparHtml(mensaje).replace("\n", "<br>") + "</div></html>");
        etiqueta.setForeground(Estilo.TEXTO_BLANCO);
        etiqueta.setFont(Estilo.fuente(13f, false));
        raiz.add(etiqueta, BorderLayout.CENTER);

        boolean[] respuesta = {false};
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);

        if (confirmacion) {
            JButton no = new JButton("No");
            estiloBotonSecundario(no);
            no.addActionListener(e -> dialogo.dispose());
            JButton si = new JButton("Sí");
            estiloBotonPrimario(si);
            si.addActionListener(e -> {
                respuesta[0] = true;
                dialogo.dispose();
            });
            acciones.add(no);
            acciones.add(si);
            dialogo.getRootPane().setDefaultButton(si);
        } else {
            JButton aceptar = new JButton("Aceptar");
            estiloBotonPrimario(aceptar);
            aceptar.addActionListener(e -> dialogo.dispose());
            acciones.add(aceptar);
            dialogo.getRootPane().setDefaultButton(aceptar);
        }

        raiz.add(acciones, BorderLayout.SOUTH);
        dialogo.setContentPane(raiz);
        dialogo.getRootPane().setBorder(BorderFactory.createLineBorder(Estilo.BORDE_MEDIO));
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
        return respuesta[0];
    }

    private static String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ==================== BOTONES ====================

    /** Estiliza un botón primario (azul índigo). */
    public static void estiloBotonPrimario(JButton btn) {
        prepararBoton(btn, Estilo.PRIMARIO, Estilo.TEXTO_BLANCO, true);
    }

    /** Estiliza un botón secundario (azul claro). */
    public static void estiloBotonSecundario(JButton btn) {
        prepararBoton(btn, Estilo.PRIMARIO_OSCURO, Estilo.TEXTO_BLANCO, false);
    }

    /** Estiliza un botón de peligro (rojo). */
    public static void estiloBotonPeligro(JButton btn) {
        prepararBoton(btn, Estilo.PELIGRO_BOTON, Estilo.TEXTO_BLANCO, true);
    }

    /** Estiliza un botón de éxito (verde). */
    public static void estiloBotonExito(JButton btn) {
        prepararBoton(btn, Estilo.EXITO_BOTON, Estilo.TEXTO_BLANCO, true);
    }

    /** Estiliza un botón de tarjeta para los accesos rápidos del inicio. */
    public static void estiloBotonTarjeta(JButton btn) {
        btn.setBackground(Estilo.FONDO_TARJETA);
        btn.setForeground(Estilo.TEXTO_GRIS_CLARO);
        btn.setFont(Estilo.fuente(13f, false));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_MEDIO, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        instalarUiPlana(btn);
    }

    /** Estiliza un botón de menú lateral, resaltado o no. */
    public static void estiloBotonMenu(JButton btn, boolean activo) {
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(Estilo.fuente(13f, activo));
        btn.setForeground(activo ? Estilo.TEXTO_BLANCO : Estilo.TEXTO_GRIS_CLARO);
        btn.setBackground(activo ? Estilo.PRIMARIO : Estilo.FONDO_LATERAL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setBorder(new EmptyBorder(11, 14, 11, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        instalarUiPlana(btn);
    }

    private static void prepararBoton(JButton btn, Color fondo, Color texto, boolean negrita) {
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFont(Estilo.fuente(13f, negrita));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        instalarUiPlana(btn);
    }

    private static void instalarUiPlana(AbstractButton btn) {
        if (!(btn.getUI() instanceof BotonPlanoUI)) {
            btn.setUI(new BotonPlanoUI());
        }
    }

    // ==================== CAMPOS, COMBOS, CHECKS Y ÁREAS ====================

    /** Aplica borde y colores oscuros a un campo de texto. */
    public static void estiloCampoTexto(JTextField campo) {
        campo.setFont(Estilo.fuente(13f, false));
        campo.setBackground(Estilo.FONDO_CAMPO);
        campo.setForeground(Estilo.TEXTO_BLANCO);
        campo.setCaretColor(Estilo.TEXTO_BLANCO);
        campo.setSelectionColor(Estilo.PRIMARIO);
        campo.setSelectedTextColor(Estilo.TEXTO_BLANCO);
        campo.setDisabledTextColor(Estilo.TEXTO_GRIS);
        campo.setOpaque(true);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_MEDIO),
                new EmptyBorder(6, 8, 6, 8)));
    }

    /** Aplica colores oscuros al combo y a su editor, sin cambiar el renderer. */
    public static void estiloComboBase(JComboBox<?> combo) {
        combo.setFont(Estilo.fuente(13f, false));
        combo.setBackground(Estilo.FONDO_CAMPO);
        combo.setForeground(Estilo.TEXTO_BLANCO);
        combo.setOpaque(true);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_MEDIO),
                new EmptyBorder(2, 6, 2, 6)));
        if (combo.isEditable()) {
            ComboBoxEditor editor = combo.getEditor();
            if (editor != null && editor.getEditorComponent() instanceof JTextField campo) {
                estiloCampoTexto(campo);
                campo.setBorder(new EmptyBorder(4, 6, 4, 6));
            }
        }
    }

    /** Aplica colores oscuros al combo y usa un renderer oscuro por defecto. */
    public static void estiloCombo(JComboBox<?> combo) {
        estiloComboBase(combo);
        combo.setRenderer(new ComboOscuroRenderer());
    }

    /** Aplica colores a una casilla de verificación. */
    public static void estiloCheck(JCheckBox chk) {
        chk.setOpaque(false);
        chk.setBackground(Estilo.FONDO_PANEL);
        chk.setForeground(Estilo.TEXTO_GRIS_CLARO);
        chk.setFont(Estilo.fuente(13f, false));
        chk.setFocusPainted(false);
    }

    /** Aplica colores oscuros a un área de texto. */
    public static void estiloAreaTexto(JTextArea area) {
        area.setBackground(Estilo.FONDO_LATERAL);
        area.setForeground(Estilo.TEXTO_BLANCO);
        area.setCaretColor(Estilo.TEXTO_BLANCO);
        area.setSelectionColor(Estilo.PRIMARIO);
        area.setSelectedTextColor(Estilo.TEXTO_BLANCO);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        area.setOpaque(true);
    }

    /** Crea un JScrollPane oscuro para cualquier componente. */
    public static JScrollPane scroll(Component vista) {
        return scroll(vista, Estilo.FONDO_TARJETA);
    }

    /** Crea un JScrollPane oscuro indicando el color de fondo del viewport. */
    public static JScrollPane scroll(Component vista, Color fondoVista) {
        JScrollPane sp = new JScrollPane(vista);
        sp.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_SUAVE));
        sp.setBackground(Estilo.FONDO_PANEL);
        sp.setOpaque(true);
        sp.getViewport().setBackground(fondoVista);
        sp.getViewport().setOpaque(true);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // ==================== RENDERERS Y UI INTERNA ====================

    /** Renderer de celdas con fondo y texto oscuros consistentes. */
    private static final class CeldaRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                                                       boolean seleccionado, boolean conFoco,
                                                       int fila, int columna) {
            JLabel celda = (JLabel) super.getTableCellRendererComponent(
                    tabla, valor, seleccionado, conFoco, fila, columna);
            celda.setOpaque(true);
            celda.setBorder(new EmptyBorder(4, 8, 4, 8));
            if (seleccionado) {
                celda.setBackground(tabla.getSelectionBackground());
                celda.setForeground(tabla.getSelectionForeground());
            } else {
                celda.setBackground(Estilo.FONDO_TARJETA);
                celda.setForeground(Estilo.TEXTO_GRIS_CLARO);
            }
            if (valor instanceof Number) {
                celda.setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                celda.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return celda;
        }
    }

    /** Renderer del encabezado de tabla. */
    private static final class EncabezadoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                                                       boolean seleccionado, boolean conFoco,
                                                       int fila, int columna) {
            JLabel celda = (JLabel) super.getTableCellRendererComponent(
                    tabla, valor, seleccionado, conFoco, fila, columna);
            celda.setOpaque(true);
            celda.setBackground(Estilo.FONDO_TABLA_ENCABEZADO);
            celda.setForeground(Estilo.TEXTO_BLANCO);
            celda.setFont(Estilo.fuente(13f, true));
            celda.setHorizontalAlignment(SwingConstants.LEFT);
            celda.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE_MEDIO),
                    new EmptyBorder(7, 8, 7, 8)));
            return celda;
        }
    }

    /** Renderer oscuro para combos. */
    private static final class ComboOscuroRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean seleccionado, boolean conFoco) {
            JLabel celda = (JLabel) super.getListCellRendererComponent(
                    lista, valor, indice, seleccionado, conFoco);
            celda.setOpaque(true);
            celda.setBorder(new EmptyBorder(4, 8, 4, 8));
            if (seleccionado) {
                celda.setBackground(Estilo.PRIMARIO);
                celda.setForeground(Estilo.TEXTO_BLANCO);
            } else {
                celda.setBackground(Estilo.FONDO_CAMPO);
                celda.setForeground(Estilo.TEXTO_GRIS_CLARO);
            }
            return celda;
        }
    }

    /** UI plana con esquinas redondeadas que garantiza el color de fondo del botón. */
    private static final class BotonPlanoUI extends BasicButtonUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton boton = (AbstractButton) c;
            ButtonModel modelo = boton.getModel();
            Color fondo = boton.getBackground();
            if (fondo == null) {
                fondo = Estilo.PRIMARIO;
            }
            if (!boton.isEnabled()) {
                Color padre = boton.getParent() != null && boton.getParent().getBackground() != null
                        ? boton.getParent().getBackground() : Estilo.FONDO_PANEL;
                fondo = mezclar(fondo, padre, 0.62f);
            } else if (modelo.isPressed()) {
                fondo = mezclar(fondo, Color.BLACK, 0.28f);
            } else if (modelo.isRollover()) {
                fondo = mezclar(fondo, Color.WHITE, 0.14f);
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 14, 14);
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, AbstractButton boton, Rectangle textoRect,
                                 String texto) {
            if (boton.isEnabled()) {
                super.paintText(g, boton, textoRect, texto);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(boton.getFont());
            g2.setColor(Estilo.TEXTO_GRIS_CLARO);
            FontMetrics fm = g2.getFontMetrics();
            BasicGraphicsUtils.drawStringUnderlineCharAt(g2, texto,
                    boton.getDisplayedMnemonicIndex(),
                    textoRect.x, textoRect.y + fm.getAscent());
            g2.dispose();
        }
    }
}
