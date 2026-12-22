<?php
require 'conexion.php';
requiere_usuario();

$codigo = (string)($_GET['codigo'] ?? '');
$sql = 'SELECT t.id, t.codigo, t.titulo, t.descripcion, t.categoria, t.prioridad, t.estado, t.urgente, t.creado, t.usuario_id, t.asignado_a,
               c.nombre AS creador, a.nombre AS asignado
          FROM tickets t JOIN usuarios c ON c.id = t.usuario_id LEFT JOIN usuarios a ON a.id = t.asignado_a
         WHERE t.codigo = ?';
$t = consulta($conexion, $sql, 's', [$codigo])[0] ?? null;
if (!$t) { http_response_code(404); exit('Ticket no encontrado.'); }

// RBAC: ver todos, o solo los propios
$esPropio = (int)$t['usuario_id'] === (int)$_SESSION['id'];
if (!tiene_permiso($conexion, 'tickets.ver_todos') && !($esPropio && tiene_permiso($conexion, 'tickets.ver_propios'))) {
    auditar($conexion, 'acceso_denegado', 'ticket', $codigo);
    http_response_code(403);
    exit('No tiene permisos para ver este ticket.');
}
$puedeActualizar = tiene_permiso($conexion, 'tickets.actualizar');
$puedeAsignar = tiene_permiso($conexion, 'tickets.asignar');
$puedeComentar = tiene_permiso($conexion, 'tickets.comentar');
$ticketId = (int)$t['id'];

function volver_al_ticket(string $codigo, string $ok = '', string $error = ''): void {
    if ($ok !== '') $_SESSION['mensaje'] = $ok;
    if ($error !== '') $_SESSION['error_ticket'] = $error;
    header('Location: ticket.php?codigo=' . urlencode($codigo));
    exit;
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!validar_csrf()) { http_response_code(403); exit('Solicitud no válida. Recargue la página.'); }
    $accion = (string)($_POST['accion'] ?? '');

    if ($accion === 'asignar') {
        requiere_permiso($conexion, 'tickets.asignar');
        $destino = (int)($_POST['asignado'] ?? 0);
        $nuevoNombre = null;
        if ($destino > 0) {
            $u = consulta($conexion, "SELECT u.nombre, u.usuario FROM usuarios u JOIN usuario_rol ur ON ur.usuario_id = u.id JOIN roles r ON r.id = ur.rol_id
                                       WHERE u.id = ? AND u.bloqueado = 0 AND r.codigo IN ('ADMIN','TECNICO') LIMIT 1", 'i', [$destino])[0] ?? null;
            if (!$u) volver_al_ticket($codigo, '', 'El responsable elegido no es válido');
            $nuevoNombre = $u['usuario'];
        }
        $anterior = $t['asignado_a'] ? (consulta($conexion, 'SELECT usuario FROM usuarios WHERE id = ?', 'i', [(int)$t['asignado_a']])[0]['usuario'] ?? null) : null;
        if ($destino === (int)$t['asignado_a']) volver_al_ticket($codigo, '', 'El ticket ya tiene ese responsable');
        $nuevo = $destino > 0 ? $destino : null;
        $stmt = $conexion->prepare('UPDATE tickets SET asignado_a = ?, actualizado = NOW() WHERE id = ?');
        $stmt->bind_param('ii', $nuevo, $ticketId);
        $stmt->execute();
        registrar_historial($conexion, $ticketId, 'asignado_a', $anterior, $nuevoNombre);
        auditar($conexion, 'ticket_asignado', 'ticket', $codigo, ['a' => $nuevoNombre]);
        volver_al_ticket($codigo, $nuevoNombre ? 'Ticket asignado a ' . $nuevoNombre : 'Ticket sin responsable');
    }

    if ($accion === 'estado') {
        requiere_permiso($conexion, 'tickets.actualizar');
        $nuevo = (string)($_POST['nuevoEstado'] ?? '');
        [$ok, $motivo] = transicion_permitida($t['estado'], $nuevo, $t['asignado_a'] !== null);
        if (!$ok) volver_al_ticket($codigo, '', $motivo);
        cambiar_estado_ticket($conexion, $ticketId, $t['estado'], $nuevo);
        auditar($conexion, 'ticket_estado', 'ticket', $codigo, ['de' => $t['estado'], 'a' => $nuevo]);
        volver_al_ticket($codigo, 'Estado cambiado a ' . $nuevo);
    }

    if ($accion === 'comentar') {
        requiere_permiso($conexion, 'tickets.comentar');
        $texto = trim((string)($_POST['comentario'] ?? ''));
        if ($texto === '') volver_al_ticket($codigo, '', 'Escriba un comentario');
        if (mb_strlen($texto) > 1000) volver_al_ticket($codigo, '', 'El comentario no puede superar 1000 caracteres');
        $interno = ($puedeActualizar && isset($_POST['interno'])) ? 1 : 0;   // el solicitante nunca crea internos
        $uid = (int)$_SESSION['id'];
        $stmt = $conexion->prepare('INSERT INTO comentarios (ticket_id, usuario_id, texto, interno) VALUES (?, ?, ?, ?)');
        $stmt->bind_param('iisi', $ticketId, $uid, $texto, $interno);
        $stmt->execute();
        auditar($conexion, 'comentario_agregado', 'ticket', $codigo, ['interno' => (bool)$interno]);
        volver_al_ticket($codigo, 'Comentario agregado');
    }
    volver_al_ticket($codigo, '', 'Acción no válida');
}

