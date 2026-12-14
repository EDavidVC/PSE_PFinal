package pe.davidvelz.mmarket.controlador;

import pe.davidvelz.mmarket.dao.CierreCajaDAO;
import pe.davidvelz.mmarket.model.CierreCaja;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CierreCajaController {

    private final CierreCajaDAO dao = new CierreCajaDAO();

    public CierreCaja cerrarCaja(int idUsuario, String observacion) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("No hay un usuario válido para cerrar caja.");
        }
        return dao.registrar(idUsuario, observacion);
    }

    public CierreCajaDAO.Resumen resumenPendiente(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("No hay un usuario válido.");
        }
        return dao.resumirVentasPendientes(idUsuario);
    }

    public CierreCajaDAO.Resumen resumenVentas(int idUsuario, LocalDate desde, LocalDate hasta)
            throws SQLException {
        validarRango(desde, hasta);
        return dao.resumirVentas(idUsuario, desde, hasta);
    }

    public List<CierreCaja> listar(int idUsuario, LocalDate desde, LocalDate hasta)
            throws SQLException {
        validarRango(desde, hasta);
        return dao.listar(idUsuario, desde, hasta);
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser mayor que la final.");
        }
    }
}
