package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.PanelPagina;
import pages.TicketPagina;

import java.sql.SQLException;

// SoporteTI 3.0: detalle del ticket (asignación, reglas de estado, comentarios e historial)
public class S20_DetalleTicketTest extends PruebaBase {

    private TicketPagina abrirComoLuis(String ticket) {
        new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        return TicketPagina.abrir(driver, ticket);
    }

    @Test(groups = {"humo", "regresion"}, description = "El detalle muestra los datos que hay en la BD")
    public void detalleCoincideConLaBD() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        TicketPagina t = panel.abrirTicket("TK-004");
        Assert.assertEquals(t.leerCodigo(), "TK-004");
        Assert.assertEquals(t.leerTitulo(), "PC no enciende");
        Assert.assertEquals(t.leerEstado(), ConsultasBD.estadoDeTicket("TK-004"));
        Assert.assertEquals(t.leerAsignado(), "Rosa Apaza");
        Assert.assertEquals(ConsultasBD.asignadoDe("TK-004"), "rosa");
    }

    @Test(groups = {"regresion"}, description = "Asignar un ticket guarda el responsable y deja historial")
    public void asignarTicket() throws SQLException {
        int historialAntes = ConsultasBD.contarHistorial("TK-005");
        TicketPagina t = abrirComoLuis("TK-005");
        Assert.assertEquals(t.leerAsignado(), "Sin asignar");

        t.asignarA("Luis Mamani");

        Assert.assertEquals(t.leerMensaje(), "Ticket asignado a luis");
        Assert.assertEquals(t.leerAsignado(), "Luis Mamani");
        Assert.assertEquals(ConsultasBD.asignadoDe("TK-005"), "luis");
        Assert.assertEquals(ConsultasBD.contarHistorial("TK-005"), historialAntes + 1);
    }

    // {ticket, estado nuevo, mensaje que debe mostrar la pantalla}
    @DataProvider(name = "cambiosDeEstado")
    public Object[][] cambiosDeEstado() {
        return new Object[][] {
                {"TK-008", "En proceso", "Asigne un técnico antes de pasar a En proceso"},
                {"TK-003", "En proceso", "Un ticket cerrado solo se puede reabrir"},
                {"TK-001", "Abierto", "El ticket ya está en ese estado"},
                {"TK-001", "Cerrado", "Estado cambiado a Cerrado"},
                {"TK-003", "Abierto", "Estado cambiado a Abierto"},
                {"TK-002", "Cerrado", "Estado cambiado a Cerrado"}
        };
    }

    @Test(dataProvider = "cambiosDeEstado", groups = {"regresion"},
            description = "Reglas de transición de estado: pantalla y BD coinciden")
    public void reglasDeEstado(String ticket, String nuevo, String esperado) throws SQLException {
        String estadoAntes = ConsultasBD.estadoDeTicket(ticket);
        TicketPagina t = abrirComoLuis(ticket).cambiarEstado(nuevo);

        boolean permitido = esperado.startsWith("Estado cambiado");
        String mostrado = permitido ? t.leerMensaje() : t.leerError();
        Assert.assertEquals(mostrado, esperado);
        Assert.assertEquals(ConsultasBD.estadoDeTicket(ticket), permitido ? nuevo : estadoAntes);
    }

    @Test(groups = {"regresion"}, description = "Comentarios: uno público y uno interno se guardan en la BD")
    public void agregarComentarios() throws SQLException {
        int antes = ConsultasBD.contarComentarios("TK-004");
        TicketPagina t = abrirComoLuis("TK-004");
        Assert.assertTrue(t.puedeMarcarInterno(), "El técnico puede marcar comentarios internos");

        t.comentar("Se revisó la fuente de poder", false);
        Assert.assertEquals(t.leerMensaje(), "Comentario agregado");
        t.comentar("Pedir repuesto a compras", true);

        Assert.assertTrue(t.hayComentarioConTexto("Se revisó la fuente de poder"));
        Assert.assertTrue(t.hayComentarioConTexto("[INTERNO]"));
        Assert.assertEquals(ConsultasBD.contarComentarios("TK-004"), antes + 2);
        Assert.assertEquals(ConsultasBD.contarComentariosInternos("TK-004"), 1);
    }

    @Test(groups = {"regresion"}, description = "Un comentario vacío se rechaza y no se guarda")
    public void comentarioVacio() throws SQLException {
        int antes = ConsultasBD.contarComentarios("TK-004");
        TicketPagina t = abrirComoLuis("TK-004").comentar("   ", false);
        Assert.assertEquals(t.leerError(), "Escriba un comentario");
        Assert.assertEquals(ConsultasBD.contarComentarios("TK-004"), antes);
    }

    @Test(groups = {"regresion"}, description = "El solicitante no ve comentarios internos ni los formularios del técnico")
    public void solicitanteSoloVeLoPublico() throws SQLException {
        ConsultasBD.insertarUsuarioConRol("prueba_soli", "soli1", "Sofia Solicitante", "SOLICITANTE");
        ConsultasBD.insertarTicket("TK-901", "Proyector sin imagen", "Media", "prueba_soli");
        ConsultasBD.insertarComentario("TK-901", "luis", "Respuesta para la solicitante", false);
        ConsultasBD.insertarComentario("TK-901", "luis", "Nota interna del equipo", true);

        new LoginPagina(driver).abrir().iniciarSesion("prueba_soli", "soli1");
        TicketPagina t = TicketPagina.abrir(driver, "TK-901");

        Assert.assertTrue(t.hayComentarioConTexto("Respuesta para la solicitante"));
        Assert.assertFalse(t.hayComentarioConTexto("Nota interna del equipo"), "El comentario interno no debe verse");
        Assert.assertEquals(t.contarComentarios(), 1);
        Assert.assertFalse(t.hayFormularioAsignar());
        Assert.assertFalse(t.hayFormularioEstado());
        Assert.assertFalse(t.puedeMarcarInterno());

        t.comentar("Gracias, ya funciona", false);       // el solicitante comenta (sin casilla de "interno")
        Assert.assertEquals(ConsultasBD.contarComentariosInternos("TK-901"), 1, "Sigue habiendo un solo comentario interno");
        Assert.assertEquals(ConsultasBD.contarComentarios("TK-901"), 3);
    }

    @Test(groups = {"regresion"}, description = "El SLA se muestra vencido en un ticket antiguo y en plazo en uno reciente")
    public void estadoDelSla() throws SQLException {
        ConsultasBD.insertarTicket("TK-902", "Ticket recién creado", "Baja", "ana");   // creado "ahora": siempre en plazo
        TicketPagina vencido = abrirComoLuis("TK-002");
        Assert.assertTrue(vencido.leerSla().startsWith("Vencido"), vencido.leerSla());
        TicketPagina enPlazo = TicketPagina.abrir(driver, "TK-902");
        Assert.assertTrue(enPlazo.leerSla().startsWith("En plazo"), enPlazo.leerSla());
    }

    @Test(groups = {"regresion"}, description = "El historial del ticket crece con cada cambio de estado")
    public void historialCrece() throws SQLException {
        int antes = ConsultasBD.contarHistorial("TK-001");
        TicketPagina t = abrirComoLuis("TK-001");
        int filasAntes = t.contarEventosHistorial();
        t.cambiarEstado("Cerrado");
        Assert.assertEquals(t.contarEventosHistorial(), filasAntes + 1);
        Assert.assertEquals(ConsultasBD.contarHistorial("TK-001"), antes + 1);
    }
}
