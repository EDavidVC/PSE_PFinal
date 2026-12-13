package pe.davidvelz.mmarket.vista;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta de colores y estilos visuales del sistema Minimarket Davidvelz.
 * Colores inspirados en una identidad profesional: azul profundo, gris neutro,
 * acentos en verde y rojo para acciones positivas y de advertencia.
 */
public final class Estilo {

    // ---------- Colores principales ----------
    public static final Color PRIMARIO = new Color(31, 78, 121);      // Azul oscuro corporativo
    public static final Color PRIMARIO_CLARO = new Color(46, 117, 182); // Azul medio
    public static final Color PRIMARIO_OSCURO = new Color(19, 55, 87);  // Azul muy oscuro

    // ---------- Fondos ----------
    public static final Color FONDO_PANEL = new Color(245, 246, 248);   // Gris muy claro
    public static final Color FONDO_LATERAL = new Color(238, 240, 244); // Gris azulado claro
    public static final Color FONDO_TARJETA = Color.WHITE;             // Blanco puro para tarjetas
    public static final Color FONDO_TABLA_ENCABEZADO = PRIMARIO;       // Azul en encabezado de tabla

    // ---------- Texto ----------
    public static final Color TEXTO_OSCURO = new Color(33, 33, 33);     // Casi negro
    public static final Color TEXTO_GRIS = new Color(97, 97, 97);       // Gris medio
    public static final Color TEXTO_BLANCO = Color.WHITE;

    // ---------- Acentos ----------
    public static final Color EXITO = new Color(46, 125, 50);           // Verde
    public static final Color PELIGRO = new Color(198, 40, 40);         // Rojo
    public static final Color ADVERTENCIA = new Color(249, 168, 37);    // Ámbar

    // ---------- Bordes ----------
    public static final Color BORDE_SUAVE = new Color(220, 220, 220);
    public static final Color BORDE_ENFOQUE = PRIMARIO;

    private Estilo() {
    }

    /** Fuente por defecto para etiquetas y botones. */
    public static Font fuente(float tamano, boolean negrita) {
        return new Font("Segoe UI", negrita ? Font.BOLD : Font.PLAIN, Math.round(tamano));
    }

    /** Fuente por defecto para títulos de ventana/panel. */
    public static Font fuenteTitulo(float tamano) {
        return new Font("Segoe UI", Font.BOLD, Math.round(tamano));
    }
}