$mensaje = $_SESSION['mensaje'] ?? ''; $error = $_SESSION['error_ticket'] ?? '';
unset($_SESSION['mensaje'], $_SESSION['error_ticket']);

// El solicitante no ve los comentarios internos
$filtroInterno = $puedeActualizar ? '' : ' AND c.interno = 0';
$comentarios = consulta($conexion, "SELECT c.texto, c.interno, c.creado, u.nombre FROM comentarios c JOIN usuarios u ON u.id = c.usuario_id
                                     WHERE c.ticket_id = ?$filtroInterno ORDER BY c.id", 'i', [$ticketId]);
$historial = consulta($conexion, "SELECT h.campo, h.valor_anterior, h.valor_nuevo, h.creado, COALESCE(u.nombre, '—') AS nombre
                                    FROM historial_ticket h LEFT JOIN usuarios u ON u.id = h.usuario_id WHERE h.ticket_id = ? ORDER BY h.id", 'i', [$ticketId]);
$tecnicos = $puedeAsignar ? consulta($conexion, "SELECT DISTINCT u.id, u.nombre FROM usuarios u JOIN usuario_rol ur ON ur.usuario_id = u.id
                                                 JOIN roles r ON r.id = ur.rol_id WHERE u.bloqueado = 0 AND r.codigo IN ('ADMIN','TECNICO') ORDER BY u.nombre") : [];
$vencido = false; $objetivo = consulta($conexion, 'SELECT horas_objetivo FROM configuracion_sla WHERE prioridad = ? AND activo = 1', 's', [$t['prioridad']])[0]['horas_objetivo'] ?? null;
$horas = (int)consulta($conexion, 'SELECT TIMESTAMPDIFF(HOUR, creado, NOW()) h FROM tickets WHERE id = ?', 'i', [$ticketId])[0]['h'];
if ($objetivo !== null && $t['estado'] !== 'Cerrado' && $horas > (int)$objetivo) $vencido = true;
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Ticket <?= e($t['codigo']) ?> - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header>
    <h1>SoporteTI · Ticket <?= e($t['codigo']) ?></h1>
    <div class="usuario"><span id="bienvenida">Bienvenido(a), <?= e($_SESSION['nombre']) ?></span>
        <a href="salir.php"><button id="btnSalir" class="gris" type="button">Cerrar sesión</button></a></div>
</header>
<?php include 'menu.php'; ?>
<main>
    <?php if ($mensaje): ?><div id="mensaje" class="ok"><?= e($mensaje) ?></div><?php endif; ?>
    <p id="error" class="error"><?= e($error) ?></p>

    <div class="tarjeta">
        <h2 id="tkTitulo" style="margin-top:0"><?= e($t['titulo']) ?></h2>
        <p id="tkDescripcion"><?= nl2br(e($t['descripcion'] ?? '')) ?></p>
        <table>
            <tr><th>Código</th><td id="tkCodigo"><?= e($t['codigo']) ?></td><th>Estado</th><td id="tkEstado" class="<?= e(str_replace(' ', '-', $t['estado'])) ?>"><?= e($t['estado']) ?></td></tr>
            <tr><th>Prioridad</th><td id="tkPrioridad"><?= e($t['prioridad']) ?><?= $t['urgente'] ? ' · URGENTE' : '' ?></td><th>Categoría</th><td id="tkCategoria"><?= e($t['categoria']) ?></td></tr>
            <tr><th>Creado por</th><td id="tkCreador"><?= e($t['creador']) ?></td><th>Responsable</th><td id="tkAsignado"><?= e($t['asignado'] ?? 'Sin asignar') ?></td></tr>
            <tr><th>Creado</th><td><?= e($t['creado']) ?> (<?= $horas ?> h)</td><th>SLA</th>
                <td id="tkSla" class="<?= $vencido ? 'Vencido' : '' ?>"><?= $objetivo === null ? '—' : ($vencido ? 'Vencido (objetivo ' . (int)$objetivo . ' h)' : 'En plazo (objetivo ' . (int)$objetivo . ' h)') ?></td></tr>
        </table>
    </div>

    <?php if ($puedeAsignar || $puedeActualizar): ?>
    <div class="tarjeta dos-columnas">
        <?php if ($puedeAsignar): ?>
        <form method="post" id="formAsignar">
            <?= csrf_field() ?><input type="hidden" name="accion" value="asignar">
            <label for="asignado">Responsable</label>
            <select id="asignado" name="asignado">
                <option value="0">Sin asignar</option>
                <?php foreach ($tecnicos as $u): ?>
                    <option value="<?= (int)$u['id'] ?>" <?= (int)$t['asignado_a'] === (int)$u['id'] ? 'selected' : '' ?>><?= e($u['nombre']) ?></option>
                <?php endforeach; ?>
            </select>
            <p><button id="btnAsignar" type="submit">Asignar</button></p>
        </form>
        <?php endif; ?>
        <?php if ($puedeActualizar): ?>
        <form method="post" id="formEstado">
            <?= csrf_field() ?><input type="hidden" name="accion" value="estado">
            <label for="nuevoEstado">Cambiar estado</label>
            <select id="nuevoEstado" name="nuevoEstado">
                <?php foreach (ESTADOS_TICKET as $est): ?>
                    <option <?= $est === $t['estado'] ? 'selected' : '' ?>><?= e($est) ?></option>
                <?php endforeach; ?>
            </select>
            <p><button id="btnEstado" class="verde" type="submit">Cambiar estado</button></p>
        </form>
        <?php endif; ?>
    </div>
    <?php endif; ?>

    <div class="tarjeta">
        <h2 style="margin-top:0">Comentarios (<span id="totalComentarios"><?= count($comentarios) ?></span>)</h2>
        <ul id="listaComentarios">
        <?php foreach ($comentarios as $c): ?>
            <li class="comentario<?= $c['interno'] ? ' interno' : '' ?>">
                <small><?= e($c['nombre']) ?> · <?= e($c['creado']) ?> <?= $c['interno'] ? '<span class="etiqueta-interna">[INTERNO]</span>' : '' ?></small><br>
                <span class="texto"><?= e($c['texto']) ?></span>
            </li>
        <?php endforeach; ?>
        <?php if (!$comentarios): ?><li id="sinComentarios" class="estado" style="list-style:none">Aún no hay comentarios.</li><?php endif; ?>
        </ul>
        <?php if ($puedeComentar): ?>
        <form method="post" id="formComentar">
            <?= csrf_field() ?><input type="hidden" name="accion" value="comentar">
            <label for="comentario">Nuevo comentario</label>
            <textarea id="comentario" name="comentario" maxlength="1000"></textarea>
            <?php if ($puedeActualizar): ?>
                <p class="fila"><input type="checkbox" id="interno" name="interno"><label for="interno" class="inline">Comentario interno (no lo ve el solicitante)</label></p>
            <?php endif; ?>
            <p><button id="btnComentar" type="submit">Agregar comentario</button></p>
        </form>
        <?php endif; ?>
    </div>

    <div class="tarjeta">
        <h2 style="margin-top:0">Historial</h2>
        <table id="tablaHistorial">
            <thead><tr><th>Fecha</th><th>Usuario</th><th>Campo</th><th>Antes</th><th>Después</th></tr></thead>
            <tbody>
            <?php foreach ($historial as $h): ?>
                <tr><td><?= e($h['creado']) ?></td><td><?= e($h['nombre']) ?></td><td><?= e($h['campo']) ?></td>
                    <td><?= e($h['valor_anterior'] ?? '—') ?></td><td><?= e($h['valor_nuevo'] ?? '—') ?></td></tr>
            <?php endforeach; ?>
            </tbody>
        </table>
    </div>
    <p><button id="btnVolver" class="gris" type="button" onclick="location.href='panel.php'">Volver al panel</button></p>
</main>
</body>
</html>
