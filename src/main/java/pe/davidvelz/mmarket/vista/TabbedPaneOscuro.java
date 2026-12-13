package pe.davidvelz.mmarket.vista;

import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;

/**
 * UI de pestañas con estética oscura y plana.
 */
public final class TabbedPaneOscuro extends BasicTabbedPaneUI {

    @Override
    protected void installDefaults() {
        super.installDefaults();
        highlight = Estilo.BORDE_MEDIO;
        lightHighlight = Estilo.PRIMARIO_CLARO;
        shadow = Estilo.BORDE_SUAVE;
        darkShadow = Estilo.FONDO_LATERAL;
        focus = Estilo.PRIMARIO_CLARO;
        textIconGap = 8;
        tabInsets = new Insets(9, 18, 9, 18);
        selectedTabPadInsets = new Insets(2, 2, 2, 2);
        tabAreaInsets = new Insets(2, 2, 0, 2);
        contentBorderInsets = new Insets(1, 0, 0, 0);
    }

    @Override
    protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                      int x, int y, int w, int h, boolean isSelected) {
        g.setColor(isSelected ? Estilo.PRIMARIO : Estilo.FONDO_LATERAL);
        g.fillRect(x, y, w, h);
    }

    @Override
    protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                  int x, int y, int w, int h, boolean isSelected) {
        g.setColor(Estilo.BORDE_SUAVE);
        g.drawLine(x, y + h - 1, x + w - 1, y + h - 1);
        g.drawLine(x, y, x, y + h - 1);
        g.drawLine(x + w - 1, y, x + w - 1, y + h - 1);
        if (isSelected) {
            g.setColor(Estilo.PRIMARIO_CLARO);
            g.fillRect(x, y + h - 3, w, 3);
        }
    }

    @Override
    protected void paintContentBorderTopEdge(Graphics g, int tabPlacement, int selectedIndex,
                                             int x, int y, int w, int h) {
        g.setColor(Estilo.BORDE_SUAVE);
        g.drawLine(x, y, x + w, y);
    }

    @Override
    protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                       int tabIndex, Rectangle iconRect,
                                       Rectangle textRect, boolean isSelected) {
        // Sin indicador de foco para mantener la estética plana.
    }
}
