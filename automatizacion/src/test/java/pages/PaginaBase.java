package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// Lo que TODAS las páginas comparten: el driver, la espera explícita y las acciones básicas
public class PaginaBase {

    protected WebDriver driver;
    protected WebDriverWait espera;

    public PaginaBase(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, Duration.ofSeconds(10));
        // la página se recarga al enviar formularios: si un elemento queda "viejo" se vuelve a buscar
        this.espera.ignoring(StaleElementReferenceException.class);
    }

    protected void escribir(By localizador, String texto) {
        WebElement campo = espera.until(ExpectedConditions.visibilityOfElementLocated(localizador));
        campo.clear();
        campo.sendKeys(texto);
    }

    protected void hacerClic(By localizador) {
        espera.until(ExpectedConditions.elementToBeClickable(localizador)).click();
    }

    protected String leerTexto(By localizador) {
        return espera.until(ExpectedConditions.visibilityOfElementLocated(localizador)).getText();
    }

    // Para mensajes que SIEMPRE existen pero vacíos (como #error): espera a que tengan texto
    protected String leerTextoNoVacio(By localizador) {
        espera.until(d -> !d.findElement(localizador).getText().isEmpty());
        return driver.findElement(localizador).getText();
    }

    // ¿Existe el elemento en la página? (no lanza excepción si no está)
    protected boolean existe(By localizador) {
        return !driver.findElements(localizador).isEmpty();
    }
}
