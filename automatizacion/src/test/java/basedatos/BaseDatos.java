package basedatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Configurable mediante -Dbd.url/-Dbd.usuario/-Dbd.clave o variables SOPORTETI_DB_*.
public class BaseDatos {
    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }
    private static final String URL = System.getProperty("bd.url", env("SOPORTETI_JDBC_URL", "jdbc:mysql://127.0.0.1:3306/soporteti"));
    private static final String USUARIO = System.getProperty("bd.usuario", env("SOPORTETI_DB_USER", "root"));
    private static final String CLAVE = System.getProperty("bd.clave", env("SOPORTETI_DB_PASS", ""));

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
