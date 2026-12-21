package pruebas;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilidades.AccesoRapido;

import java.time.Duration;

// Sesión 11: sincronización. El resumen tarda 1.5 s y el reporte 2 s (los dos vienen de la carpeta api del sistema).
public class S11_EsperasTest extends PruebaBase {

    @Test(groups = {"regresion"}, description = "Espera implícita: vale para TODOS los findElement")
    public void esperaImplicita() {
        // El reporte NO existe hasta 2 s después del clic: findElement espera hasta 5 s a que aparezca.
        // Ojo: no mezclar implícitas con explícitas en la misma prueba.
        AccesoRapido.entrarComoAna(driver);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.findElement(By.id("btnReporte")).click();
        Assert.assertEquals(driver.findElement(By.id("reporte")).getText(), "Reporte listo");
    }

    @Test(groups = {"regresion"}, description = "Sin espera: findElement falla porque el reporte aún no existe")
    public void sinEspera() {
        AccesoRapido.entrarComoAna(driver);
        driver.findElement(By.id("btnReporte")).click();
        Assert.expectThrows(NoSuchElementException.class, () -> driver.findElement(By.id("reporte")));
    }

    @Test(groups = {"regresion"}, description = "Espera explícita: espera una condición concreta")
    public void esperaExplicita() {
        AccesoRapido.entrarComoAna(driver);
        WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));
        espera.until(ExpectedConditions.invisibilityOfElementLocated(By.id("cargando")));
        String resumen = espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("resumen"))).getText();
        Assert.assertEquals(resumen, "Resumen cargado: 8 tickets (4 abiertos, 2 en proceso, 2 cerrados)");
    }

    @Test(groups = {"regresion"}, description = "Espera explícita por texto (el resumen tarda 1.5 s)")
    public void esperaPorTexto() {
        AccesoRapido.entrarComoAna(driver);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.textToBePresentInElementLocated(By.id("resumen"), "Resumen cargado"));
        Assert.assertTrue(driver.findElement(By.id("resumen")).getText().contains("8 tickets"));
    }

    @Test(groups = {"regresion"}, description = "Espera fluida: con frecuencia de consulta y excepciones ignoradas")
    public void esperaFluida() {
        AccesoRapido.entrarComoAna(driver);
        driver.findElement(By.id("btnReporte")).click();
        FluentWait<org.openqa.selenium.WebDriver> fluida = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class);
        WebElement reporte = fluida.until(d -> {
            WebElement e = d.findElement(By.id("reporte"));
            return e.isDisplayed() ? e : null;            // null = "todavía no", sigue esperando
        });
        Assert.assertEquals(reporte.getText(), "Reporte listo");
    }
}
