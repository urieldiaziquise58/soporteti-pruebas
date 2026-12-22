package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utilidades.Rutas;

// Page Object de dashboard.php (indicadores y SLA)
public class DashboardPagina extends PaginaBase {

    private final By desde = By.id("desde");
    private final By hasta = By.id("hasta");
    private final By botonFiltrar = By.id("btnFiltrar");
    private final By error = By.id("error");

    public DashboardPagina(WebDriver driver) {
        super(driver);
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("kpiTotal")));
    }

    public static DashboardPagina abrir(WebDriver driver) {
        driver.get(Rutas.pagina("dashboard.php"));
        utilidades.RitmoVisual.despuesDeNavegar();
        return new DashboardPagina(driver);
    }

    // Los <input type="date"> dependen del idioma del navegador: se fija el valor con JavaScript
    public DashboardPagina filtrar(String fechaDesde, String fechaHasta) {
        fijarFecha(desde, fechaDesde);
        fijarFecha(hasta, fechaHasta);
        hacerClic(botonFiltrar);
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("kpiTotal")));
        return this;
    }

    private void fijarFecha(By campo, String valor) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", driver.findElement(campo), valor);
    }

    public int kpi(String idKpi) {
        String texto = leerTexto(By.id(idKpi));
        return Integer.parseInt(texto.replaceAll("[^0-9]", ""));
    }

    public String kpiTexto(String idKpi) { return leerTexto(By.id(idKpi)); }

    public int total() { return kpi("kpiTotal"); }
    public int abiertos() { return kpi("kpiAbiertos"); }
    public int enProceso() { return kpi("kpiProceso"); }
    public int cerrados() { return kpi("kpiCerrados"); }
    public int vencidos() { return kpi("kpiVencidos"); }
    public int sinAsignar() { return kpi("kpiSinAsignar"); }

    public int contarFilasVencidos() { return driver.findElements(By.cssSelector("#tablaVencidos tbody tr")).size(); }
    public int contarFilasTecnico() { return driver.findElements(By.cssSelector("#tablaTecnico tbody tr")).size(); }
    public String leerError() { return driver.findElement(error).getText(); }
}
