package pruebas;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilidades.AccesoRapido;
import utilidades.Rutas;

import java.time.Duration;

// Sesión 12: manejo de excepciones de Selenium
// En Selenium 4 ElementNotVisibleException ya no existe: ahora es ElementNotInteractableException.
public class S12_ExcepcionesTest extends PruebaBase {

    @Test(groups = {"regresion"}, description = "NoSuchElementException: el elemento no existe")
    public void elementoNoExiste() {
        driver.get(Rutas.pagina("login.php"));
        Assert.expectThrows(NoSuchElementException.class,
                () -> driver.findElement(By.id("noExiste")));
    }

    @Test(groups = {"regresion"}, description = "NoSuchElementException controlada con try/catch")
    public void elementoNoExisteConTryCatch() {
        AccesoRapido.entrarComo(driver, "luis", "abcd");      // Luis NO es administrador
        boolean hayAdministracion;
        try {
            driver.findElement(By.id("seccionAdmin"));
            hayAdministracion = true;
        } catch (NoSuchElementException e) {
            hayAdministracion = false;
        }
        Assert.assertFalse(hayAdministracion, "Un técnico no debe ver la administración");
    }

    @Test(groups = {"regresion"}, description = "ElementNotInteractableException: el botón está oculto")
    public void elementoNoInteractuable() {
        AccesoRapido.entrarComoAna(driver);
        Assert.expectThrows(ElementNotInteractableException.class,
                () -> driver.findElement(By.id("btnOculto")).click());
    }

    @Test(groups = {"regresion"}, description = "TimeoutException: la espera es más corta que el sistema")
    public void tiempoAgotado() {
        AccesoRapido.entrarComoAna(driver);
        driver.findElement(By.id("btnReporte")).click();            // el reporte tarda 2 s
        WebDriverWait corta = new WebDriverWait(driver, Duration.ofMillis(500));
        Assert.expectThrows(TimeoutException.class,
                () -> corta.until(ExpectedConditions.visibilityOfElementLocated(By.id("reporte"))));
    }

    @Test(groups = {"regresion"}, description = "TimeoutException controlada: se arregla con una espera suficiente")
    public void tiempoAgotadoControlado() {
        AccesoRapido.entrarComoAna(driver);
        driver.findElement(By.id("btnReporte")).click();
        String texto;
        try {
            texto = new WebDriverWait(driver, Duration.ofMillis(500))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.id("reporte"))).getText();
        } catch (TimeoutException e) {
            // Reintento con una espera más larga
            texto = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.id("reporte"))).getText();
        }
        Assert.assertEquals(texto, "Reporte listo");
    }
}
