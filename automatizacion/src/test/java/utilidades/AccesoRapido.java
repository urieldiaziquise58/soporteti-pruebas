package utilidades;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// Inicia sesión con Selenium "a pie" (sin Page Objects) para las sesiones 8 a 12,
// que todavía no usan POM.
public class AccesoRapido {

    public static void entrarComo(WebDriver driver, String usuario, String clave) {
        driver.get(Rutas.pagina("login.php"));
        driver.findElement(By.id("usuario")).sendKeys(usuario);
        driver.findElement(By.id("clave")).sendKeys(clave);
        driver.findElement(By.id("btnIngresar")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("bienvenida")));
    }

    public static void entrarComoAna(WebDriver driver) {
        entrarComo(driver, "ana", "1234");
    }
}
