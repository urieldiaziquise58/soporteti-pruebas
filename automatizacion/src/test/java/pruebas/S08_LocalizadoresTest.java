package pruebas;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilidades.AccesoRapido;
import utilidades.Rutas;

// Sesión 8: localizadores tradicionales y selectores básicos
public class S08_LocalizadoresTest extends PruebaBase {

    @Test(groups = {"regresion"}, description = "Localizar por id, name y className")
    public void porIdNameYClase() {
        driver.get(Rutas.pagina("login.php"));
        WebElement porId = driver.findElement(By.id("usuario"));
        WebElement porName = driver.findElement(By.name("usuario"));
        WebElement porClase = driver.findElement(By.className("campo"));   // el primero con esa clase
        Assert.assertEquals(porName, porId, "id y name apuntan al mismo campo");
        Assert.assertEquals(porClase, porId, "el primer .campo es el usuario");
    }

    @Test(groups = {"regresion"}, description = "Localizar por tagName, linkText y partialLinkText")
    public void porEtiquetaYEnlace() {
        driver.get(Rutas.pagina("login.php"));
        Assert.assertEquals(driver.findElement(By.tagName("h2")).getText(), "Iniciar sesión");
        Assert.assertEquals(driver.findElement(By.linkText("¿Olvidó su clave?")).getAttribute("id"), "enlaceAyuda");
        Assert.assertEquals(driver.findElement(By.partialLinkText("Olvidó")).getAttribute("id"), "enlaceAyuda");
        Assert.assertEquals(driver.findElement(By.partialLinkText("Crear")).getAttribute("id"), "enlaceRegistro");
    }

    @Test(groups = {"regresion"}, description = "Localizar con selectores CSS")
    public void conCss() {
        driver.get(Rutas.pagina("login.php"));
        driver.findElement(By.cssSelector("input[type='password']")).sendKeys("1234");
        Assert.assertEquals(driver.findElement(By.cssSelector("#clave")).getAttribute("value"), "1234");
        Assert.assertEquals(driver.findElement(By.cssSelector("button#btnIngresar")).getText(), "Ingresar");
        Assert.assertEquals(driver.findElements(By.cssSelector("input.campo")).size(), 2);
    }

    @Test(groups = {"regresion"}, description = "Localizar con XPath")
    public void conXpath() {
        driver.get(Rutas.pagina("login.php"));
        String boton = driver.findElement(By.xpath("//button[text()='Ingresar']")).getAttribute("id");
        Assert.assertEquals(boton, "btnIngresar");
        String campo = driver.findElement(By.xpath("//label[text()='Clave']/following-sibling::input")).getAttribute("id");
        Assert.assertEquals(campo, "clave");
    }

    @Test(groups = {"regresion"}, description = "Identificar los elementos del DOM de una tabla")
    public void elementosDeLaTabla() {
        AccesoRapido.entrarComoAna(driver);
        int filas = driver.findElements(By.cssSelector("#tablaTickets tbody tr")).size();
        Assert.assertEquals(filas, 8, "filas de la tabla");
        String primeraCelda = driver.findElement(By.xpath("//table[@id='tablaTickets']//tbody/tr[1]/td[1]")).getText();
        Assert.assertEquals(primeraCelda, "TK-001");
        String estado = driver.findElement(By.xpath("//tr[@id='fila-TK-004']/td[4]")).getText();
        Assert.assertEquals(estado, "Abierto");
    }
}
