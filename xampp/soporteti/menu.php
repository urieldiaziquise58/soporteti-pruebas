<?php
// Menú de navegación según permisos. Requiere conexion.php y sesión iniciada.
$enlacesMenu = [
    ['panel.php', 'enlacePanel', 'Tickets', null],
    ['dashboard.php', 'enlaceDashboard', 'Dashboard', 'dashboard.ver'],
    ['usuarios.php', 'enlaceUsuarios', 'Usuarios', 'usuarios.gestionar'],
    ['auditoria.php', 'enlaceAuditoria', 'Auditoría', 'auditoria.ver'],
];
?>
<nav id="menu">
<?php foreach ($enlacesMenu as [$url, $id, $texto, $permiso]): ?>
    <?php if ($permiso === null || tiene_permiso($conexion, $permiso)): ?>
        <a id="<?= $id ?>" href="<?= $url ?>"<?= basename($_SERVER['SCRIPT_NAME']) === $url ? ' class="activo"' : '' ?>><?= $texto ?></a>
    <?php endif; ?>
<?php endforeach; ?>
</nav>
