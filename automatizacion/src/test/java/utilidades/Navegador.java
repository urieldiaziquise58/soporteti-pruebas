package utilidades;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

// Abre el navegador. Si cambia de navegador, solo se cambia AQUÍ.
//   mvn test -Dnavegador=chrome      (firefox | chrome | edge, por defecto firefox)
//   mvn test -Dheadless=true         (sin ventana, útil para GitHub Actions)
// Selenium Manager descarga el driver solo (se necesita internet la primera vez).
public class Navegador {

    public static WebDriver abrir() {
        return abrir(System.getProperty("navegador", "firefox"));
    }

    public static WebDriver abrir(String navegador) {
        boolean sinVentana = Boolean.parseBoolean(System.getProperty("headless", "false"));
        WebDriver driver;
        switch (navegador.toLowerCase()) {
            case "chrome": {
                ChromeOptions opciones = new ChromeOptions();
                if (sinVentana) opciones.addArguments("--headless=new");
                driver = new ChromeDriver(opciones);
                break;
            }
            case "edge": {
                EdgeOptions opciones = new EdgeOptions();
                if (sinVentana) opciones.addArguments("--headless=new");
                driver = new EdgeDriver(opciones);
                break;
            }
            default: {
                FirefoxOptions opciones = new FirefoxOptions();
                if (sinVentana) opciones.addArguments("-headless");
                driver = new FirefoxDriver(opciones);
            }
        }
        if (sinVentana) {
            driver.manage().window().setSize(new Dimension(1280, 900));
        } else {
            driver.manage().window().maximize();
        }
        // Pausa visual despues de cada accion. -Dpausa=0 la quita; en headless no se aplica.
        long pausa = sinVentana ? 0 : Long.getLong("pausa", 800);
        if (pausa > 0) {
            driver = new org.openqa.selenium.support.events.EventFiringDecorator<WebDriver>(
                    new org.openqa.selenium.support.events.WebDriverListener() {
                        @Override
                        public void afterAnyCall(Object objeto, java.lang.reflect.Method metodo, Object[] args, Object resultado) {
                            if (java.util.Set.of("get", "click", "sendKeys", "back", "forward", "accept", "dismiss",
                                    "selectByVisibleText").contains(metodo.getName())) {
                                try { Thread.sleep(pausa); }
                                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                            }
                        }
                    }).decorate(driver);
        }
        return driver;
    }
}
