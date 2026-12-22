package basedatos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Todas las consultas que usan las pruebas, en un solo lugar
// (es la misma idea de POM, pero para la base de datos).
// Siempre PreparedStatement con ? y try ( ... ): evita la inyección SQL y cierra las conexiones.
public class ConsultasBD {

    // ---------- CONSULTAS (SELECT): leer para verificar ----------

    public static int contarTickets() throws SQLException {
        return entero("SELECT COUNT(*) FROM tickets");
    }

    public static int contarPorEstado(String estado) throws SQLException {
        return entero("SELECT COUNT(*) FROM tickets WHERE estado = ?", estado);
    }

    public static int contarTicketsConTitulo(String texto) throws SQLException {
        return entero("SELECT COUNT(*) FROM tickets WHERE titulo LIKE ?", "%" + texto + "%");
    }

    public static int contarUsuarios() throws SQLException {
        return entero("SELECT COUNT(*) FROM usuarios");
    }

    // Devuelve el nombre del usuario, o null si no existe
    public static String nombreDeUsuario(String usuario) throws SQLException {
        return texto("SELECT nombre FROM usuarios WHERE usuario = ?", usuario);
    }

    public static String rolDeUsuario(String usuario) throws SQLException {
        return texto("SELECT rol FROM usuarios WHERE usuario = ?", usuario);
    }

    public static String estadoDeTicket(String codigo) throws SQLException {
        return texto("SELECT estado FROM tickets WHERE codigo = ?", codigo);
    }

