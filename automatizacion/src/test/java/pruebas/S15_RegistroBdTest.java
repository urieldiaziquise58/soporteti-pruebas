package pruebas;

import basedatos.ConsultasBD;
import datos.DatosSoporte;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.PanelPagina;
import pages.RegistroPagina;

import java.sql.SQLException;

// Sesión 15: crear una cuenta en pantalla debe crear el usuario en la BD.
// Los usuarios de prueba empiezan con "prueba_"; PruebaBase los borra al terminar cada prueba.
public class S15_RegistroBdTest extends PruebaBase {

    private static final String USUARIO = "prueba_auto";

    @Test(groups = {"regresion"}, description = "El registro crea el usuario en la BD")
    public void registroCreaUsuario() throws SQLException {
        Assert.assertNull(ConsultasBD.nombreDeUsuario(USUARIO), "Aún no debe existir");

        RegistroPagina registro = new RegistroPagina(driver).abrir()
                .registrar("Usuario De Prueba", USUARIO, "clave123");
        Assert.assertEquals(registro.leerMensaje(), "Cuenta creada para prueba_auto");

        Assert.assertEquals(ConsultasBD.nombreDeUsuario(USUARIO), "Usuario De Prueba");
        Assert.assertEquals(ConsultasBD.rolDeUsuario(USUARIO), "Solicitante");
    }

    @Test(groups = {"regresion"}, description = "La cuenta nueva puede iniciar sesión")
    public void cuentaNuevaIngresa() {
        RegistroPagina registro = new RegistroPagina(driver).abrir()
                .registrar("Usuario De Prueba", USUARIO, "clave123");
        registro.leerMensaje();                                  // espera a que termine el registro
        PanelPagina panel = registro.volverAlLogin().iniciarSesion(USUARIO, "clave123");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), Usuario De Prueba");
    }

    @Test(groups = {"regresion"}, description = "Se llega al registro desde el login")
    public void irAlRegistroDesdeElLogin() {
        RegistroPagina registro = new LoginPagina(driver).abrir().irARegistro();
        registro.registrar("", "", "");
        Assert.assertEquals(registro.leerError(), "Complete todos los campos");
    }

    // ---- Tarea final de la guía: registros válidos e inválidos con DataProvider y BD ----

    @Test(dataProvider = "registrosValidos", dataProviderClass = DatosSoporte.class,
            groups = {"humo", "regresion"}, description = "Registros válidos: pantalla y BD")
    public void registrosValidos(String nombre, String usuario, String clave) throws SQLException {
        RegistroPagina registro = new RegistroPagina(driver).abrir().registrar(nombre, usuario, clave);
        Assert.assertEquals(registro.leerMensaje(), "Cuenta creada para " + usuario);
        Assert.assertEquals(ConsultasBD.nombreDeUsuario(usuario), nombre);
    }

    @Test(dataProvider = "registrosInvalidos", dataProviderClass = DatosSoporte.class,
            groups = {"regresion"}, description = "Registros inválidos: error en pantalla y la BD no cambia")
    public void registrosInvalidos(String nombre, String usuario, String clave, String error) throws SQLException {
        int antes = ConsultasBD.contarUsuarios();
        RegistroPagina registro = new RegistroPagina(driver).abrir().registrar(nombre, usuario, clave);
        Assert.assertEquals(registro.leerError(), error);
        Assert.assertEquals(ConsultasBD.contarUsuarios(), antes, "No debe crearse ningún usuario");
        Assert.assertEquals(ConsultasBD.nombreDeUsuario("ana"), "Ana Quispe", "La cuenta original no debe cambiar");
    }
}
