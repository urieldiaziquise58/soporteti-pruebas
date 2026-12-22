<?php
/**
 * SoporteTI 3.0 - Reglas de negocio compartidas (tickets, SLA, indicadores).
 * Se carga desde conexion.php. Las mismas reglas están reflejadas en ReglasTicket.java (JUnit).
 */
const ESTADOS_TICKET = ['Abierto', 'En proceso', 'Cerrado'];
const ROLES_APP = ['ADMIN' => 'Administrador', 'TECNICO' => 'Técnico', 'SOLICITANTE' => 'Solicitante'];

/**
 * Reglas de transición de estado.
 * - No se puede "cambiar" al mismo estado.
 * - Un ticket sin técnico asignado no puede pasar a "En proceso".
 * - Un ticket cerrado solo se puede reabrir (vuelve a "Abierto"), no pasar directo a "En proceso".
 * Devuelve [permitido, mensaje].
 */
function transicion_permitida(string $de, string $a, bool $asignado): array {
    if (!in_array($a, ESTADOS_TICKET, true)) return [false, 'Estado no válido'];
    if ($de === $a) return [false, 'El ticket ya está en ese estado'];
    if ($de === 'Cerrado' && $a !== 'Abierto') return [false, 'Un ticket cerrado solo se puede reabrir'];
    if ($a === 'En proceso' && !$asignado) return [false, 'Asigne un técnico antes de pasar a En proceso'];
    return [true, ''];
}

/** Ejecuta una consulta preparada y devuelve todas las filas asociativas. */
function consulta(mysqli $c, string $sql, string $tipos = '', array $params = []): array {
    $stmt = $c->prepare($sql);
    if ($tipos !== '') $stmt->bind_param($tipos, ...$params);
    $stmt->execute();
    return $stmt->get_result()->fetch_all(MYSQLI_ASSOC);
}

function registrar_historial(mysqli $c, int $ticketId, string $campo, ?string $anterior, ?string $nuevo): void {
    try {
        $actor = isset($_SESSION['id']) ? (int)$_SESSION['id'] : null;
        $stmt = $c->prepare('INSERT INTO historial_ticket (ticket_id, usuario_id, campo, valor_anterior, valor_nuevo) VALUES (?, ?, ?, ?, ?)');
        $stmt->bind_param('iisss', $ticketId, $actor, $campo, $anterior, $nuevo);
        $stmt->execute();
    } catch (Throwable $ex) {
        error_log('SoporteTI historial: ' . $ex->getMessage());
    }
}

/** Cambia el estado, guarda la fecha de cierre y deja constancia en el historial. */
function cambiar_estado_ticket(mysqli $c, int $ticketId, string $anterior, string $nuevo): void {
    $stmt = $c->prepare('UPDATE tickets SET estado = ?, actualizado = NOW(), cerrado_en = IF(? = \'Cerrado\', NOW(), NULL) WHERE id = ?');
    $stmt->bind_param('ssi', $nuevo, $nuevo, $ticketId);
    $stmt->execute();
    registrar_historial($c, $ticketId, 'estado', $anterior, $nuevo);
}

/** Fecha válida AAAA-MM-DD o null. */
function fecha_o_null($v): ?string {
    $v = is_string($v) ? trim($v) : '';
    return preg_match('/^\d{4}-\d{2}-\d{2}$/', $v) && strtotime($v) !== false ? $v : null;
}

/**
 * Indicadores del dashboard. Un ticket está VENCIDO si no está cerrado y las horas transcurridas
 * desde su creación superan el objetivo SLA de su prioridad (tabla configuracion_sla).
 */
function indicadores(mysqli $c, ?string $desde = null, ?string $hasta = null): array {
    $where = '1=1'; $tipos = ''; $p = [];
    if ($desde) { $where .= ' AND t.creado >= ?'; $tipos .= 's'; $p[] = $desde; }
    if ($hasta) { $where .= ' AND t.creado < DATE_ADD(?, INTERVAL 1 DAY)'; $tipos .= 's'; $p[] = $hasta; }
    $base = "FROM tickets t LEFT JOIN configuracion_sla s ON s.prioridad = t.prioridad AND s.activo = 1 WHERE $where";
    $vencido = "(t.estado <> 'Cerrado' AND s.horas_objetivo IS NOT NULL AND TIMESTAMPDIFF(HOUR, t.creado, NOW()) > s.horas_objetivo)";

    $r = consulta($c, "SELECT COUNT(*) total,
            COALESCE(SUM(t.estado='Abierto'),0) abiertos,
            COALESCE(SUM(t.estado='En proceso'),0) en_proceso,
            COALESCE(SUM(t.estado='Cerrado'),0) cerrados,
            COALESCE(SUM($vencido),0) vencidos,
            COALESCE(SUM(t.estado<>'Cerrado' AND t.asignado_a IS NULL),0) sin_asignar,
            ROUND(AVG(CASE WHEN t.estado='Cerrado' AND t.cerrado_en IS NOT NULL THEN TIMESTAMPDIFF(HOUR, t.creado, t.cerrado_en) END),1) resolucion_horas,
            SUM(t.estado='Cerrado' AND t.cerrado_en IS NOT NULL AND s.horas_objetivo IS NOT NULL AND TIMESTAMPDIFF(HOUR, t.creado, t.cerrado_en) <= s.horas_objetivo) cerrados_en_plazo,
            SUM(t.estado='Cerrado' AND t.cerrado_en IS NOT NULL) cerrados_con_fecha
        $base", $tipos, $p)[0];
    $ind = [
        'total' => (int)$r['total'], 'abiertos' => (int)$r['abiertos'], 'en_proceso' => (int)$r['en_proceso'],
        'cerrados' => (int)$r['cerrados'], 'vencidos' => (int)$r['vencidos'], 'sin_asignar' => (int)$r['sin_asignar'],
        'resolucion_horas' => $r['resolucion_horas'] === null ? null : (float)$r['resolucion_horas'],
        'cumplimiento_sla' => (int)$r['cerrados_con_fecha'] > 0 ? (int)round(100 * $r['cerrados_en_plazo'] / $r['cerrados_con_fecha']) : null,
    ];
    $ind['por_prioridad'] = consulta($c, "SELECT t.prioridad, COUNT(*) total, SUM($vencido) vencidos $base GROUP BY t.prioridad
        ORDER BY FIELD(t.prioridad,'Alta','Media','Baja')", $tipos, $p);
    $ind['por_categoria'] = consulta($c, "SELECT t.categoria, COUNT(*) total $base GROUP BY t.categoria ORDER BY total DESC, t.categoria", $tipos, $p);
    $ind['por_tecnico'] = consulta($c, "SELECT u.nombre, SUM(t.estado<>'Cerrado') activos, SUM(t.estado='Cerrado') cerrados
        FROM tickets t JOIN usuarios u ON u.id = t.asignado_a
        LEFT JOIN configuracion_sla s ON s.prioridad = t.prioridad AND s.activo = 1 WHERE $where GROUP BY u.id, u.nombre ORDER BY u.nombre", $tipos, $p);
    $ind['lista_vencidos'] = consulta($c, "SELECT t.codigo, t.titulo, t.prioridad, TIMESTAMPDIFF(HOUR, t.creado, NOW()) horas, s.horas_objetivo objetivo
        $base AND $vencido ORDER BY horas DESC", $tipos, $p);
    return $ind;
}
