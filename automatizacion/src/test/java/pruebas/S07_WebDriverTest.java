package pruebas;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilidades.AccesoRapido;
import utilidades.Rutas;

// Sesión 7: Selenium WebDriver y Cross Browser
// Con testng-crossbrowser.xml esta clase se ejecuta en Firefox y en Chrome.
public class S07_WebDriverTest extends PruebaBase {

    @Test(groups = {"humo", "regresion"}, description = "El navegador abre la página de login")
    public void abrirLogin() {
        driver.get(Rutas.pagina("login.php"));
        Assert.assertEquals(driver.getTitle(), "Iniciar sesión - SoporteTI");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("login.php"));
    }

    @Test(groups = {"regresion"}, description = "Se puede saber en qué navegador corre la prueba")
    public void navegadorEnUso() {
        driver.get(Rutas.pagina("login.php"));
        String nombre = ((org.openqa.selenium.HasCapabilities) driver).getCapabilities().getBrowserName();
        System.out.println("Navegador en uso: " + nombre);
        Assert.assertFalse(nombre.isEmpty());
    }

    @Test(groups = {"regresion"}, description = "Navegar atrás y adelante")
    public void navegarAtrasYAdelante() {
        AccesoRapido.entrarComoAna(driver);                       // termina en panel.php
        driver.navigate().back();
        Assert.assertTrue(driver.getCurrentUrl().contains("login.php"));
        driver.navigate().forward();
        Assert.assertTrue(driver.getCurrentUrl().contains("panel.php"));
    }
}
