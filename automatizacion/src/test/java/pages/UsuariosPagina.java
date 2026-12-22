package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

// Page Object de usuarios.php (administración de usuarios y roles)
public class UsuariosPagina extends PaginaBase {

    private final By mensaje = By.id("mensaje");
    private final By error = By.id("error");

    public UsuariosPagina(WebDriver driver) {
        super(driver);
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("tablaUsuarios")));
    }

    public UsuariosPagina cambiarRol(String usuario, String rolVisible) {
        new Select(espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("selRol-" + usuario)))).selectByVisibleText(rolVisible);
        return enviar(By.id("btnRol-" + usuario));
    }

    public UsuariosPagina alternarBloqueo(String usuario) {
        return enviar(By.id("btnBloq-" + usuario));
    }

    public UsuariosPagina crearUsuario(String nombre, String usuario, String clave, String rolVisible) {
        escribir(By.id("nuevoNombre"), nombre);
        escribir(By.id("nuevoUsuario"), usuario);
        escribir(By.id("nuevaClave"), clave);
        new Select(driver.findElement(By.id("nuevoRol"))).selectByVisibleText(rolVisible);
        return enviar(By.id("btnCrearUsuario"));
    }

    private UsuariosPagina enviar(By boton) {
        org.openqa.selenium.WebElement anterior = driver.findElement(boton);
        hacerClic(boton);
        esperarRecargaDe(anterior);
        espera.until(d -> !d.findElements(mensaje).isEmpty() || !d.findElement(error).getText().isEmpty());
        return this;
    }

    public String leerRolDe(String usuario) { return leerTexto(By.id("rol-u-" + usuario)); }
    public String leerEstadoDe(String usuario) { return leerTexto(By.id("estado-u-" + usuario)); }
    public String leerMensaje() { return leerTexto(mensaje); }
    public String leerError() { return driver.findElement(error).getText(); }
    public boolean hayUsuario(String usuario) { return existe(By.id("fila-u-" + usuario)); }
    public int contarUsuarios() { return Integer.parseInt(leerTexto(By.id("totalUsuarios"))); }
    public LoginPagina cerrarSesion() { hacerClic(By.id("btnSalir")); return new LoginPagina(driver); }
}
