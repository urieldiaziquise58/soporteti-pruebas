
package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// Clase base que comparten todos los Page Objects.
public class PaginaBase {

    protected WebDriver driver;
    protected WebDriverWait espera;

    public PaginaBase(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Ignorar referencias obsoletas durante las esperas.
        this.espera.ignoring(StaleElementReferenceException.class);
    }

    // Escribir en un campo de formulario.
    protected void escribir(By localizador, String texto) {
        WebElement campo = espera.until(
                ExpectedConditions.visibilityOfElementLocated(localizador)
        );

        campo.clear();
        campo.sendKeys(texto);
    }

    // Hacer clic en un elemento.
    protected void hacerClic(By localizador) {
        espera.until(
                ExpectedConditions.elementToBeClickable(localizador)
        ).click();
    }

    // Leer el texto de un elemento visible.
    protected String leerTexto(By localizador) {
        return espera.until(
                ExpectedConditions.visibilityOfElementLocated(localizador)
        ).getText();
    }

    // Esperar hasta que un elemento tenga contenido.
    protected String leerTextoNoVacio(By localizador) {
        espera.until(
                d -> !d.findElement(localizador).getText().isEmpty()
        );

        return driver.findElement(localizador).getText();
    }

    // Esperar hasta que el elemento anterior sea reemplazado o eliminado.
    protected void esperarRecargaDe(WebElement elementoAnterior) {
        espera.until(
                ExpectedConditions.stalenessOf(elementoAnterior)
        );
    }

    // Comprobar si un elemento existe en la página.
    protected boolean existe(By localizador) {
        return !driver.findElements(localizador).isEmpty();
    }
}
