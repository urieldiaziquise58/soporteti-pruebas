package utilidades;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Cuando una prueba FALLA guarda una captura de pantalla en la carpeta "capturas"
public class CapturaFallos implements ITestListener {

    @Override
    public void onTestFailure(ITestResult resultado) {
        Object prueba = resultado.getInstance();
        if (!(prueba instanceof ConDriver)) return;
        WebDriver driver = ((ConDriver) prueba).getDriver();
        if (!(driver instanceof TakesScreenshot)) return;
        try {
            File origen = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destino = Path.of("capturas",
                    resultado.getTestClass().getRealClass().getSimpleName() + "_"
                            + resultado.getMethod().getMethodName() + ".png");
            Files.createDirectories(destino.getParent());
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[CAPTURA] " + destino);
        } catch (Exception e) {
            System.out.println("[CAPTURA] No se pudo guardar: " + e.getMessage());
        }
    }
}
