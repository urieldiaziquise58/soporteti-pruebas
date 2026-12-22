package datos;

import basedatos.ConsultasBD;
import org.testng.annotations.DataProvider;

import java.sql.SQLException;

// Todos los DataProvider en un solo lugar. Los de login salen de la BASE DE DATOS.
public class DatosSoporte {

    // {usuario, clave, mensaje esperado}  (tabla casos_login)
    @DataProvider(name = "loginsInvalidos")
    public static Object[][] loginsInvalidos() throws SQLException {
        return ConsultasBD.casosLoginInvalidos();
    }

    // {usuario, clave, nombre, rol}  (usuarios activos de la tabla usuarios)
    @DataProvider(name = "usuariosActivos")
    public static Object[][] usuariosActivos() throws SQLException {
        return ConsultasBD.usuarios(false);
    }

    @DataProvider(name = "usuariosBloqueados")
    public static Object[][] usuariosBloqueados() throws SQLException {
        return ConsultasBD.usuarios(true);
    }

    // {texto a buscar, cantidad de tickets, mensaje esperado}
    @DataProvider(name = "busquedas")
    public static Object[][] busquedas() {
        return new Object[][] {
                {"wifi", 1, "1 ticket encontrado"},
                {"WIFI", 1, "1 ticket encontrado"},
                {"sin", 3, "3 tickets encontrados"},
                {"xyz", 0, "0 tickets encontrados"},
                {"", 8, "8 tickets encontrados"}
        };
    }

    // {nombre, usuario, clave}
    @DataProvider(name = "registrosValidos")
    public static Object[][] registrosValidos() {
        return new Object[][] {
                {"Mario Huanca", "prueba_mario", "mario2026"},
                {"Elena Ccori", "prueba_elena", "elena2026"}
        };
    }

    // {nombre, usuario, clave, error esperado}
    @DataProvider(name = "registrosInvalidos")
    public static Object[][] registrosInvalidos() {
        return new Object[][] {
                {"", "prueba_x1", "1234", "Complete todos los campos"},
                {"Sin Usuario", "", "1234", "Complete todos los campos"},
                {"Sin Clave", "prueba_x2", "", "Complete todos los campos"},
                {"Otra Ana", "ana", "clave999", "El usuario ya existe"}
        };
    }
}
