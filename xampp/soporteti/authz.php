<?php
/**
 * SoporteTI 3.0 - Autorización (RBAC) y auditoría.
 * Se carga desde conexion.php. Requiere la migración 001_fundacion_rbac_auditoria.sql.
 *
 * Diseño:
 *  - tiene_permiso(): falla CERRADO (sin migración o ante error => false).
 *  - auditar(): falla ABIERTO (un error de auditoría nunca debe tumbar el login ni un ticket;
 *    se deja constancia en el log de PHP).
 */

/** Permisos del usuario en sesión, cacheados durante la petición. */
function permisos_de_usuario(mysqli $conexion, int $usuarioId): array {
    static $cache = [];
    if (isset($cache[$usuarioId])) return $cache[$usuarioId];
    $permisos = [];
    try {
        $stmt = $conexion->prepare(
            'SELECT DISTINCT p.codigo
               FROM usuario_rol ur
               INNER JOIN roles r ON r.id = ur.rol_id AND r.activo = 1
               INNER JOIN rol_permiso rp ON rp.rol_id = ur.rol_id
               INNER JOIN permisos p ON p.id = rp.permiso_id
              WHERE ur.usuario_id = ?'
        );
        $stmt->bind_param('i', $usuarioId);
        $stmt->execute();
        foreach ($stmt->get_result()->fetch_all(MYSQLI_NUM) as $fila) $permisos[] = $fila[0];
    } catch (mysqli_sql_exception $ex) {
        error_log('SoporteTI RBAC: ' . $ex->getMessage());
    }
    return $cache[$usuarioId] = $permisos;
}

function tiene_permiso(mysqli $conexion, string $permiso): bool {
    if (empty($_SESSION['id'])) return false;
    return in_array($permiso, permisos_de_usuario($conexion, (int)$_SESSION['id']), true);
}

function requiere_permiso(mysqli $conexion, string $permiso): void {
    if (!tiene_permiso($conexion, $permiso)) {
        auditar($conexion, 'acceso_denegado', 'permiso', $permiso, ['uri' => $_SERVER['REQUEST_URI'] ?? '']);
        http_response_code(403);
        exit('No tiene permisos para realizar esta acción.');
    }
}

/**
 * Asigna al usuario el rol RBAC equivalente a su rol legado (usuarios.rol).
 * Se usa al crear cuentas para que no queden sin permisos.
 */
function sincronizar_rol_rbac(mysqli $conexion, int $usuarioId, string $rolLegado): void {
    $mapa = ['administrador' => 'ADMIN', 'admin' => 'ADMIN', 'técnico' => 'TECNICO', 'tecnico' => 'TECNICO'];
    $codigo = $mapa[mb_strtolower($rolLegado)] ?? 'SOLICITANTE';
    try {
        $stmt = $conexion->prepare('INSERT IGNORE INTO usuario_rol (usuario_id, rol_id) SELECT ?, id FROM roles WHERE codigo = ?');
        $stmt->bind_param('is', $usuarioId, $codigo);
        $stmt->execute();
    } catch (mysqli_sql_exception $ex) {
        error_log('SoporteTI RBAC sync: ' . $ex->getMessage());
    }
}

/**
 * Registra una acción. Nunca incluya contraseñas, tokens ni claves en $detalle.
 * $usuarioId permite indicar al actor cuando aún no hay sesión (p. ej. login fallido: null).
 */
function auditar(mysqli $conexion, string $accion, string $entidad, ?string $entidadId = null, array $detalle = [], ?int $usuarioId = null): void {
    try {
        $actor = $usuarioId ?? (isset($_SESSION['id']) ? (int)$_SESSION['id'] : null);
        $json = json_encode($detalle, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
        if ($json === false) $json = '{}';
        $entidadId = $entidadId === null ? null : mb_substr($entidadId, 0, 80);
        $ip = $_SERVER['REMOTE_ADDR'] ?? null;
        $ua = mb_substr((string)($_SERVER['HTTP_USER_AGENT'] ?? ''), 0, 255);
        $stmt = $conexion->prepare(
            'INSERT INTO auditoria (usuario_id, accion, entidad, entidad_id, detalle, ip, user_agent) VALUES (?, ?, ?, ?, ?, ?, ?)'
        );
        $stmt->bind_param('issssss', $actor, $accion, $entidad, $entidadId, $json, $ip, $ua);
        $stmt->execute();
    } catch (Throwable $ex) {
        error_log('SoporteTI auditoría: ' . $ex->getMessage());
    }
}
