package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AuditoriaPagina;
import pages.LoginPagina;
import pages.PanelPagina;

import java.sql.SQLException;

// SoporteTI 3.0: cada acción importante deja una fila en la tabla auditoria
public class S22_AuditoriaTest extends PruebaBase {

    // La auditoría NO se borra entre pruebas, por eso se compara "antes" contra "después"
    @Test(groups = {"humo", "regresion"}, description = "Un login correcto queda registrado")
    public void loginCorrectoSeAudita() throws SQLException {
        int antes = ConsultasBD.contarAuditoria("login_ok");
        new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        Assert.assertEquals(ConsultasBD.contarAuditoria("login_ok"), antes + 1);
    }

    @Test(groups = {"regresion"}, description = "Un login fallido y uno de usuario bloqueado quedan registrados")
    public void loginFallidoSeAudita() throws SQLException {
        int fallidos = ConsultasBD.contarAuditoria("login_fallido");
        int bloqueados = ConsultasBD.contarAuditoria("login_bloqueado");
        LoginPagina login = new LoginPagina(driver).abrir();
        login.intentarIniciarSesion("ana", "9999");
        Assert.assertEquals(login.leerError(), "Usuario o clave incorrectos");
        Assert.assertEquals(ConsultasBD.contarAuditoria("login_fallido"), fallidos + 1);

        login = new LoginPagina(driver).abrir();   // página limpia: sin el error anterior
        login.intentarIniciarSesion("pedro", "0000");
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
        Assert.assertEquals(ConsultasBD.contarAuditoria("login_bloqueado"), bloqueados + 1);
    }

    @Test(groups = {"regresion"}, description = "Cerrar un ticket y cerrar sesión quedan registrados")
    public void cerrarTicketYSesionSeAuditan() throws SQLException {
        int tickets = ConsultasBD.contarAuditoria("ticket_cerrado");
        int salidas = ConsultasBD.contarAuditoria("logout");
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        panel.cerrarTicket("TK-005", true);
        Assert.assertEquals(ConsultasBD.contarAuditoria("ticket_cerrado"), tickets + 1);
        panel.cerrarSesion().leerTitulo();
        Assert.assertEquals(ConsultasBD.contarAuditoria("logout"), salidas + 1);
    }

    @Test(groups = {"regresion"}, description = "Un acceso sin permiso queda registrado como acceso_denegado")
    public void accesoDenegadoSeAudita() throws SQLException {
        int antes = ConsultasBD.contarAuditoria("acceso_denegado");
        new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        driver.get(utilidades.Rutas.pagina("usuarios.php"));
        utilidades.RitmoVisual.despuesDeNavegar();
        Assert.assertEquals(ConsultasBD.contarAuditoria("acceso_denegado"), antes + 1);
    }

    @Test(groups = {"regresion"}, description = "La pantalla de auditoría solo muestra la acción filtrada")
    public void filtrarPorAccion() throws SQLException {
        new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd").cerrarSesion();   // genera login_ok y logout
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        AuditoriaPagina auditoria = panel.irAAuditoria().filtrarPorAccion("logout");

        Assert.assertFalse(auditoria.leerAcciones().isEmpty());
        for (String accion : auditoria.leerAcciones()) {
            Assert.assertEquals(accion, "logout");
        }
    }

    @Test(groups = {"regresion"}, description = "La auditoría no guarda claves")
    public void noGuardaClaves() throws SQLException {
        new LoginPagina(driver).abrir().intentarIniciarSesion("ana", "claveSecreta999");
        Assert.assertEquals(ConsultasBD.contarAuditoria("login_fallido") > 0, true);
        Assert.assertEquals(ConsultasBD.contarFilasAuditoriaQueContienen("claveSecreta999"), 0);
    }
}
