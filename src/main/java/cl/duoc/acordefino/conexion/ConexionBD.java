package cl.duoc.acordefino.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase contiene estos datos.
 */
public class ConexionBD {

    // Ajusta usuario y clave según tu MySQL local.
    private static final String URL = "jdbc:mysql://localhost:3306/acordefino"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta. Quien la utiliza debe cerrarla (try-with-resources).
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra una conexión sin propagar errores (para bloques finally). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // No hay nada más que hacer si falla el cierre.
            }
        }
    }
}
