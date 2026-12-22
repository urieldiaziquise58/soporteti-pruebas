<?php
require 'conexion.php';
requiere_usuario();
requiere_permiso($conexion, 'dashboard.ver');

$desde = fecha_o_null($_GET['desde'] ?? null);
$hasta = fecha_o_null($_GET['hasta'] ?? null);
$error = '';
if ($desde && $hasta && $desde > $hasta) { $error = 'La fecha inicial no puede ser mayor que la final'; $desde = $hasta = null; }
$i = indicadores($conexion, $desde, $hasta);
$maxPrioridad = max(1, ...array_map(fn($f) => (int)$f['total'], $i['por_prioridad'] ?: [['total' => 1]]));
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Dashboard - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header>
    <h1>SoporteTI · Dashboard</h1>
    <div class="usuario"><span id="bienvenida">Bienvenido(a), <?= e($_SESSION['nombre']) ?></span>
        <a href="salir.php"><button id="btnSalir" class="gris" type="button">Cerrar sesión</button></a></div>
</header>
<?php include 'menu.php'; ?>
<main>
    <form class="tarjeta fila" method="get" id="formFiltro">
        <label for="desde" class="inline">Desde</label><input type="date" id="desde" name="desde" value="<?= e($desde ?? '') ?>" style="width:160px">
        <label for="hasta" class="inline">Hasta</label><input type="date" id="hasta" name="hasta" value="<?= e($hasta ?? '') ?>" style="width:160px">
        <button id="btnFiltrar" type="submit">Filtrar</button>
        <button id="btnLimpiar" class="gris" type="button" onclick="location.href='dashboard.php'">Limpiar</button>
    </form>
    <p id="error" class="error"><?= e($error) ?></p>

    <div class="kpis">
        <div class="kpi"><span class="valor" id="kpiTotal"><?= $i['total'] ?></span><span class="etiqueta">Total</span></div>
        <div class="kpi"><span class="valor" id="kpiAbiertos"><?= $i['abiertos'] ?></span><span class="etiqueta">Abiertos</span></div>
        <div class="kpi"><span class="valor" id="kpiProceso"><?= $i['en_proceso'] ?></span><span class="etiqueta">En proceso</span></div>
        <div class="kpi"><span class="valor" id="kpiCerrados"><?= $i['cerrados'] ?></span><span class="etiqueta">Cerrados</span></div>
        <div class="kpi alerta"><span class="valor" id="kpiVencidos"><?= $i['vencidos'] ?></span><span class="etiqueta">Vencidos (SLA)</span></div>
        <div class="kpi"><span class="valor" id="kpiSinAsignar"><?= $i['sin_asignar'] ?></span><span class="etiqueta">Sin asignar</span></div>
    </div>
    <div class="kpis">
        <div class="kpi"><span class="valor" id="kpiResolucion"><?= $i['resolucion_horas'] === null ? '—' : e($i['resolucion_horas']) . ' h' ?></span><span class="etiqueta">Resolución promedio</span></div>
        <div class="kpi"><span class="valor" id="kpiCumplimiento"><?= $i['cumplimiento_sla'] === null ? '—' : $i['cumplimiento_sla'] . '%' ?></span><span class="etiqueta">Cierres dentro del SLA</span></div>
    </div>

    <div class="dos-columnas">
        <div class="tarjeta">
            <h2 style="margin-top:0">Por prioridad</h2>
            <table id="tablaPrioridad"><thead><tr><th>Prioridad</th><th>Total</th><th>Vencidos</th><th></th></tr></thead><tbody>
            <?php foreach ($i['por_prioridad'] as $f): ?>
                <tr><td><?= e($f['prioridad']) ?></td><td><?= (int)$f['total'] ?></td><td><?= (int)$f['vencidos'] ?></td>
                    <td><span class="barra" style="width:<?= (int)round(100 * $f['total'] / $maxPrioridad) ?>px"></span></td></tr>
            <?php endforeach; ?></tbody></table>
        </div>
        <div class="tarjeta">
            <h2 style="margin-top:0">Por categoría</h2>
            <table id="tablaCategoria"><thead><tr><th>Categoría</th><th>Total</th></tr></thead><tbody>
            <?php foreach ($i['por_categoria'] as $f): ?>
                <tr><td><?= e($f['categoria']) ?></td><td><?= (int)$f['total'] ?></td></tr>
            <?php endforeach; ?></tbody></table>
        </div>
    </div>

    <div class="tarjeta">
        <h2 style="margin-top:0">Carga por técnico</h2>
        <table id="tablaTecnico"><thead><tr><th>Técnico</th><th>Activos</th><th>Cerrados</th></tr></thead><tbody>
        <?php foreach ($i['por_tecnico'] as $f): ?>
            <tr><td><?= e($f['nombre']) ?></td><td><?= (int)$f['activos'] ?></td><td><?= (int)$f['cerrados'] ?></td></tr>
        <?php endforeach; ?></tbody></table>
    </div>

    <div class="tarjeta">
        <h2 style="margin-top:0">Tickets vencidos</h2>
        <table id="tablaVencidos"><thead><tr><th>Código</th><th>Título</th><th>Prioridad</th><th>Horas</th><th>Objetivo</th></tr></thead><tbody>
        <?php foreach ($i['lista_vencidos'] as $f): ?>
            <tr><td><a href="ticket.php?codigo=<?= e($f['codigo']) ?>"><?= e($f['codigo']) ?></a></td><td><?= e($f['titulo']) ?></td><td><?= e($f['prioridad']) ?></td>
                <td class="Vencido"><?= (int)$f['horas'] ?> h</td><td><?= (int)$f['objetivo'] ?> h</td></tr>
        <?php endforeach; ?></tbody></table>
        <?php if (!$i['lista_vencidos']): ?><p id="sinVencidos" class="estado">No hay tickets vencidos.</p><?php endif; ?>
    </div>
</main>
</body>
</html>
