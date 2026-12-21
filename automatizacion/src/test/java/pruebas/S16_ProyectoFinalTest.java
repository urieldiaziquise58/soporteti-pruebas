package pruebas;

import basedatos.ConsultasBD;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoTicketPagina;
import pages.PanelPagina;
import utilidades.CapturaFallos;
import utilidades.ConDriver;
import utilidades.Navegador;

import java.sql.SQLException;

// Sesión 16 - PROYECTO FINAL: recorrido completo de SoporteTI en UN solo navegador,
// verificando la pantalla contra la base de datos MySQL.
// Cada paso depende del anterior: si uno falla, los siguientes se omiten.
@Listeners(CapturaFallos.class)
public class S16_ProyectoFinalTest implements ConDriver {

    private WebDriver driver;
    private PanelPagina panel;
    private NuevoTicketPagina nuevo;
    private String codigoNuevo;

    @BeforeClass(alwaysRun = true)
    public void abrirNavegador() throws SQLException {
        ConsultasBD.restaurarDatosIniciales();          // PREPARAR: partir de los datos del script
        driver = Navegador.abrir();
    }

    @AfterClass(alwaysRun = true)
    public void cerrarNavegador() throws SQLException {
        if (driver != null) driver.quit();
        ConsultasBD.restaurarDatosIniciales();          // LIMPIAR: dejar la BD como estaba
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }

    @Test(groups = {"humo", "regresion"}, description = "Paso 1: iniciar sesión como administradora")
    public void paso1IniciarSesion() throws SQLException {
        panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), " + ConsultasBD.nombreDeUsuario("ana"));
    }

    @Test(dependsOnMethods = "paso1IniciarSesion", groups = {"humo", "regresion"},
            description = "Paso 2: el resumen coincide con la base de datos")
    public void paso2Resumen() throws SQLException {
        String esperado = "Resumen cargado: " + ConsultasBD.contarTickets() + " tickets ("
                + ConsultasBD.contarPorEstado("Abierto") + " abiertos, "
                + ConsultasBD.contarPorEstado("En proceso") + " en proceso, "
                + ConsultasBD.contarPorEstado("Cerrado") + " cerrados)";
        Assert.assertEquals(panel.leerResumen(), esperado);
    }

    @Test(dependsOnMethods = "paso2Resumen", groups = {"humo", "regresion"},
            description = "Paso 3: buscar un ticket por título")
    public void paso3Buscar() {
        panel.buscar("wifi");
        Assert.assertEquals(panel.leerResultado(), "1 ticket encontrado");
        Assert.assertEquals(panel.leerIds().get(0), "TK-002");
    }

    @Test(dependsOnMethods = "paso3Buscar", groups = {"regresion"},
            description = "Paso 4: filtrar por estado y comparar con la base de datos")
    public void paso4Filtrar() throws SQLException {
        panel.buscar("");                                   // quita el texto de búsqueda
        panel.filtrarPorEstado("Abierto");
        Assert.assertEquals(panel.contarFilas(), ConsultasBD.contarPorEstado("Abierto"));
    }

    @Test(dependsOnMethods = "paso4Filtrar", groups = {"humo", "regresion"},
            description = "Paso 5: registrar un ticket nuevo y verlo en la BD")
    public void paso5NuevoTicket() throws SQLException {
        nuevo = panel.irANuevoTicket();
        nuevo.escribirTitulo("Mouse no responde")
                .escribirDescripcion("El puntero se congela en el laboratorio 3")
                .elegirCategoria("Hardware")
                .elegirPrioridad("Media")
                .guardar();
        Assert.assertEquals(nuevo.leerMensaje(), "Ticket registrado: Mouse no responde (Media)");
        codigoNuevo = nuevo.leerCodigo();
        Assert.assertEquals(ConsultasBD.datosDelTicket(codigoNuevo), "Mouse no responde | Media | Abierto | ana");
    }

    @Test(dependsOnMethods = "paso5NuevoTicket", groups = {"regresion"},
            description = "Paso 6: volver al panel y cerrar un ticket (se guarda en la BD)")
    public void paso6CerrarTicket() throws SQLException {
        panel = nuevo.volver();
        panel.cerrarTicket("TK-001", true);
        Assert.assertEquals(panel.leerEstadoDe("TK-001"), "Cerrado");
        Assert.assertEquals(panel.leerMensaje(), "Ticket TK-001 cerrado");
        Assert.assertEquals(ConsultasBD.estadoDeTicket("TK-001"), "Cerrado");
    }

    @Test(dependsOnMethods = "paso6CerrarTicket", groups = {"regresion"},
            description = "Paso 7: generar el reporte")
    public void paso7Reporte() {
        Assert.assertEquals(panel.generarReporte(), "Reporte listo");
    }

    @Test(dependsOnMethods = "paso7Reporte", groups = {"humo", "regresion"},
            description = "Paso 8: cerrar sesión")
    public void paso8CerrarSesion() {
        LoginPagina login = panel.cerrarSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }
}
