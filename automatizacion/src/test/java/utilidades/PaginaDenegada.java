package utilidades;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Abre una página por su dirección y lee lo que responde el servidor.
// Sirve para probar el acceso SIN PERMISO: la aplicación responde 403 con un texto simple.
public class PaginaDenegada {

    public static String abrirYLeer(WebDriver driver, String archivo) {
        driver.get(Rutas.pagina(archivo));
        utilidades.RitmoVisual.despuesDeNavegar();
        return driver.findElement(By.tagName("body")).getText();
    }
}
