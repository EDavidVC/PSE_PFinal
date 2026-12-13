package pe.davidvelz.mmarket;

import pe.davidvelz.mmarket.vista.FrmPrincipal;
import pe.davidvelz.mmarket.vista.UiUtil;

import javax.swing.UIManager;
import javax.swing.SwingUtilities;

public final class Main {

    public static final String AUTOR = "davidvels (edavidvcz)";
    public static final String APLICACION = "Minimarket Davidvelz";

    private Main() {
    }

    public static void main(String[] args) {
        try {
            // El Look and Feel multiplataforma (Metal) respeta setBackground()
            // y permite aplicar nuestra paleta oscura de forma uniforme.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Debe aplicarse después del Look and Feel y antes de crear la ventana.
        UiUtil.aplicarTemaGlobal();
        SwingUtilities.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }
}
