package pruebas;

import basedatos.ConsultasBD;
import datos.DatosSoporte;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoTicketPagina;
import pages.PanelPagina;

import java.sql.SQLException;

// Sesión 15 (segunda parte): la pantalla contra la base de datos.
// Datos de prueba leídos de MySQL y verificación de que lo que se ve es lo que hay.
public class S15_PruebasConBdTest extends PruebaBase {

    @Test(dataProvider = "loginsInvalidos", dataProviderClass = DatosSoporte.class, groups = {"regresion"},
            description = "Logins inválidos leídos de la tabla casos_login")
    public void loginInvalidoDesdeBd(String usuario, String clave, String mensajeEsperado) {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion(usuario, clave);
        Assert.assertEquals(login.leerError(), mensajeEsperado);
    }

    @Test(dataProvider = "usuariosActivos", dataProviderClass = DatosSoporte.class, groups = {"humo", "regresion"},
            description = "Cada usuario activo de la BD puede ingresar")
    public void usuarioActivoIngresa(String usuario, String clave, String nombre, String rol) {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion(usuario, clave);
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), " + nombre);
        Assert.assertEquals(panel.leerRol(), "Rol: " + rol);
    }

    @Test(dataProvider = "usuariosBloqueados", dataProviderClass = DatosSoporte.class, groups = {"regresion"},
            description = "Cada usuario bloqueado de la BD es rechazado")
    public void usuarioBloqueadoNoIngresa(String usuario, String clave, String nombre, String rol) {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion(usuario, clave);
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
    }

    @Test(groups = {"regresion"}, description = "El resumen de pantalla coincide con la base de datos")
    public void resumenCoincideConBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        String esperado = String.format("Resumen cargado: %d tickets (%d abiertos, %d en proceso, %d cerrados)",
                ConsultasBD.contarTickets(),
                ConsultasBD.contarPorEstado("Abierto"),
                ConsultasBD.contarPorEstado("En proceso"),
                ConsultasBD.contarPorEstado("Cerrado"));
        Assert.assertEquals(panel.leerResumen(), esperado);
    }

    @Test(groups = {"regresion"}, description = "Las filas de la tabla son las tickets de la base de datos")
    public void filasCoincidenConBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.contarFilas(), ConsultasBD.contarTickets());
    }

    @DataProvider(name = "estados")
    public Object[][] estados() {
        return new Object[][] {{"Abierto"}, {"En proceso"}, {"Cerrado"}};
    }

    @Test(dataProvider = "estados", groups = {"regresion"},
            description = "Filtrar por estado muestra tantas filas como tickets hay en la base de datos")
    public void filtroCoincideConBd(String estado) throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        panel.filtrarPorEstado(estado);
        Assert.assertEquals(panel.contarFilas(), ConsultasBD.contarPorEstado(estado));
    }

    @Test(groups = {"regresion"}, description = "Solo el administrador ve el total de usuarios y coincide con la BD")
    public void totalDeUsuariosCoincideConBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerTotalUsuarios(), "Usuarios registrados: " + ConsultasBD.contarUsuarios());
    }

    // ¿La pantalla GUARDA en la BD? Un ticket creado en pantalla debe estar en MySQL.
    @Test(groups = {"humo", "regresion"}, description = "El ticket registrado en pantalla queda guardado en la BD")
    public void ticketSeGuardaEnLaBd() throws SQLException {
        NuevoTicketPagina nuevo = new LoginPagina(driver).abrir()
                .iniciarSesion("ana", "1234")
                .irANuevoTicket()
                .escribirTitulo("Mouse no responde")
                .escribirDescripcion("El puntero se congela en el laboratorio 3")
                .elegirPrioridad("Media")
                .guardar();
        Assert.assertEquals(nuevo.leerMensaje(), "Ticket registrado: Mouse no responde (Media)");

        String codigo = nuevo.leerCodigo();                 // el código se lee, no se escribe fijo
        Assert.assertEquals(ConsultasBD.datosDelTicket(codigo), "Mouse no responde | Media | Abierto | ana");
        Assert.assertEquals(ConsultasBD.contarTickets(), 9);
    }

    @Test(groups = {"regresion"}, description = "Cerrar un ticket en pantalla cambia su estado en la BD")
    public void cierreSeGuardaEnLaBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        Assert.assertEquals(ConsultasBD.estadoDeTicket("TK-001"), "Abierto");
        panel.cerrarTicket("TK-001", true);
        Assert.assertEquals(ConsultasBD.estadoDeTicket("TK-001"), "Cerrado");
    }
}
