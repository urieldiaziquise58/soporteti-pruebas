package utilidades;

import org.openqa.selenium.WebDriver;

// Las clases de prueba que tienen un navegador abierto implementan esto,
// así el listener puede sacar una captura cuando una prueba falla.
public interface ConDriver {
    WebDriver getDriver();
}
