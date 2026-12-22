<?php
require 'conexion.php';
requiere_usuario();

// RBAC: quien no tiene tickets.ver_todos solo ve sus propios tickets
$verTodos = tiene_permiso($conexion, 'tickets.ver_todos');
$puedeActualizar = tiene_permiso($conexion, 'tickets.actualizar');
$yo = (int)$_SESSION['id'];

// Cerrar un ticket (lo envía el formulario de cada fila, después de confirmar)
if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['cerrar'])) {
    if (!validar_csrf()) { http_response_code(403); exit('Solicitud no válida. Recargue la página.'); }
    requiere_permiso($conexion, 'tickets.actualizar');
    $codigo = (string)$_POST['cerrar'];
    $fila = consulta($conexion, 'SELECT id, estado FROM tickets WHERE codigo = ?', 's', [$codigo])[0] ?? null;
    if ($fila && $fila['estado'] !== 'Cerrado') {
        cambiar_estado_ticket($conexion, (int)$fila['id'], $fila['estado'], 'Cerrado');
        $_SESSION['mensaje'] = 'Ticket ' . $codigo . ' cerrado';
        auditar($conexion, 'ticket_cerrado', 'ticket', $codigo);
    }
    header('Location: panel.php');
    exit;
}
$mensaje = $_SESSION['mensaje'] ?? '';
unset($_SESSION['mensaje']);

