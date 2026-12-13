package pe.davidvelz.mmarket.vista;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta de colores y estilos visuales del sistema Minimarket Davidvelz.
 * Paleta OSCURA profesional inspirada en interfaces administrativas modernas:
 * - Azul índigo oscuro como color primario
 * - Fondos azul-grisáceos muy oscuros para paneles, tarjetas y barra lateral
 * - Acentos en verde, rojo y ámbar para acciones
 *
 * Para cambiar los colores de toda la aplicación, modificar solo esta clase.
 */
public final class Estilo {

    // ---------- Colores primarios (azul índigo) ----------
    public static final Color PRIMARIO = new Color(63, 81, 181);
    public static final Color PRIMARIO_CLARO = new Color(96, 132, 255);
    public static final Color PRIMARIO_OSCURO = new Color(48, 65, 157);
    public static final Color PRIMARIO_MUY_OSCURO = new Color(33, 45, 100);

    // ---------- Fondos OSCUROS ----------
    public static final Color FONDO_PANEL = new Color(26, 32, 46);
    public static final Color FONDO_LATERAL = new Color(18, 23, 34);
    public static final Color FONDO_TARJETA = new Color(35, 43, 62);
    public static final Color FONDO_CAMPO = new Color(24, 31, 45);
    public static final Color FONDO_CAMPO_INACTIVO = new Color(32, 39, 55);
    public static final Color FONDO_TABLA_ENCABEZADO = new Color(43, 53, 78);
    public static final Color FONDO_SELECCION = new Color(64, 84, 130);

    // ---------- Texto ----------
    public static final Color TEXTO_BLANCO = new Color(245, 247, 252);
    public static final Color TEXTO_GRIS_CLARO = new Color(196, 205, 224);
    public static final Color TEXTO_GRIS = new Color(138, 149, 172);
    public static final Color TEXTO_DESHABILITADO = new Color(112, 122, 143);
    public static final Color TEXTO_PRIMARIO = PRIMARIO_CLARO;

    // ---------- Acentos ----------
    public static final Color EXITO = new Color(67, 160, 71);
    public static final Color PELIGRO = new Color(211, 47, 47);
    public static final Color ADVERTENCIA = new Color(245, 158, 11);

    // ---------- Acentos para botones (tonos más profundos) ----------
    public static final Color EXITO_BOTON = new Color(46, 125, 50);
    public static final Color PELIGRO_BOTON = new Color(183, 28, 28);

    // ---------- Bordes ----------
    public static final Color BORDE_SUAVE = new Color(52, 62, 84);
    public static final Color BORDE_MEDIO = new Color(76, 88, 114);
    public static final Color BORDE_ENFOQUE = PRIMARIO_CLARO;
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
