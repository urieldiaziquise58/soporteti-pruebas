package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

// Page Object de nuevo.php
public class NuevoTicketPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By tituloPagina = By.id("tituloPagina");
    private final By campoTitulo = By.id("titulo");
    private final By campoDescripcion = By.id("descripcion");
    private final By listaCategoria = By.id("categoria");
    private final By listaPrioridad = By.id("prioridad");
    private final By casillaUrgente = By.id("urgente");
    private final By botonGuardar = By.id("btnGuardar");
    private final By botonVolver = By.id("btnVolver");
    private final By mensajeError = By.id("error");
    private final By mensaje = By.id("mensaje");
    private final By codigoTicket = By.id("codigoTicket");

    public NuevoTicketPagina(WebDriver driver) {
        super(driver);
        espera.until(ExpectedConditions.visibilityOfElementLocated(tituloPagina));
    }

    // 2. ACCIONES
    public NuevoTicketPagina escribirTitulo(String titulo) {
        escribir(campoTitulo, titulo);
        return this;
    }

    public NuevoTicketPagina escribirDescripcion(String descripcion) {
        escribir(campoDescripcion, descripcion);
        return this;
    }

    public NuevoTicketPagina elegirCategoria(String categoria) {
        new Select(driver.findElement(listaCategoria)).selectByVisibleText(categoria);
        return this;
    }

    public NuevoTicketPagina elegirPrioridad(String prioridad) {
        new Select(driver.findElement(listaPrioridad)).selectByVisibleText(prioridad);
        return this;
    }

    public NuevoTicketPagina marcarUrgente() {
        if (!driver.findElement(casillaUrgente).isSelected()) {
            hacerClic(casillaUrgente);
        }
        return this;
    }

    public NuevoTicketPagina guardar() {
        hacerClic(botonGuardar);
        return this;
    }

    public PanelPagina volver() {
        hacerClic(botonVolver);
        return new PanelPagina(driver);
    }

    // 3. LECTURAS
    public boolean estaGuardarHabilitado() {
        return driver.findElement(botonGuardar).isEnabled();
    }

    public String leerError() {
        return leerTextoNoVacio(mensajeError);
    }

    // Al guardar la página se recarga; leerTexto espera a que aparezca el mensaje
    public String leerMensaje() {
        return leerTexto(mensaje);
    }

    // "Código de ticket: TK-009" -> "TK-009"
    public String leerCodigo() {
        return leerTexto(codigoTicket).replace("Código de ticket: ", "");
    }

    public String leerPrioridadElegida() {
        return new Select(driver.findElement(listaPrioridad)).getFirstSelectedOption().getText();
    }
}
