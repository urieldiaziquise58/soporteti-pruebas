package pruebas;

import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

// Sesión 14: muestra en qué orden ejecuta TestNG cada anotación (no abre el navegador)
public class S14_CicloDeVidaTest {

    @BeforeSuite(alwaysRun = true)
    public void antesDeLaSuite() { System.out.println("1. @BeforeSuite  -> una vez, antes de TODO"); }

    @BeforeTest(alwaysRun = true)
    public void antesDelTest() { System.out.println("2. @BeforeTest   -> antes de cada <test> del xml"); }

    @BeforeClass(alwaysRun = true)
    public void antesDeLaClase() { System.out.println("3. @BeforeClass  -> una vez, antes de esta clase"); }

    @BeforeMethod(alwaysRun = true)
    public void antesDeCadaPrueba() { System.out.println("4.   @BeforeMethod -> antes de CADA prueba"); }

    @Test(priority = 1, groups = {"regresion"})
    public void primeraPrueba() { System.out.println("5.     @Test: primera prueba"); }

    @Test(priority = 2, groups = {"regresion"})
    public void segundaPrueba() { System.out.println("5.     @Test: segunda prueba"); }

    @Test(enabled = false, description = "Pendiente: la página de recuperar clave aún no existe")
    public void recuperarClave() { }

    @AfterMethod(alwaysRun = true)
    public void despuesDeCadaPrueba() { System.out.println("6.   @AfterMethod  -> después de CADA prueba"); }

    @AfterClass(alwaysRun = true)
    public void despuesDeLaClase() { System.out.println("7. @AfterClass   -> una vez, después de esta clase"); }

    @AfterTest(alwaysRun = true)
    public void despuesDelTest() { System.out.println("8. @AfterTest    -> después de cada <test> del xml"); }

    @AfterSuite(alwaysRun = true)
    public void despuesDeLaSuite() { System.out.println("9. @AfterSuite   -> una vez, al final de TODO"); }
}
