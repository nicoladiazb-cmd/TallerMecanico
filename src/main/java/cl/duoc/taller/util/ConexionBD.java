package cl.duoc.taller.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Unica clase que conoce los datos de conexion a MySQL.
 * Si cambia la clave o el puerto, solo se modifica aqui.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/taller_mecanico";
    private static final String USUARIO = "root";
    private static final String CLAVE = ""; // XAMPP viene sin clave

    /** Constructor privado: esta clase no se instancia, solo se usan sus metodos static. */
    private ConexionBD() {
    }

    /** Abre una conexion nueva. Quien la pide es responsable de cerrarla. */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexion si existe y sigue abierta. */
    public static void cerrarConexion(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            if (!conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexion: " + e.getMessage());
        }
    }
}
