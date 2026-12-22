package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.PanelPagina;
import pages.UsuariosPagina;

import java.sql.SQLException;

// SoporteTI 3.0: administración de usuarios y roles (solo el Administrador)
public class S21_AdminUsuariosTest extends PruebaBase {

    private UsuariosPagina entrarComoAna() {
        return new LoginPagina(driver).abrir().iniciarSesion("ana", "1234").irAUsuarios();
    }

    @Test(groups = {"humo", "regresion"}, description = "La lista de usuarios coincide con la BD")
    public void listaDeUsuarios() throws SQLException {
        UsuariosPagina u = entrarComoAna();
        Assert.assertEquals(u.contarUsuarios(), ConsultasBD.contarUsuarios());
        Assert.assertEquals(u.leerRolDe("ana"), "Administrador");
        Assert.assertEquals(u.leerRolDe("luis"), "Técnico");
        Assert.assertEquals(u.leerEstadoDe("pedro"), "Bloqueado");
    }

    @Test(groups = {"regresion"}, description = "Cambiar el rol actualiza la BD y los permisos de esa persona")
    public void cambiarRol() throws SQLException {
        UsuariosPagina u = entrarComoAna().cambiarRol("rosa", "Solicitante");
        Assert.assertEquals(u.leerMensaje(), "Rol de rosa cambiado a Solicitante");
        Assert.assertEquals(u.leerRolDe("rosa"), "Solicitante");
        Assert.assertEquals(ConsultasBD.rolRbacDe("rosa"), "SOLICITANTE");
        Assert.assertEquals(ConsultasBD.rolDeUsuario("rosa"), "Solicitante");

        // Rosa ya no tiene el permiso del dashboard
        PanelPagina panelRosa = u.cerrarSesion().iniciarSesion("rosa", "r2026");
        Assert.assertEquals(panelRosa.leerRol(), "Rol: Solicitante");
        Assert.assertFalse(panelRosa.hayEnlace("enlaceDashboard"));
    }

    @Test(groups = {"regresion"}, description = "Un usuario bloqueado ya no puede iniciar sesión")
    public void bloquearUsuario() throws SQLException {
        UsuariosPagina u = entrarComoAna().alternarBloqueo("luis");
        Assert.assertEquals(u.leerMensaje(), "Usuario luis bloqueado");
        Assert.assertTrue(ConsultasBD.estaBloqueado("luis"));

        LoginPagina login = u.cerrarSesion().intentarIniciarSesion("luis", "abcd");
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
    }

    @Test(groups = {"regresion"}, description = "Desbloquear a un usuario le devuelve el acceso")
    public void desbloquearUsuario() throws SQLException {
        UsuariosPagina u = entrarComoAna().alternarBloqueo("pedro");
        Assert.assertEquals(u.leerMensaje(), "Usuario pedro desbloqueado");
        Assert.assertFalse(ConsultasBD.estaBloqueado("pedro"));
        PanelPagina panel = u.cerrarSesion().iniciarSesion("pedro", "0000");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), Pedro Condori");
    }

    @Test(groups = {"regresion"}, description = "El administrador no puede modificar su propia cuenta")
    public void noPuedeModificarseASiMisma() throws SQLException {
        UsuariosPagina u = entrarComoAna().alternarBloqueo("ana");
        Assert.assertEquals(u.leerError(), "No puede modificar su propia cuenta");
        Assert.assertFalse(ConsultasBD.estaBloqueado("ana"));
        u.cambiarRol("ana", "Solicitante");
        Assert.assertEquals(ConsultasBD.rolRbacDe("ana"), "ADMIN");
    }

    @Test(groups = {"regresion"}, description = "Crear un usuario con rol desde la administración")
    public void crearUsuario() throws SQLException {
        UsuariosPagina u = entrarComoAna().crearUsuario("Tecnico Nuevo", "prueba_tec", "tec123", "Técnico");
        Assert.assertEquals(u.leerMensaje(), "Usuario prueba_tec creado como Técnico");
        Assert.assertTrue(u.hayUsuario("prueba_tec"));
        Assert.assertEquals(ConsultasBD.nombreDeUsuario("prueba_tec"), "Tecnico Nuevo");
        Assert.assertEquals(ConsultasBD.rolRbacDe("prueba_tec"), "TECNICO");

        PanelPagina panel = u.cerrarSesion().iniciarSesion("prueba_tec", "tec123");
        Assert.assertTrue(panel.hayEnlace("enlaceDashboard"));
    }

    @Test(groups = {"regresion"}, description = "Crear usuario con datos inválidos o repetidos muestra error y no cambia la BD")
    public void crearUsuarioInvalido() throws SQLException {
        int antes = ConsultasBD.contarUsuarios();
        UsuariosPagina u = entrarComoAna().crearUsuario("Repetida", "ana", "1234", "Técnico");
        Assert.assertEquals(u.leerError(), "El usuario ya existe");
        u.crearUsuario("Corto", "ab", "1234", "Técnico");
        Assert.assertTrue(u.leerError().startsWith("Revise los datos"));
        Assert.assertEquals(ConsultasBD.contarUsuarios(), antes);
    }
}
