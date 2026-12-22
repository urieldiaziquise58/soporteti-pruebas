package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoTicketPagina;
import pages.PanelPagina;
import utilidades.PaginaDenegada;

import java.sql.SQLException;

// SoporteTI 3.0: control de acceso por roles (RBAC). Cada rol ve y puede hacer cosas distintas.
// El solicitante se crea directamente en la BD (PruebaBase lo borra al terminar cada prueba).
public class S18_RolesPermisosTest extends PruebaBase {

    private static final String SOLI = "prueba_soli";
    private static final String CLAVE_SOLI = "soli1";

    private PanelPagina entrarComoSolicitante() throws SQLException {
        ConsultasBD.insertarUsuarioConRol(SOLI, CLAVE_SOLI, "Sofia Solicitante", "SOLICITANTE");
        return new LoginPagina(driver).abrir().iniciarSesion(SOLI, CLAVE_SOLI);
    }

    // {usuario, clave, ve Dashboard, ve Usuarios, ve Auditoría}
    @DataProvider(name = "menuPorRol")
    public Object[][] menuPorRol() {
        return new Object[][] {
                {"ana", "1234", true, true, true},
                {"luis", "abcd", true, false, false},
                {"rosa", "r2026", true, false, false}
        };
    }

    @Test(dataProvider = "menuPorRol", groups = {"humo", "regresion"},
            description = "El menú muestra solo los módulos permitidos para el rol")
    public void menuSegunRol(String usuario, String clave, boolean dashboard, boolean usuarios, boolean auditoria) {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion(usuario, clave);
        Assert.assertEquals(panel.hayEnlace("enlaceDashboard"), dashboard, "Dashboard");
        Assert.assertEquals(panel.hayEnlace("enlaceUsuarios"), usuarios, "Usuarios");
        Assert.assertEquals(panel.hayEnlace("enlaceAuditoria"), auditoria, "Auditoría");
    }

    @Test(groups = {"regresion"}, description = "El solicitante no ve ningún módulo administrativo")
    public void solicitanteSinModulos() throws SQLException {
        PanelPagina panel = entrarComoSolicitante();
        Assert.assertEquals(panel.leerRol(), "Rol: Solicitante");
        Assert.assertFalse(panel.hayEnlace("enlaceDashboard"));
        Assert.assertFalse(panel.hayEnlace("enlaceUsuarios"));
        Assert.assertFalse(panel.hayEnlace("enlaceAuditoria"));
    }

    @Test(groups = {"regresion"}, description = "El solicitante solo ve sus propios tickets y no puede cerrarlos")
    public void solicitanteVeSoloLoSuyo() throws SQLException {
        PanelPagina panel = entrarComoSolicitante();
        Assert.assertEquals(panel.contarFilas(), 0, "Aún no tiene tickets");

        NuevoTicketPagina nuevo = panel.irANuevoTicket()
                .escribirTitulo("Teclado sin respuesta").escribirDescripcion("Algunas teclas no funcionan").guardar();
        String codigo = nuevo.leerCodigo().replace("Código de ticket:", "").trim();
        panel = nuevo.volver();

        Assert.assertEquals(panel.contarFilas(), 1, "Solo debe ver el ticket que creó");
        Assert.assertEquals(panel.leerIds().get(0), codigo);
        Assert.assertFalse(panel.hayBotonCerrar(codigo), "El solicitante no tiene el permiso tickets.actualizar");
        Assert.assertEquals(ConsultasBD.contarTicketsDe(SOLI), 1);
    }

    @Test(groups = {"regresion"}, description = "Entrar por dirección a un módulo sin permiso responde 403")
    public void tecnicoNoEntraAUsuarios() {
        new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        Assert.assertTrue(PaginaDenegada.abrirYLeer(driver, "usuarios.php").contains("No tiene permisos"));
        Assert.assertTrue(PaginaDenegada.abrirYLeer(driver, "auditoria.php").contains("No tiene permisos"));
    }

    @Test(groups = {"regresion"}, description = "El solicitante no puede ver el dashboard ni un ticket ajeno")
    public void solicitanteNoEntraAZonasAjenas() throws SQLException {
        entrarComoSolicitante();
        Assert.assertTrue(PaginaDenegada.abrirYLeer(driver, "dashboard.php").contains("No tiene permisos"));
        Assert.assertTrue(PaginaDenegada.abrirYLeer(driver, "ticket.php?codigo=TK-001").contains("No tiene permisos"));
    }

    @Test(groups = {"regresion"}, description = "Cada rol RBAC tiene la cantidad de permisos definida")
    public void permisosPorRolEnLaBD() throws SQLException {
        Assert.assertEquals(ConsultasBD.rolRbacDe("ana"), "ADMIN");
        Assert.assertEquals(ConsultasBD.contarPermisosDe("ana"), 11);
        Assert.assertEquals(ConsultasBD.rolRbacDe("luis"), "TECNICO");
        Assert.assertEquals(ConsultasBD.contarPermisosDe("luis"), 8);
        ConsultasBD.insertarUsuarioConRol(SOLI, CLAVE_SOLI, "Sofia Solicitante", "SOLICITANTE");
        Assert.assertEquals(ConsultasBD.contarPermisosDe(SOLI), 3);
    }
}
