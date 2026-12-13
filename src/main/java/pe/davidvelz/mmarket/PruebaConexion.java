package pe.davidvelz.mmarket;

import pe.davidvelz.mmarket.config.ConexionBD;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PruebaConexion {

    private PruebaConexion() {
    }

    public static void main(String[] args) {
        String sql = "SELECT id_categoria, nombre FROM categoria ORDER BY id_categoria";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            DatabaseMetaData md = cn.getMetaData();
            System.out.println("Conexión exitosa a la BD: " + cn.getCatalog());
            System.out.println("Motor   : " + md.getDatabaseProductName()
                    + " " + md.getDatabaseProductVersion());
            System.out.println("Usuario : " + md.getUserName());
            System.out.println("--- Categorías ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id_categoria") + " - " + rs.getString("nombre"));
            }
        } catch (SQLException e) {
            System.out.println("No se pudo conectar. Código MySQL: " + e.getErrorCode());
            System.out.println("Mensaje: " + e.getMessage());
        }
    }
}