    // Datos de un ticket en una sola línea: "Mouse no responde | Media | Abierto | ana"
    public static String datosDelTicket(String codigo) throws SQLException {
        String sql = "SELECT t.titulo, t.prioridad, t.estado, u.usuario FROM tickets t "
                + "JOIN usuarios u ON u.id = t.usuario_id WHERE t.codigo = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getString("titulo") + " | " + rs.getString("prioridad") + " | "
                        + rs.getString("estado") + " | " + rs.getString("usuario");
            }
        }
    }

    // Filas {usuario, clave, nombre, rol} para un DataProvider
    public static Object[][] usuarios(boolean bloqueados) throws SQLException {
        String sql = "SELECT usuario, nombre, rol FROM usuarios WHERE bloqueado = ? ORDER BY id";
        List<Object[]> filas = new ArrayList<>();
        java.util.Map<String, String> clavesDePrueba = java.util.Map.of(
                "ana", "1234", "luis", "abcd", "rosa", "r2026", "pedro", "0000");
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, bloqueados);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String usuario = rs.getString("usuario");
                    filas.add(new Object[] {usuario, clavesDePrueba.getOrDefault(usuario, ""),
                            rs.getString("nombre"), rs.getString("rol")});
                }
            }
        }
        return filas.toArray(new Object[0][]);
    }

    // Filas {usuario, clave, mensaje esperado} de la tabla casos_login
    public static Object[][] casosLoginInvalidos() throws SQLException {
        String sql = "SELECT usuario, clave, mensaje_esperado FROM casos_login ORDER BY id";
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[] {rs.getString(1), rs.getString(2), rs.getString(3)});
            }
        }
        return filas.toArray(new Object[0][]);
    }

    // ---------- CAMBIOS (INSERT, UPDATE, DELETE): preparar y limpiar ----------

    public static void borrarTicketsConTitulo(String titulo) throws SQLException {
        ejecutar("DELETE FROM tickets WHERE titulo = ?", titulo);
    }

    public static void borrarUsuario(String usuario) throws SQLException {
        ejecutar("DELETE FROM usuarios WHERE usuario = ?", usuario);
    }

    public static void insertarUsuario(String usuario, String clave, String nombre) throws SQLException {
        ejecutar("INSERT INTO usuarios (usuario, clave, nombre) VALUES (?, ?, ?)", usuario, clave, nombre);
    }

    public static void reabrirTicket(String codigo) throws SQLException {
        ejecutar("UPDATE tickets SET estado = 'Abierto' WHERE codigo = ?", codigo);
    }

    // AISLAMIENTO: deja la base de datos como al inicio (los 8 tickets y los 4 usuarios del script).
    // Se llama después de CADA prueba para que ninguna dependa de la anterior.
    public static void restaurarDatosIniciales() throws SQLException {
        ejecutar("DELETE FROM tickets WHERE codigo NOT IN ('TK-001','TK-002','TK-003','TK-004','TK-005','TK-006','TK-007','TK-008')");
        ejecutar("DELETE FROM comentarios");
        ejecutar("DELETE FROM historial_ticket");
        ejecutar("UPDATE tickets SET estado = 'Abierto'    WHERE codigo IN ('TK-001','TK-004','TK-005','TK-008')");
        ejecutar("UPDATE tickets SET estado = 'En proceso' WHERE codigo IN ('TK-002','TK-006')");
        ejecutar("UPDATE tickets SET estado = 'Cerrado'    WHERE codigo IN ('TK-003','TK-007')");
        ejecutar("DELETE FROM usuarios WHERE usuario NOT IN ('ana','luis','rosa','pedro')");
        ejecutar("UPDATE usuarios SET bloqueado = IF(usuario = 'pedro', 1, 0), rol = IF(usuario = 'ana', 'Administrador', 'Técnico')");
        ejecutar("DELETE FROM usuario_rol");
        ejecutar("INSERT INTO usuario_rol (usuario_id, rol_id) SELECT u.id, r.id FROM usuarios u "
                + "JOIN roles r ON r.codigo = IF(u.usuario = 'ana', 'ADMIN', 'TECNICO')");
        ejecutar("UPDATE tickets SET asignado_a = NULL, actualizado = NULL, cerrado_en = NULL, creado = NOW()");
        ejecutar("UPDATE tickets SET asignado_a = (SELECT id FROM usuarios WHERE usuario = 'luis') WHERE codigo IN ('TK-001','TK-002','TK-006')");
        ejecutar("UPDATE tickets SET asignado_a = (SELECT id FROM usuarios WHERE usuario = 'rosa') WHERE codigo IN ('TK-003','TK-004','TK-007')");
        ejecutar("UPDATE tickets SET creado = NOW() - INTERVAL 48 HOUR WHERE codigo IN ('TK-001','TK-002')");
        ejecutar("UPDATE tickets SET creado = NOW() - INTERVAL 10 HOUR, cerrado_en = NOW() WHERE codigo = 'TK-003'");
        ejecutar("UPDATE tickets SET creado = NOW() - INTERVAL 6 HOUR, cerrado_en = NOW() WHERE codigo = 'TK-007'");
    }

    // ---------- SoporteTI 3.0 ----------

    public static void insertarUsuarioConRol(String usuario, String clave, String nombre, String codigoRol) throws SQLException {
        ejecutar("INSERT INTO usuarios (usuario, clave, nombre, rol) SELECT ?, ?, ?, nombre FROM roles WHERE codigo = ?",
                usuario, clave, nombre, codigoRol);
        ejecutar("INSERT INTO usuario_rol (usuario_id, rol_id) SELECT u.id, r.id FROM usuarios u JOIN roles r ON r.codigo = ? "
                + "WHERE u.usuario = ?", codigoRol, usuario);
    }

    public static void insertarTicket(String codigo, String titulo, String prioridad, String usuario) throws SQLException {
        ejecutar("INSERT INTO tickets (codigo, titulo, prioridad, usuario_id) SELECT ?, ?, ?, id FROM usuarios WHERE usuario = ?",
                codigo, titulo, prioridad, usuario);
    }

    public static void insertarComentario(String codigo, String usuario, String texto, boolean interno) throws SQLException {
        ejecutar("INSERT INTO comentarios (ticket_id, usuario_id, texto, interno) SELECT t.id, u.id, ?, ? "
                + "FROM tickets t JOIN usuarios u ON u.usuario = ? WHERE t.codigo = ?", texto, interno, usuario, codigo);
    }

    public static String rolRbacDe(String usuario) throws SQLException {
        return texto("SELECT r.codigo FROM usuarios u JOIN usuario_rol ur ON ur.usuario_id = u.id "
                + "JOIN roles r ON r.id = ur.rol_id WHERE u.usuario = ?", usuario);
    }

    public static int contarPermisosDe(String usuario) throws SQLException {
        return entero("SELECT COUNT(DISTINCT rp.permiso_id) FROM usuarios u JOIN usuario_rol ur ON ur.usuario_id = u.id "
                + "JOIN rol_permiso rp ON rp.rol_id = ur.rol_id WHERE u.usuario = ?", usuario);
    }

    public static boolean estaBloqueado(String usuario) throws SQLException {
        return entero("SELECT bloqueado FROM usuarios WHERE usuario = ?", usuario) == 1;
    }

    public static int contarTicketsDe(String usuario) throws SQLException {
        return entero("SELECT COUNT(*) FROM tickets t JOIN usuarios u ON u.id = t.usuario_id WHERE u.usuario = ?", usuario);
    }

    public static String asignadoDe(String codigo) throws SQLException {
        return texto("SELECT u.usuario FROM tickets t JOIN usuarios u ON u.id = t.asignado_a WHERE t.codigo = ?", codigo);
    }

    public static int contarHistorial(String codigo) throws SQLException {
        return entero("SELECT COUNT(*) FROM historial_ticket h JOIN tickets t ON t.id = h.ticket_id WHERE t.codigo = ?", codigo);
    }

    public static int contarComentarios(String codigo) throws SQLException {
        return entero("SELECT COUNT(*) FROM comentarios c JOIN tickets t ON t.id = c.ticket_id WHERE t.codigo = ?", codigo);
    }

    public static int contarComentariosInternos(String codigo) throws SQLException {
        return entero("SELECT COUNT(*) FROM comentarios c JOIN tickets t ON t.id = c.ticket_id WHERE t.codigo = ? AND c.interno = 1", codigo);
    }

    public static int contarSinAsignar() throws SQLException {
        return entero("SELECT COUNT(*) FROM tickets WHERE estado <> 'Cerrado' AND asignado_a IS NULL");
    }

    public static int contarVencidos() throws SQLException {
        return entero("SELECT COUNT(*) FROM tickets t JOIN configuracion_sla s ON s.prioridad = t.prioridad AND s.activo = 1 "
                + "WHERE t.estado <> 'Cerrado' AND TIMESTAMPDIFF(HOUR, t.creado, NOW()) > s.horas_objetivo");
    }

    public static int contarAuditoria(String accion) throws SQLException {
        return entero("SELECT COUNT(*) FROM auditoria WHERE accion = ?", accion);
    }

    public static int contarFilasAuditoriaQueContienen(String texto) throws SQLException {
        String patron = "%" + texto + "%";
        return entero("SELECT COUNT(*) FROM auditoria WHERE detalle LIKE ? OR entidad_id LIKE ?", patron, patron);
    }

    // ---------- Auxiliares ----------

    private static int entero(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = preparar(con, sql, valores);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static String texto(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = preparar(con, sql, valores);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    // Ejecuta un INSERT, UPDATE o DELETE con sus valores en orden
    private static void ejecutar(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = preparar(con, sql, valores)) {
            ps.executeUpdate();
        }
    }

    private static PreparedStatement preparar(Connection con, String sql, Object... valores) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
        return ps;
    }
}
