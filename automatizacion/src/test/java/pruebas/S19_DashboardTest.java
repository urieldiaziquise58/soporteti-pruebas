package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.DashboardPagina;
import pages.LoginPagina;
import pages.PanelPagina;

import java.sql.SQLException;

// SoporteTI 3.0: los indicadores de pantalla deben coincidir con lo que dice la base de datos
public class S19_DashboardTest extends PruebaBase {

    private DashboardPagina abrirDashboard(String usuario, String clave) {
        return new LoginPagina(driver).abrir().iniciarSesion(usuario, clave).irADashboard();
    }

    @Test(groups = {"humo", "regresion"}, description = "Los KPI de estado coinciden con la BD")
    public void kpisCoincidenConLaBD() throws SQLException {
        DashboardPagina d = abrirDashboard("ana", "1234");
        SoftAssert suave = new SoftAssert();
        suave.assertEquals(d.total(), ConsultasBD.contarTickets(), "total");
        suave.assertEquals(d.abiertos(), ConsultasBD.contarPorEstado("Abierto"), "abiertos");
        suave.assertEquals(d.enProceso(), ConsultasBD.contarPorEstado("En proceso"), "en proceso");
        suave.assertEquals(d.cerrados(), ConsultasBD.contarPorEstado("Cerrado"), "cerrados");
        suave.assertEquals(d.sinAsignar(), ConsultasBD.contarSinAsignar(), "sin asignar");
        suave.assertAll();
    }

    @Test(groups = {"regresion"}, description = "Los tickets vencidos del SLA coinciden con la BD")
    public void vencidosCoincidenConLaBD() throws SQLException {
        DashboardPagina d = abrirDashboard("luis", "abcd");
        int enBd = ConsultasBD.contarVencidos();
        Assert.assertEquals(d.vencidos(), enBd);
        Assert.assertEquals(d.contarFilasVencidos(), enBd, "La tabla lista tantos tickets como el KPI");
        Assert.assertTrue(enBd >= 2, "TK-001 y TK-002 están vencidos en los datos de demostración");
    }

    @Test(groups = {"regresion"}, description = "La resolución promedio y el cumplimiento SLA se calculan con los cerrados")
    public void resolucionYCumplimiento() {
        DashboardPagina d = abrirDashboard("ana", "1234");
        // TK-003 (Baja, 10 h) y TK-007 (Media, 6 h): promedio 8 h; ambos dentro de su objetivo (24 h y 12 h)
        Assert.assertEquals(d.kpiTexto("kpiResolucion"), "8 h");
        Assert.assertEquals(d.kpiTexto("kpiCumplimiento"), "100%");
    }

    @Test(groups = {"regresion"}, description = "Cerrar un ticket en el panel actualiza el dashboard")
    public void cerrarTicketActualizaIndicadores() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        panel.cerrarTicket("TK-001", true);
        DashboardPagina d = panel.irADashboard();
        Assert.assertEquals(d.cerrados(), 3);
        Assert.assertEquals(d.abiertos(), 3);
        Assert.assertEquals(d.total(), 8, "El total no cambia");
    }

    @Test(groups = {"regresion"}, description = "Filtro por fechas: un rango sin tickets muestra ceros")
    public void filtroPorFechasSinResultados() {
        DashboardPagina d = abrirDashboard("ana", "1234").filtrar("2000-01-01", "2000-01-02");
        Assert.assertEquals(d.total(), 0);
        Assert.assertEquals(d.vencidos(), 0);
    }

    @Test(groups = {"regresion"}, description = "Filtro por fechas: un rango amplio muestra todos los tickets")
    public void filtroPorFechasAmplio() throws SQLException {
        DashboardPagina d = abrirDashboard("ana", "1234").filtrar("2000-01-01", "2099-12-31");
        Assert.assertEquals(d.total(), ConsultasBD.contarTickets());
    }

    @Test(groups = {"regresion"}, description = "Fechas invertidas muestran un error")
    public void fechasInvertidas() {
        DashboardPagina d = abrirDashboard("ana", "1234").filtrar("2026-12-31", "2026-01-01");
        Assert.assertEquals(d.leerError(), "La fecha inicial no puede ser mayor que la final");
    }

    @Test(groups = {"regresion"}, description = "La carga por técnico lista a los técnicos con tickets")
    public void cargaPorTecnico() {
        DashboardPagina d = abrirDashboard("ana", "1234");
        Assert.assertEquals(d.contarFilasTecnico(), 2, "Luis y Rosa tienen tickets asignados");
    }
}
