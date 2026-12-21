package pruebas;

import datos.DatosSoporte;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.LoginPagina;
import pages.PanelPagina;

// Sesión 14: aserciones (dura y suave), DataProvider y pruebas que dependen de otras
public class S14_AsercionesYDatosTest extends PruebaBase {

    // ---- DataProvider dentro de la misma clase: {usuario, clave, mensaje esperado} ----
    @DataProvider(name = "loginsInvalidosEnClase")
    public Object[][] loginsInvalidosEnClase() {
        return new Object[][] {
                {"ana", "9999", "Usuario o clave incorrectos"},
                {"maria", "1234", "Usuario o clave incorrectos"},
                {"", "", "Ingrese usuario y clave"},
                {"ana", "", "Ingrese usuario y clave"},
                {"pedro", "0000", "Usuario bloqueado"}
        };
    }

    @Test(dataProvider = "loginsInvalidosEnClase", groups = {"regresion"},
            description = "Cinco logins inválidos con UNA sola prueba")
    public void loginInvalido(String usuario, String clave, String mensajeEsperado) {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion(usuario, clave);
        Assert.assertEquals(login.leerError(), mensajeEsperado);
    }

    // ---- DataProvider en OTRA clase (datos.DatosSoporte) ----
    @Test(dataProvider = "busquedas", dataProviderClass = DatosSoporte.class, groups = {"regresion"},
            description = "Buscar tickets por título")
    public void buscar(String texto, int cantidad, String mensaje) {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        panel.buscar(texto);
        Assert.assertEquals(panel.leerResultado(), mensaje);
        Assert.assertEquals(panel.contarFilas(), cantidad);
    }

    // ---- Aserción suave: revisa todo y al final informa todos los errores ----
    @Test(groups = {"regresion"}, description = "Datos del panel con SoftAssert")
    public void datosDelPanel() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        SoftAssert suave = new SoftAssert();
        suave.assertEquals(panel.leerBienvenida(), "Bienvenido(a), Luis Mamani");
        suave.assertEquals(panel.leerRol(), "Rol: Técnico");
        suave.assertEquals(panel.contarFilas(), 8);
        suave.assertTrue(panel.sePuedeCerrar("TK-001"), "TK-001 está abierto");
        suave.assertFalse(panel.sePuedeCerrar("TK-003"), "TK-003 ya está cerrado");
        suave.assertAll();      // ¡sin esta línea los errores no se informan!
    }

    // ---- Pruebas ordenadas: si una falla, las siguientes se OMITEN ----
    @Test(priority = 1, groups = {"regresion"}, description = "Paso 1 (ordenado): login")
    public void paso1() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), Ana Quispe");
    }

    @Test(dependsOnMethods = "paso1", groups = {"regresion"}, description = "Paso 2 (depende del paso 1)")
    public void paso2() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.contarFilas(), 8);
    }
}
