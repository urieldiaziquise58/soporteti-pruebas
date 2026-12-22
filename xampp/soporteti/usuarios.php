<?php
require 'conexion.php';
requiere_usuario();
requiere_permiso($conexion, 'usuarios.gestionar');

$yo = (int)$_SESSION['id'];
function volver_a_usuarios(string $ok = '', string $error = ''): void {
    if ($ok !== '') $_SESSION['mensaje'] = $ok;
    if ($error !== '') $_SESSION['error_usuarios'] = $error;
    header('Location: usuarios.php');
    exit;
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!validar_csrf()) { http_response_code(403); exit('Solicitud no válida. Recargue la página.'); }
    $accion = (string)($_POST['accion'] ?? '');

    if ($accion === 'rol' || $accion === 'bloqueo') {
        $id = (int)($_POST['usuario_id'] ?? 0);
        $u = consulta($conexion, 'SELECT id, usuario, rol, bloqueado FROM usuarios WHERE id = ?', 'i', [$id])[0] ?? null;
        if (!$u) volver_a_usuarios('', 'El usuario no existe');
        if ($id === $yo) volver_a_usuarios('', 'No puede modificar su propia cuenta');

        if ($accion === 'rol') {
            $codigoRol = (string)($_POST['rol'] ?? '');
            if (!isset(ROLES_APP[$codigoRol])) volver_a_usuarios('', 'Rol no válido');
            $etiqueta = ROLES_APP[$codigoRol];
            $conexion->begin_transaction();
            $stmt = $conexion->prepare('UPDATE usuarios SET rol = ? WHERE id = ?');
            $stmt->bind_param('si', $etiqueta, $id); $stmt->execute();
            $stmt = $conexion->prepare('DELETE FROM usuario_rol WHERE usuario_id = ?');
            $stmt->bind_param('i', $id); $stmt->execute();
            $stmt = $conexion->prepare('INSERT INTO usuario_rol (usuario_id, rol_id, asignado_por) SELECT ?, id, ? FROM roles WHERE codigo = ?');
            $stmt->bind_param('iis', $id, $yo, $codigoRol); $stmt->execute();
            $conexion->commit();
            auditar($conexion, 'usuario_rol_cambiado', 'usuario', (string)$id, ['usuario' => $u['usuario'], 'de' => $u['rol'], 'a' => $etiqueta]);
            volver_a_usuarios('Rol de ' . $u['usuario'] . ' cambiado a ' . $etiqueta);
        }

        $bloquear = (int)($_POST['bloquear'] ?? 0) === 1 ? 1 : 0;
        $stmt = $conexion->prepare('UPDATE usuarios SET bloqueado = ? WHERE id = ?');
        $stmt->bind_param('ii', $bloquear, $id); $stmt->execute();
        auditar($conexion, $bloquear ? 'usuario_bloqueado' : 'usuario_desbloqueado', 'usuario', (string)$id, ['usuario' => $u['usuario']]);
        volver_a_usuarios('Usuario ' . $u['usuario'] . ($bloquear ? ' bloqueado' : ' desbloqueado'));
    }

    if ($accion === 'crear') {
        $nombre = trim((string)($_POST['nombre'] ?? '')); $usuario = trim((string)($_POST['usuario'] ?? ''));
        $clave = (string)($_POST['clave'] ?? ''); $codigoRol = (string)($_POST['rol'] ?? '');
        if ($nombre === '' || $usuario === '' || $clave === '') volver_a_usuarios('', 'Complete todos los campos');
        if (mb_strlen($nombre) > 80 || !preg_match('/^[a-zA-Z0-9_.-]{3,30}$/', $usuario) || mb_strlen($clave) < 4 || mb_strlen($clave) > 30)
            volver_a_usuarios('', 'Revise los datos: usuario de 3 a 30 caracteres, clave de 4 a 30 y nombre de máximo 80.');
        if (!isset(ROLES_APP[$codigoRol])) volver_a_usuarios('', 'Rol no válido');
        if (consulta($conexion, 'SELECT id FROM usuarios WHERE usuario = ?', 's', [$usuario])) volver_a_usuarios('', 'El usuario ya existe');
        $etiqueta = ROLES_APP[$codigoRol];
        $stmt = $conexion->prepare('INSERT INTO usuarios (usuario, clave, nombre, rol) VALUES (?, ?, ?, ?)');
        $stmt->bind_param('ssss', $usuario, $clave, $nombre, $etiqueta); $stmt->execute();
        $nuevoId = $conexion->insert_id;
        sincronizar_rol_rbac($conexion, $nuevoId, $etiqueta);
        auditar($conexion, 'usuario_creado', 'usuario', (string)$nuevoId, ['usuario' => $usuario, 'rol' => $etiqueta]);
        volver_a_usuarios('Usuario ' . $usuario . ' creado como ' . $etiqueta);
    }
    volver_a_usuarios('', 'Acción no válida');
}

