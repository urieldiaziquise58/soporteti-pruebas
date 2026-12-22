package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

// Page Object de auditoria.php
public class AuditoriaPagina extends PaginaBase {

    private final By resultado = By.id("resultadoAuditoria");
    private final By acciones = By.cssSelector("#tablaAuditoria tbody td.accion");

    public AuditoriaPagina(WebDriver driver) {
        super(driver);
        espera.until(ExpectedConditions.visibilityOfElementLocated(resultado));
    }

    public AuditoriaPagina filtrarPorAccion(String accion) {
        WebElement viejo = driver.findElement(resultado);
        new Select(driver.findElement(By.id("filtroAccion"))).selectByVisibleText(accion);
        hacerClic(By.id("btnFiltrarAuditoria"));
        esperarRecargaDe(viejo);
        espera.until(ExpectedConditions.visibilityOfElementLocated(resultado));
        return this;
    }

    public List<String> leerAcciones() {
        List<String> lista = new ArrayList<>();
        for (WebElement celda : driver.findElements(acciones)) {
            lista.add(celda.getText());
        }
        return lista;
    }

    public String leerResultado() { return leerTexto(resultado); }
}
