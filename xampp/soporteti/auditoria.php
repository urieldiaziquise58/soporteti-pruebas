<?php
require 'conexion.php';
requiere_usuario();
requiere_permiso($conexion, 'auditoria.ver');

$acciones = array_column(consulta($conexion, 'SELECT DISTINCT accion FROM auditoria ORDER BY accion'), 'accion');
$accion = (string)($_GET['accion'] ?? 'Todas');
if ($accion !== 'Todas' && !in_array($accion, $acciones, true)) $accion = 'Todas';
$sql = 'SELECT a.creado, COALESCE(u.usuario, \'—\') AS usuario, a.accion, a.entidad, a.entidad_id, a.ip
          FROM auditoria a LEFT JOIN usuarios u ON u.id = a.usuario_id';
$eventos = $accion === 'Todas'
    ? consulta($conexion, $sql . ' ORDER BY a.id DESC LIMIT 100')
    : consulta($conexion, $sql . ' WHERE a.accion = ? ORDER BY a.id DESC LIMIT 100', 's', [$accion]);
$n = count($eventos);
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Auditoría - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header>
    <h1>SoporteTI · Auditoría</h1>
    <div class="usuario"><span id="bienvenida">Bienvenido(a), <?= e($_SESSION['nombre']) ?></span>
        <a href="salir.php"><button id="btnSalir" class="gris" type="button">Cerrar sesión</button></a></div>
</header>
<?php include 'menu.php'; ?>
<main>
    <div class="tarjeta">
        <form class="fila" method="get">
            <label for="filtroAccion" class="inline">Acción</label>
            <select id="filtroAccion" name="accion" style="width:240px">
                <option>Todas</option>
                <?php foreach ($acciones as $a): ?><option <?= $accion === $a ? 'selected' : '' ?>><?= e($a) ?></option><?php endforeach; ?>
            </select>
            <button id="btnFiltrarAuditoria" type="submit">Filtrar</button>
        </form>
        <p id="resultadoAuditoria" class="estado"><?= $n === 1 ? '1 evento' : $n . ' eventos' ?> (máximo 100, los más recientes primero)</p>
        <table id="tablaAuditoria">
            <thead><tr><th>Fecha</th><th>Usuario</th><th>Acción</th><th>Entidad</th><th>ID</th><th>IP</th></tr></thead>
            <tbody>
            <?php foreach ($eventos as $ev): ?>
                <tr><td><?= e($ev['creado']) ?></td><td><?= e($ev['usuario']) ?></td><td class="accion"><?= e($ev['accion']) ?></td>
                    <td><?= e($ev['entidad']) ?></td><td><?= e($ev['entidad_id'] ?? '') ?></td><td><?= e($ev['ip'] ?? '') ?></td></tr>
            <?php endforeach; ?>
            </tbody>
        </table>
    </div>
</main>
</body>
</html>
