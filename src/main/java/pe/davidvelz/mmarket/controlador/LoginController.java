package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.UsuarioDAO;
import pe.davidvelz.mmarket.model.ResultadoLogin;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class LoginController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public ResultadoLogin iniciarSesion(String usuario, String clave) throws SQLException {
        ResultadoLogin resultado = usuarioDAO.verificar(usuario.trim(), sha256(clave));
        if (resultado.esValido()) {
            try {
                Seguridad.recargar();
            } catch (SQLException e) {
                Seguridad.usarPredeterminados();
            }
        }
        return resultado;
    }

    public void desbloquear(String usuario) throws SQLException {
        usuarioDAO.desbloquear(usuario.trim());
    }

    public static String sha256(String texto) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM", e);
        }
    }
}
