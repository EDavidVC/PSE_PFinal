package pe.davidvelz.mmarket.vista;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta de colores y estilos visuales del sistema Minimarket Davidvelz.
 * Paleta profesional inspirada en interfaces administrativas modernas:
 * - Azul profundo como color primario
 * - Gris neutro para fondos
 * - Acentos en verde, rojo y ámbar para acciones
 *
 * Para cambiar los colores de toda la aplicación, modificar solo esta clase.
 */
public final class Estilo {

    // ---------- Colores primarios ----------
    public static final Color PRIMARIO = new Color(25, 118, 210);      // Azul Material Design
    public static final Color PRIMARIO_CLARO = new Color(66, 165, 245); // Azul claro
    public static final Color PRIMARIO_OSCURO = new Color(21, 101, 192); // Azul oscuro
    public static final Color PRIMARIO_MUY_OSCURO = new Color(13, 71, 161); // Azul muy oscuro

    // ---------- Fondos ----------
    public static final Color FONDO_PANEL = new Color(250, 251, 253);   // Gris azulado muy claro
    public static final Color FONDO_LATERAL = new Color(240, 243, 247); // Gris azulado lateral
    public static final Color FONDO_TARJETA = Color.WHITE;             // Blanco puro para tarjetas
    public static final Color FONDO_TABLA_ENCABEZADO = PRIMARIO;       // Azul en encabezado de tabla
    public static final Color FONDO_SELECCION = new Color(223, 240, 254); // Azul muy claro para selección

    // ---------- Texto ----------
    public static final Color TEXTO_OSCURO = new Color(26, 32, 44);     // Casi negro azulado
    public static final Color TEXTO_GRIS = new Color(117, 127, 141);    // Gris medio azulado
    public static final Color TEXTO_GRIS_CLARO = new Color(158, 167, 178); // Gris claro
    public static final Color TEXTO_BLANCO = Color.WHITE;
    public static final Color TEXTO_PRIMARIO = PRIMARIO;               // Texto en color primario

    // ---------- Acentos ----------
    public static final Color EXITO = new Color(46, 125, 50);           // Verde
    public static final Color EXITO_CLARO = new Color(227, 242, 227);   // Verde claro fondo
    public static final Color PELIGRO = new Color(211, 47, 47);         // Rojo
    public static final Color PELIGRO_CLARO = new Color(252, 228, 228); // Rojo claro fondo
    public static final Color ADVERTENCIA = new Color(245, 158, 11);    // Ámbar
    public static final Color ADVERTENCIA_CLARO = new Color(253, 236, 204); // Ámbar claro fondo

    // ---------- Bordes ----------
    public static final Color BORDE_SUAVE = new Color(220, 225, 230);
    public static final Color BORDE_MEDIO = new Color(190, 200, 210);
    public static final Color BORDE_ENFOQUE = PRIMARIO;
    public static final Color BORDE_ERROR = PELIGRO;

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

    /** Fuente pequeña para subtítulos y leyendas. */
    public static Font fuentePequeña(float tamano) {
        return new Font("Segoe UI", Font.PLAIN, Math.round(tamano));
    }

    /** Fuente para botones de acción. */
    public static Font fuenteBoton(float tamano) {
        return new Font("Segoe UI", Font.BOLD, Math.round(tamano));
    }
}
