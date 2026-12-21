<?php
require 'conexion.php';
$error = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!validar_csrf()) { $error = 'La sesión del formulario venció. Recargue e intente nuevamente.'; }
    else {
    $usuario = trim($_POST['usuario'] ?? '');
    $clave = $_POST['clave'] ?? '';
    if ($usuario === '' || $clave === '') {
        $error = 'Ingrese usuario y clave';
    } else {
        $sql = $conexion->prepare('SELECT id, clave, nombre, rol, bloqueado FROM usuarios WHERE usuario = ? LIMIT 1');
        $sql->bind_param('s', $usuario);
        $sql->execute();
        $fila = $sql->get_result()->fetch_assoc();
        // Claves en texto simple (modo laboratorio). Si hay una cuenta antigua con hash $2y$, también se acepta.
        $claveOk = $fila && (strncmp($fila['clave'], '$2y$', 4) === 0
            ? password_verify($clave, $fila['clave'])
            : hash_equals($fila['clave'], $clave));
        if (!$claveOk) {
            $error = 'Usuario o clave incorrectos';
            auditar($conexion, 'login_fallido', 'usuario', mb_substr($usuario, 0, 30), [], $fila ? (int)$fila['id'] : null);
        } elseif ($fila['bloqueado']) {
            $error = 'Usuario bloqueado';
            auditar($conexion, 'login_bloqueado', 'usuario', (string)$fila['id'], [], (int)$fila['id']);
        } else {
            session_regenerate_id(true);
            $_SESSION['id'] = (int)$fila['id'];
            $_SESSION['nombre'] = $fila['nombre'];
            $_SESSION['rol'] = $fila['rol'];
            auditar($conexion, 'login_ok', 'usuario', (string)$fila['id']);
            header('Location: panel.php');
            exit;
        }
    }
    }
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Iniciar sesión - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header><h1>SoporteTI · Mesa de ayuda</h1></header>
<main style="max-width:420px">
    <form class="tarjeta" method="post">
        <?= csrf_field() ?>
        <h2 id="titulo" style="margin-top:0">Iniciar sesión</h2>
        <label for="usuario">Usuario</label>
        <input type="text" id="usuario" name="usuario" class="campo" placeholder="Ejemplo: ana">
        <label for="clave">Clave</label>
        <input type="password" id="clave" name="clave" class="campo" placeholder="Su clave">
        <p class="fila"><input type="checkbox" id="recordar" name="recordar"><label for="recordar" class="inline">Recordarme</label></p>
        <p style="margin:16px 0 0"><button id="btnIngresar" type="submit">Ingresar</button></p>
        <p id="error" class="error"><?= e($error) ?></p>
        <p class="estado"><a id="enlaceAyuda" href="#">¿Olvidó su clave?</a></p>
        <p id="ayuda" class="estado"></p>
        <p class="estado">¿No tiene cuenta? <a id="enlaceRegistro" href="registro.php">Crear una cuenta</a></p>
    </form>
</main>
<script>
    document.getElementById('enlaceAyuda').addEventListener('click', function (ev) {
        ev.preventDefault();
        document.getElementById('ayuda').textContent = 'Contacte al administrador del sistema';
    });
</script>
</body>
</html>
