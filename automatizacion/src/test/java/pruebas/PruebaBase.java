package pruebas;

import basedatos.ConsultasBD;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import utilidades.CapturaFallos;
import utilidades.ConDriver;
import utilidades.Navegador;

import java.sql.SQLException;

// Todas las clases de prueba heredan de aquí. AISLAMIENTO: cada prueba empieza con
// un navegador nuevo (sin sesión) y, al terminar, deja la base de datos como al inicio
// (borra lo que la prueba creó y reabre lo que cerró). Así se puede repetir mil veces.
@Listeners(CapturaFallos.class)
public class PruebaBase implements ConDriver {

    protected WebDriver driver;

    // "navegador" viene del testng-crossbrowser.xml; si no viene, se usa el de Navegador
    @BeforeMethod(alwaysRun = true)
    @Parameters({"navegador"})
    public void abrirNavegador(@Optional("") String navegador) {
        driver = navegador.isEmpty() ? Navegador.abrir() : Navegador.abrir(navegador);
    }

    @AfterMethod(alwaysRun = true)
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    // LIMPIEZA: aunque la prueba falle (alwaysRun = true)
    @AfterMethod(alwaysRun = true)
    public void limpiarBaseDeDatos() throws SQLException {
        ConsultasBD.restaurarDatosIniciales();
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }
}
