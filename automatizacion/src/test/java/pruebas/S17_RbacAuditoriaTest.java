package pruebas;

import basedatos.BaseDatos;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

// SoporteTI 3.0, Fase 1: verifica por JDBC la migración 001 (RBAC, auditoría, SLA, índices).
// Grupo "v3": se ejecuta con testng-v3.xml, solo sobre una base con la migración aplicada.
public class S17_RbacAuditoriaTest {

    private int escalar(String sql, String... params) throws SQLException {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private Set<String> permisosDe(String usuario) throws SQLException {
        String sql = "SELECT p.codigo FROM usuarios u JOIN usuario_rol ur ON ur.usuario_id=u.id "
                   + "JOIN rol_permiso rp ON rp.rol_id=ur.rol_id JOIN permisos p ON p.id=rp.permiso_id WHERE u.usuario=?";
        Set<String> r = new HashSet<>();
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) r.add(rs.getString(1)); }
        }
        return r;
    }

    @Test(groups = {"v3"}, description = "Existen las seis tablas nuevas")
    public void existenTablasNuevas() throws SQLException {
        int n = escalar("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() "
                + "AND table_name IN ('roles','permisos','rol_permiso','usuario_rol','auditoria','configuracion_sla')");
        Assert.assertEquals(n, 6);
    }

    @Test(groups = {"v3"}, description = "Toda cuenta tiene rol RBAC")
    public void ningunaCuentaSinRol() throws SQLException {
        Assert.assertEquals(escalar("SELECT COUNT(*) FROM usuarios u LEFT JOIN usuario_rol ur ON ur.usuario_id=u.id WHERE ur.usuario_id IS NULL"), 0);
    }

    @Test(groups = {"v3"}, description = "Mapeo del rol legado al rol RBAC")
    public void mapeoDeRoles() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios u JOIN usuario_rol ur ON ur.usuario_id=u.id JOIN roles r ON r.id=ur.rol_id WHERE u.usuario=? AND r.codigo=?";
        Assert.assertEquals(escalar(sql, "ana", "ADMIN"), 1);
        Assert.assertEquals(escalar(sql, "luis", "TECNICO"), 1);
        Assert.assertEquals(escalar(sql, "rosa", "TECNICO"), 1);
    }

    @Test(groups = {"v3"}, description = "Administrador tiene los 11 permisos; técnico no administra usuarios")
    public void permisosPorRol() throws SQLException {
        Assert.assertEquals(permisosDe("ana").size(), 11);
        Set<String> tecnico = permisosDe("luis");
        Assert.assertTrue(tecnico.contains("tickets.actualizar"));
        Assert.assertFalse(tecnico.contains("usuarios.gestionar"), "El técnico no debe gestionar usuarios");
        Assert.assertFalse(tecnico.contains("auditoria.ver"), "El técnico no debe consultar auditoría");
    }

    @Test(groups = {"v3"}, description = "Solicitante: solo permisos propios (rol sin cuentas de demo)")
    public void permisosDelSolicitante() throws SQLException {
        Assert.assertEquals(escalar("SELECT COUNT(*) FROM roles r JOIN rol_permiso rp ON rp.rol_id=r.id WHERE r.codigo='SOLICITANTE'"), 3);
    }

    @Test(groups = {"v3"}, description = "Objetivos SLA por prioridad")
    public void slaConfigurado() throws SQLException {
        Assert.assertEquals(escalar("SELECT horas_objetivo FROM configuracion_sla WHERE prioridad='Alta'"), 4);
        Assert.assertEquals(escalar("SELECT horas_objetivo FROM configuracion_sla WHERE prioridad='Media'"), 12);
        Assert.assertEquals(escalar("SELECT horas_objetivo FROM configuracion_sla WHERE prioridad='Baja'"), 24);
    }

    @Test(groups = {"v3"}, description = "Índices de tickets creados")
    public void indicesDeTickets() throws SQLException {
        Assert.assertEquals(escalar("SELECT COUNT(DISTINCT index_name) FROM information_schema.statistics "
                + "WHERE table_schema=DATABASE() AND table_name='tickets' AND index_name LIKE 'idx_tickets_%'"), 4);
    }

    @Test(groups = {"v3"}, description = "La migración no eliminó usuarios ni tickets")
    public void datosConservados() throws SQLException {
        Assert.assertTrue(escalar("SELECT COUNT(*) FROM usuarios") >= 4);
        Assert.assertTrue(escalar("SELECT COUNT(*) FROM tickets") >= 8);
    }
}