$mensaje = $_SESSION['mensaje'] ?? ''; $error = $_SESSION['error_usuarios'] ?? '';
unset($_SESSION['mensaje'], $_SESSION['error_usuarios']);
$usuarios = consulta($conexion, "SELECT u.id, u.usuario, u.nombre, u.bloqueado, COALESCE(r.codigo, 'SOLICITANTE') AS rol_codigo, COALESCE(r.nombre, u.rol) AS rol_nombre
    FROM usuarios u LEFT JOIN usuario_rol ur ON ur.usuario_id = u.id LEFT JOIN roles r ON r.id = ur.rol_id ORDER BY u.id");
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Usuarios - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header>
    <h1>SoporteTI · Usuarios y roles</h1>
    <div class="usuario"><span id="bienvenida">Bienvenido(a), <?= e($_SESSION['nombre']) ?></span>
        <a href="salir.php"><button id="btnSalir" class="gris" type="button">Cerrar sesión</button></a></div>
</header>
<?php include 'menu.php'; ?>
<main>
    <?php if ($mensaje): ?><div id="mensaje" class="ok"><?= e($mensaje) ?></div><?php endif; ?>
    <p id="error" class="error"><?= e($error) ?></p>

    <div class="tarjeta">
        <h2 style="margin-top:0">Usuarios (<span id="totalUsuarios"><?= count($usuarios) ?></span>)</h2>
        <table id="tablaUsuarios">
            <thead><tr><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Estado</th><th>Cambiar rol</th><th>Bloqueo</th></tr></thead>
            <tbody>
            <?php foreach ($usuarios as $u): $n = e($u['usuario']); ?>
                <tr id="fila-u-<?= $n ?>">
                    <td><?= $n ?></td><td><?= e($u['nombre']) ?></td>
                    <td id="rol-u-<?= $n ?>"><?= e($u['rol_nombre']) ?></td>
                    <td id="estado-u-<?= $n ?>"><?= $u['bloqueado'] ? 'Bloqueado' : 'Activo' ?></td>
                    <td>
                        <form method="post" class="fila" style="margin:0">
                            <?= csrf_field() ?><input type="hidden" name="accion" value="rol"><input type="hidden" name="usuario_id" value="<?= (int)$u['id'] ?>">
                            <select id="selRol-<?= $n ?>" name="rol" style="width:140px">
                                <?php foreach (ROLES_APP as $cod => $etq): ?>
                                    <option value="<?= $cod ?>" <?= $u['rol_codigo'] === $cod ? 'selected' : '' ?>><?= e($etq) ?></option>
                                <?php endforeach; ?>
                            </select>
                            <button id="btnRol-<?= $n ?>" type="submit">Cambiar</button>
                        </form>
                    </td>
                    <td>
                        <form method="post" style="margin:0">
                            <?= csrf_field() ?><input type="hidden" name="accion" value="bloqueo"><input type="hidden" name="usuario_id" value="<?= (int)$u['id'] ?>">
                            <input type="hidden" name="bloquear" value="<?= $u['bloqueado'] ? 0 : 1 ?>">
                            <button id="btnBloq-<?= $n ?>" class="<?= $u['bloqueado'] ? 'verde' : 'rojo' ?>" type="submit"><?= $u['bloqueado'] ? 'Desbloquear' : 'Bloquear' ?></button>
                        </form>
                    </td>
                </tr>
            <?php endforeach; ?>
            </tbody>
        </table>
    </div>

    <form class="tarjeta" method="post" id="formCrearUsuario">
        <?= csrf_field() ?><input type="hidden" name="accion" value="crear">
        <h2 style="margin-top:0">Crear usuario</h2>
        <div class="dos-columnas">
            <div><label for="nuevoNombre">Nombre completo</label><input type="text" id="nuevoNombre" name="nombre"></div>
            <div><label for="nuevoUsuario">Usuario</label><input type="text" id="nuevoUsuario" name="usuario"></div>
        </div>
        <div class="dos-columnas">
            <div><label for="nuevaClave">Clave</label><input type="password" id="nuevaClave" name="clave"></div>
            <div><label for="nuevoRol">Rol</label>
                <select id="nuevoRol" name="rol"><?php foreach (ROLES_APP as $cod => $etq): ?><option value="<?= $cod ?>"><?= e($etq) ?></option><?php endforeach; ?></select></div>
        </div>
        <p><button id="btnCrearUsuario" class="verde" type="submit">Crear usuario</button></p>
    </form>
</main>
</body>
</html>
