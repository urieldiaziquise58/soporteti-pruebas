package pruebas;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.locators.RelativeLocator;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilidades.AccesoRapido;
import utilidades.Rutas;

// Sesión 10: localizadores relativos (above, below, toLeftOf, toRightOf, near)
// Se apoyan en la posición de los elementos en nuevo.php, así que el navegador debe estar maximizado.
public class S10_RelativosTest extends PruebaBase {

    @Test(groups = {"regresion"}, description = "below: el área de texto está debajo del título")
    public void debajoDe() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        WebElement area = driver.findElement(RelativeLocator.with(By.tagName("textarea")).below(By.id("titulo")));
        Assert.assertEquals(area.getAttribute("id"), "descripcion");
    }

    @Test(groups = {"regresion"}, description = "above: el campo de texto que está encima de la descripción")
    public void encimaDe() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        WebElement campo = driver.findElement(RelativeLocator.with(By.tagName("input")).above(By.id("descripcion")));
        Assert.assertEquals(campo.getAttribute("id"), "titulo");
    }

    @Test(groups = {"regresion"}, description = "toRightOf / toLeftOf: las dos listas están una al lado de la otra")
    public void izquierdaYDerecha() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        WebElement derecha = driver.findElement(RelativeLocator.with(By.tagName("select")).toRightOf(By.id("categoria")));
        WebElement izquierda = driver.findElement(RelativeLocator.with(By.tagName("select")).toLeftOf(By.id("prioridad")));
        Assert.assertEquals(derecha.getAttribute("id"), "prioridad");
        Assert.assertEquals(izquierda.getAttribute("id"), "categoria");
    }

    @Test(groups = {"regresion"}, description = "near: la etiqueta que está junto a la casilla")
    public void cercaDe() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        WebElement etiqueta = driver.findElement(RelativeLocator.with(By.tagName("label")).near(By.id("urgente"), 30));
        Assert.assertEquals(etiqueta.getText(), "Marcar como urgente");
    }

    @Test(groups = {"regresion"}, description = "Combinar: un botón debajo de la casilla y a la izquierda de 'Volver'")
    public void combinados() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        WebElement boton = driver.findElement(RelativeLocator.with(By.tagName("button"))
                .below(By.id("urgente")).toLeftOf(By.id("btnVolver")));
        Assert.assertEquals(boton.getAttribute("id"), "btnGuardar");
    }
}
