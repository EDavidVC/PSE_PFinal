package pe.davidvelz.mmarket;

import pe.davidvelz.mmarket.vista.FrmPrincipal;

import javax.swing.UIManager;
import javax.swing.SwingUtilities;

public final class Main {

    public static final String AUTOR = "davidvels (edavidvcz)";
    public static final String APLICACION = "Minimarket Davidvelz";

    private Main() {
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignorado) {
        }
        SwingUtilities.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }
}
