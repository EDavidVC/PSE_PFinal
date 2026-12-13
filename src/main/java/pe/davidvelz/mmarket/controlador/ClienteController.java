package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.ClienteDAO;
import pe.davidvelz.mmarket.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public class ClienteController {

    private final ClienteDAO dao = new ClienteDAO();

    public List<Cliente> listar(boolean incluirInactivos) throws SQLException {
        return dao.listar(incluirInactivos);
    }

    public Cliente buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    public void guardar(String nombre, String rucDni, String telefono, String email) throws SQLException {
        dao.insertar(construir(0, nombre, rucDni, telefono, email, true));
    }

    public void actualizar(Cliente cliente, String nombre, String rucDni,
                           String telefono, String email) throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        dao.actualizar(construir(cliente.getId(), nombre, rucDni, telefono, email, cliente.isActivo()));
    }

    public void darDeBaja(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        if (cliente.esPublicoGeneral()) {
            throw new IllegalArgumentException(
                    "El cliente 'Público en general' es el cliente por defecto y no se puede dar de baja.");
        }
        dao.darDeBaja(cliente.getId());
    }

    public void reactivar(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        dao.reactivar(cliente.getId());
    }

    private Cliente construir(int id, String nombre, String rucDni, String telefono,
                              String email, boolean activo) {
        String nom = nombre == null ? "" : nombre.trim();
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (nom.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede superar 100 caracteres.");
        }
        String rucDniValor = rucDni == null ? "" : rucDni.trim().toUpperCase();
        if (rucDniValor.length() > 20) {
            throw new IllegalArgumentException("El RUC/DNI no puede superar 20 caracteres.");
        }
        String tel = telefono == null ? "" : telefono.trim();
        if (tel.length() > 20) {
            throw new IllegalArgumentException("El teléfono no puede superar 20 caracteres.");
        }
        String correo = email == null ? "" : email.trim();
        if (correo.length() > 100) {
            throw new IllegalArgumentException("El correo no puede superar 100 caracteres.");
        }
        return new Cliente(id, nom, rucDniValor, tel, correo, activo);
    }
}
