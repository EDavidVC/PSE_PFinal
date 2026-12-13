package pe.davidvelz.mmarket.vista;

import pe.davidvelz.mmarket.model.Usuario;

public interface Navegador {

    void ingresar(Usuario usuario);

    void abrir(String codigoModulo);

    void abrirBoleta(String numero);

    void actualizarMenu();

    void cerrarSesion();

    Usuario getUsuario();
}
