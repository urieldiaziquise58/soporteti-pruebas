package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utilidades.Rutas;

// Page Object de login.php
public class LoginPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By titulo = By.id("titulo");
    private final By campoUsuario = By.id("usuario");
    private final By campoClave = By.id("clave");
    private final By casillaRecordar = By.id("recordar");
    private final By botonIngresar = By.id("btnIngresar");
    private final By mensajeError = By.id("error");
    private final By enlaceAyuda = By.id("enlaceAyuda");
    private final By enlaceRegistro = By.id("enlaceRegistro");
    private final By mensajeAyuda = By.id("ayuda");

    public LoginPagina(WebDriver driver) {
        super(driver);
    }

    // 2. ACCIONES
    public LoginPagina abrir() {
        driver.get(Rutas.pagina("login.php"));
        return this;
    }

    public void escribirUsuario(String usuario) {
        escribir(campoUsuario, usuario);
    }

    public void escribirClave(String clave) {
        escribir(campoClave, clave);
    }

    public void hacerClicEnIngresar() {
        hacerClic(botonIngresar);
    }

    public LoginPagina marcarRecordar() {
        if (!driver.findElement(casillaRecordar).isSelected()) {
            hacerClic(casillaRecordar);
        }
        return this;
    }

    // Login correcto: termina en el panel
    public PanelPagina iniciarSesion(String usuario, String clave) {
        escribirUsuario(usuario);
        escribirClave(clave);
        hacerClicEnIngresar();
        return new PanelPagina(driver);
    }

    // Login incorrecto: se queda en el login
    public LoginPagina intentarIniciarSesion(String usuario, String clave) {
        escribirUsuario(usuario);
        escribirClave(clave);
        hacerClicEnIngresar();
        return this;
    }

    public LoginPagina pedirAyuda() {
        hacerClic(enlaceAyuda);
        return this;
    }

    public RegistroPagina irARegistro() {
        hacerClic(enlaceRegistro);
        return new RegistroPagina(driver);
    }

    // Entrar al panel sin haber iniciado sesión: el sistema debe devolver al login
    public LoginPagina intentarEntrarAlPanelSinSesion() {
        driver.get(Rutas.pagina("panel.php"));
        espera.until(ExpectedConditions.urlContains("login.php"));
        return this;
    }

    // 3. LECTURAS
    public String leerTitulo() {
        return leerTexto(titulo);
    }

    public String leerError() {
        return leerTextoNoVacio(mensajeError);
    }

    public String leerAyuda() {
        return leerTexto(mensajeAyuda);
    }

    public boolean estaMarcadoRecordar() {
        return driver.findElement(casillaRecordar).isSelected();
    }
}
