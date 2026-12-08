package cl.duoc.audionorte.conexion;

import cl.duoc.audionorte.conexion.ConexionBD;
import java.sql.Connection;

public class TestConexion {

    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.getConnection()) {
            System.out.println("Conexión exitosa a MySQL.");
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}