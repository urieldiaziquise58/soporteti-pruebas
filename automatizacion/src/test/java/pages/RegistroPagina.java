package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilidades.Rutas;

// Page Object de registro.php
public class RegistroPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By campoNombre = By.id("nombre");
    private final By campoUsuario = By.id("usuario");
    private final By campoClave = By.id("clave");
    private final By botonRegistrar = By.id("btnRegistrar");
    private final By mensaje = By.id("mensaje");
    private final By mensajeError = By.id("error");
    private final By enlaceLogin = By.id("enlaceLogin");

    public RegistroPagina(WebDriver driver) {
        super(driver);
    }

    // 2. ACCIONES
    public RegistroPagina abrir() {
        driver.get(Rutas.pagina("registro.php"));
        return this;
    }

    public RegistroPagina registrar(String nombre, String usuario, String clave) {
        // los campos vacíos no se escriben (sendKeys("") no hace nada)
        escribir(campoNombre, nombre);
        escribir(campoUsuario, usuario);
        escribir(campoClave, clave);
        hacerClic(botonRegistrar);
        return this;
    }

    public LoginPagina volverAlLogin() {
        hacerClic(enlaceLogin);
        return new LoginPagina(driver);
    }

    // 3. LECTURAS
    // Al registrar la página se recarga: leerMensaje / leerError esperan a que aparezca el texto
    public String leerMensaje() {
        return leerTexto(mensaje);
    }

    // "error" siempre existe pero vacío: esperamos a que tenga texto
    public String leerError() {
        return leerTextoNoVacio(mensajeError);
    }
}
