package pe.davidvelz.mmarket;

import pe.davidvelz.mmarket.vista.FrmPrincipal;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.SwingUtilities;
import java.awt.Color;

public final class Main {

    public static final String AUTOR = "davidvels (edavidvcz)";
    public static final String APLICACION = "Minimarket Davidvelz";

    private Main() {
    }

    public static void main(String[] args) {
        try {
            // Usar el Look and Feel multiplataforma (Metal) que respeta setBackground()
            // en todos los componentes, permitiendo nuestro control total de colores.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }
}
