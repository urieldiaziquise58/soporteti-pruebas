package pruebas;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoTicketPagina;
import pages.PanelPagina;

// Sesión 13: Page Object Model. Aquí no hay ni un By, ni un findElement, ni una espera.
public class S13_PomTest extends PruebaBase {

    @Test(groups = {"humo", "regresion"}, description = "Login correcto como administrador")
    public void loginCorrecto() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), Ana Quispe");
        Assert.assertEquals(panel.leerRol(), "Rol: Administrador");
    }

    @Test(groups = {"regresion"}, description = "Clave incorrecta muestra un error")
    public void loginIncorrecto() {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion("ana", "9999");
        Assert.assertEquals(login.leerError(), "Usuario o clave incorrectos");
    }

    @Test(groups = {"regresion"}, description = "Campos vacíos piden usuario y clave")
    public void loginVacio() {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion("", "");
        Assert.assertEquals(login.leerError(), "Ingrese usuario y clave");
    }

    @Test(groups = {"regresion"}, description = "Usuario bloqueado no entra")
    public void usuarioBloqueado() {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion("pedro", "0000");
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
    }

    @Test(groups = {"regresion"}, description = "Sin sesión, el panel devuelve al login")
    public void accesoSinSesion() {
        LoginPagina login = new LoginPagina(driver).intentarEntrarAlPanelSinSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }

    @Test(groups = {"regresion"}, description = "Solo el administrador ve la sección Administración")
    public void permisosPorRol() {
        PanelPagina ana = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertTrue(ana.haySeccionAdministracion(), "Ana es administradora");
        LoginPagina login = ana.cerrarSesion();
        PanelPagina luis = login.iniciarSesion("luis", "abcd");
        Assert.assertEquals(luis.leerRol(), "Rol: Técnico");
        Assert.assertFalse(luis.haySeccionAdministracion(), "Luis es técnico");
    }

    @Test(groups = {"regresion"}, description = "Cerrar sesión vuelve al login")
    public void cerrarSesion() {
        LoginPagina login = new LoginPagina(driver).abrir()
                .iniciarSesion("luis", "abcd")
                .cerrarSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }

    @Test(groups = {"regresion"}, description = "Cerrar un ticket: cancelar no lo cierra, aceptar sí")
    public void cerrarTicket() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.cerrarTicket("TK-001", false), "¿Cerrar el ticket TK-001?");
        Assert.assertEquals(panel.leerEstadoDe("TK-001"), "Abierto");
        panel.cerrarTicket("TK-001", true);
        Assert.assertEquals(panel.leerEstadoDe("TK-001"), "Cerrado");
        Assert.assertFalse(panel.sePuedeCerrar("TK-001"), "un ticket cerrado ya no se puede cerrar");
        Assert.assertEquals(panel.leerMensaje(), "Ticket TK-001 cerrado");
    }

    @Test(groups = {"regresion"}, description = "Registrar un ticket nuevo")
    public void registrarTicket() {
        NuevoTicketPagina nuevo = new LoginPagina(driver).abrir()
                .iniciarSesion("ana", "1234")
                .irANuevoTicket();
        Assert.assertFalse(nuevo.estaGuardarHabilitado(), "con el título vacío no se puede guardar");
        nuevo.escribirTitulo("Impresora atascada")
                .escribirDescripcion("Se atasca el papel en la bandeja")
                .elegirCategoria("Hardware")
                .elegirPrioridad("Alta")
                .marcarUrgente()
                .guardar();
        Assert.assertEquals(nuevo.leerMensaje(), "Ticket registrado: Impresora atascada (Alta - URGENTE)");
        Assert.assertTrue(nuevo.leerCodigo().startsWith("TK-"), "el ticket recibe un código TK-nnn");
    }

    @Test(groups = {"regresion"}, description = "La descripción es obligatoria")
    public void descripcionObligatoria() {
        NuevoTicketPagina nuevo = new LoginPagina(driver).abrir()
                .iniciarSesion("ana", "1234")
                .irANuevoTicket()
                .escribirTitulo("Sin descripcion")
                .guardar();
        Assert.assertEquals(nuevo.leerError(), "La descripción es obligatoria");
    }
}
