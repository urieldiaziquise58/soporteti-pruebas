package pruebas;

import basedatos.BaseDatos;
import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Sesión 15 (primera parte): JDBC. Solo base de datos, sin abrir el navegador.
public class S15_ConsultasBdTest {

    @Test(groups = {"humo", "regresion"}, description = "Conectarse a la base de datos")
    public void conectar() throws SQLException {
        try (Connection con = BaseDatos.conectar()) {
            Assert.assertTrue(con.isValid(2), "La conexión debe estar activa");
        }
    }

    @Test(groups = {"regresion"}, description = "Los cinco pasos de JDBC: contar tickets")
    public void cincoPasosDeJdbc() throws SQLException {
        Connection con = BaseDatos.conectar();                                          // 1. conectar
        PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM tickets");     // 2. preparar
        ResultSet rs = ps.executeQuery();                                                // 3. ejecutar
        rs.next();                                                                       // 4. leer
        int cantidad = rs.getInt(1);
        con.close();                                                                     // 5. cerrar
        Assert.assertEquals(cantidad, 8);
    }

    @Test(groups = {"regresion"}, description = "Tickets por estado")
    public void ticketsPorEstado() throws SQLException {
        Assert.assertEquals(ConsultasBD.contarPorEstado("Abierto"), 4);
        Assert.assertEquals(ConsultasBD.contarPorEstado("En proceso"), 2);
        Assert.assertEquals(ConsultasBD.contarPorEstado("Cerrado"), 2);
        Assert.assertEquals(ConsultasBD.contarPorEstado("Inexistente"), 0);
    }

    @Test(groups = {"regresion"}, description = "Consulta con parámetro (?): datos de un usuario")
    public void datosDeUsuario() throws SQLException {
        Assert.assertEquals(ConsultasBD.nombreDeUsuario("ana"), "Ana Quispe");
        Assert.assertEquals(ConsultasBD.rolDeUsuario("luis"), "Técnico");
        Assert.assertNull(ConsultasBD.nombreDeUsuario("fantasma"));
    }

    @Test(groups = {"regresion"}, description = "Consulta con JOIN: datos de un ticket")
    public void datosDeUnTicket() throws SQLException {
        Assert.assertEquals(ConsultasBD.datosDelTicket("TK-001"), "Impresora sin tinta | Media | Abierto | luis");
        Assert.assertNull(ConsultasBD.datosDelTicket("TK-999"));
    }

    @Test(groups = {"regresion"}, description = "Búsqueda con LIKE")
    public void ticketsConTitulo() throws SQLException {
        Assert.assertEquals(ConsultasBD.contarTicketsConTitulo("sin"), 3);
    }
}
