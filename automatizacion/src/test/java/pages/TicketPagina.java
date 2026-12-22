package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import utilidades.Rutas;

// Page Object de ticket.php (detalle: asignar, cambiar estado, comentarios e historial)
public class TicketPagina extends PaginaBase {

    private final By codigo = By.id("tkCodigo");
    private final By titulo = By.id("tkTitulo");
    private final By estado = By.id("tkEstado");
    private final By prioridad = By.id("tkPrioridad");
    private final By asignado = By.id("tkAsignado");
    private final By sla = By.id("tkSla");
    private final By listaAsignado = By.id("asignado");
    private final By botonAsignar = By.id("btnAsignar");
    private final By listaEstado = By.id("nuevoEstado");
    private final By botonEstado = By.id("btnEstado");
    private final By campoComentario = By.id("comentario");
    private final By casillaInterno = By.id("interno");
    private final By botonComentar = By.id("btnComentar");
    private final By comentarios = By.cssSelector("#listaComentarios .comentario");
    private final By filasHistorial = By.cssSelector("#tablaHistorial tbody tr");
    private final By mensaje = By.id("mensaje");
    private final By error = By.id("error");

    public TicketPagina(WebDriver driver) {
        super(driver);
        espera.until(ExpectedConditions.visibilityOfElementLocated(codigo));
    }

    // Abre el detalle directamente por dirección (el usuario debe tener sesión)
    public static TicketPagina abrir(WebDriver driver, String idTicket) {
        driver.get(Rutas.pagina("ticket.php?codigo=" + idTicket));
        utilidades.RitmoVisual.despuesDeNavegar();
        return new TicketPagina(driver);
    }

    // 2. ACCIONES (cada una envía un formulario: la página se recarga)
    public TicketPagina asignarA(String nombreVisible) {
        new Select(espera.until(ExpectedConditions.visibilityOfElementLocated(listaAsignado))).selectByVisibleText(nombreVisible);
        return enviar(botonAsignar);
    }

    public TicketPagina cambiarEstado(String nuevoEstado) {
        new Select(espera.until(ExpectedConditions.visibilityOfElementLocated(listaEstado))).selectByVisibleText(nuevoEstado);
        return enviar(botonEstado);
    }

    public TicketPagina comentar(String texto, boolean interno) {
        escribir(campoComentario, texto);
        if (interno) {
            hacerClic(casillaInterno);
        }
        return enviar(botonComentar);
    }

    // Tras enviar, el servidor siempre responde con un mensaje (#mensaje) o un error (#error con texto)
    private TicketPagina enviar(By boton) {
        org.openqa.selenium.WebElement anterior = driver.findElement(boton);
        hacerClic(boton);
        esperarRecargaDe(anterior);   // primero se va la página vieja (puede tener un mensaje anterior)
        espera.until(d -> !d.findElements(mensaje).isEmpty() || !d.findElement(error).getText().isEmpty());
        return this;
    }

    // 3. LECTURAS
    public String leerCodigo() { return leerTexto(codigo); }
    public String leerTitulo() { return leerTexto(titulo); }
    public String leerEstado() { return leerTexto(estado); }
    public String leerPrioridad() { return leerTexto(prioridad); }
    public String leerAsignado() { return leerTexto(asignado); }
    public String leerSla() { return leerTexto(sla); }
    public String leerMensaje() { return leerTexto(mensaje); }
    public String leerError() { return driver.findElement(error).getText(); }

    public int contarComentarios() { return driver.findElements(comentarios).size(); }
    public int contarEventosHistorial() { return driver.findElements(filasHistorial).size(); }

    public boolean hayComentarioConTexto(String texto) {
        return driver.findElements(comentarios).stream().anyMatch(c -> c.getText().contains(texto));
    }

    public boolean hayFormularioAsignar() { return existe(By.id("formAsignar")); }
    public boolean hayFormularioEstado() { return existe(By.id("formEstado")); }
    public boolean puedeMarcarInterno() { return existe(casillaInterno); }
}