// Buscar y filtrar
$buscar = trim($_GET['buscar'] ?? '');
$estado = $_GET['estado'] ?? 'Todos';
$donde = 'titulo LIKE ?';
$tipos = 's';
$params = ['%' . $buscar . '%'];
if ($estado !== 'Todos' && $estado !== '') { $donde .= ' AND estado = ?'; $tipos .= 's'; $params[] = $estado; }
if (!$verTodos) { $donde .= ' AND usuario_id = ?'; $tipos .= 'i'; $params[] = $yo; }
$sql = $conexion->prepare("SELECT codigo, titulo, prioridad, estado FROM tickets WHERE $donde ORDER BY id");
$sql->bind_param($tipos, ...$params);
$sql->execute();
$tickets = $sql->get_result()->fetch_all(MYSQLI_ASSOC);
$n = count($tickets);
if (isset($_GET['buscar']) || isset($_GET['estado'])) {
    $resultado = $n === 1 ? '1 ticket encontrado' : $n . ' tickets encontrados';
} else {
    $resultado = $n . ' tickets en el sistema';
}
$esAdmin = $_SESSION['rol'] === 'Administrador';
if ($esAdmin) {
    $totalUsuarios = $conexion->query('SELECT COUNT(*) FROM usuarios')->fetch_row()[0];
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Panel - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header>
    <h1>SoporteTI · Panel</h1>
    <div class="usuario">
        <span id="bienvenida">Bienvenido(a), <?= e($_SESSION['nombre']) ?></span>
        <span id="rol">Rol: <?= e($_SESSION['rol']) ?></span>
        <a href="salir.php"><button id="btnSalir" class="gris" type="button">Cerrar sesión</button></a>
    </div>
</header>
<?php include 'menu.php'; ?>
<main>
    <div class="tarjeta">
        <h2 style="margin-top:0">Resumen</h2>
        <p id="cargando" class="estado">Cargando resumen...</p>
        <p id="resumen" class="estado" style="display:none"></p>
    </div>

    <div class="tarjeta">
        <h2 style="margin-top:0">Tickets</h2>
        <form class="fila" id="filaBusqueda" method="get">
            <input type="text" id="buscar" name="buscar" placeholder="Buscar por título" value="<?= e($buscar) ?>">
            <select id="filtroEstado" name="estado" style="width:180px">
                <?php foreach (['Todos', 'Abierto', 'En proceso', 'Cerrado'] as $op): ?>
                    <option <?= $estado === $op ? 'selected' : '' ?>><?= $op ?></option>
                <?php endforeach; ?>
            </select>
            <button id="btnBuscar" type="submit">Buscar</button>
        </form>
        <p id="resultado" class="estado"><?= e($resultado) ?></p>
        <table id="tablaTickets">
            <thead><tr><th>ID</th><th>Título</th><th>Prioridad</th><th>Estado</th><th>Acción</th></tr></thead>
            <tbody>
            <?php foreach ($tickets as $t): ?>
                <tr id="fila-<?= e($t['codigo']) ?>">
                    <td><a id="ver-<?= e($t['codigo']) ?>" href="ticket.php?codigo=<?= e($t['codigo']) ?>"><?= e($t['codigo']) ?></a></td>
                    <td><?= e($t['titulo']) ?></td>
                    <td><?= e($t['prioridad']) ?></td>
                    <td id="estado-<?= e($t['codigo']) ?>" class="<?= e(str_replace(' ', '-', $t['estado'])) ?>"><?= e($t['estado']) ?></td>
                    <td>
                        <?php if ($puedeActualizar): ?>
                        <form method="post" style="margin:0" onsubmit="return confirm('¿Cerrar el ticket <?= e($t['codigo']) ?>?')">
                            <?= csrf_field() ?>
                            <input type="hidden" name="cerrar" value="<?= e($t['codigo']) ?>">
                            <button id="btnCerrar-<?= e($t['codigo']) ?>" class="rojo" type="submit" <?= $t['estado'] === 'Cerrado' ? 'disabled' : '' ?>>Cerrar</button>
                        </form>
                        <?php endif; ?>
                    </td>
                </tr>
            <?php endforeach; ?>
            </tbody>
        </table>
        <?php if ($mensaje): ?><div id="mensaje" class="ok"><?= e($mensaje) ?></div><?php endif; ?>
        <p class="fila" style="margin-top:16px">
            <button id="btnNuevo" class="verde" type="button" onclick="location.href='nuevo.php'">Nuevo ticket</button>
            <button id="btnReporte" type="button">Generar reporte</button>
            <button id="btnOculto" type="button" style="display:none">Oculto</button>
        </p>
        <div id="zonaReporte"></div>
    </div>

    <?php if ($esAdmin): ?>
    <div class="tarjeta" id="seccionAdmin">
        <h2 style="margin-top:0">Administración</h2>
        <p id="totalUsuarios">Usuarios registrados: <?= (int)$totalUsuarios ?></p>
    </div>
    <?php endif; ?>
</main>
<script>
    // El resumen viene de la API y tarda 1.5 s en llegar (para practicar esperas)
    fetch('api/resumen.php')
        .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); })
        .then(function (d) {
            document.getElementById('cargando').style.display = 'none';
            var r = document.getElementById('resumen');
            r.textContent = d.texto;
            r.style.display = '';
        })
        .catch(function () { document.getElementById('cargando').textContent = 'No se pudo cargar el resumen'; });

    // El reporte tarda 2 s: el elemento #reporte se CREA recién cuando termina
    document.getElementById('btnReporte').addEventListener('click', function () {
        var boton = this;
        boton.disabled = true;
        boton.textContent = 'Generando...';
        document.getElementById('zonaReporte').innerHTML = '';
        fetch('api/reporte.php')
            .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); })
            .then(function (d) {
                var div = document.createElement('div');
                div.id = 'reporte';
                div.className = 'ok';
                div.textContent = d.mensaje;
                document.getElementById('zonaReporte').appendChild(div);
                boton.disabled = false;
                boton.textContent = 'Generar reporte';
            })
            .catch(function () {
                var div = document.createElement('div'); div.className = 'error';
                div.textContent = 'No se pudo generar el reporte. Verifique su sesión e inténtelo nuevamente.';
                document.getElementById('zonaReporte').appendChild(div);
                boton.disabled = false; boton.textContent = 'Generar reporte';
            });
    });
</script>
</body>
</html>
