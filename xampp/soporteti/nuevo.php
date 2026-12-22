<?php
require 'conexion.php';
requiere_usuario();
requiere_permiso($conexion, 'tickets.crear');

$categorias = ['Hardware', 'Software', 'Redes', 'Cuentas'];
$prioridades = ['baja' => 'Baja', 'media' => 'Media', 'alta' => 'Alta'];
$error = '';
$mensaje = '';
$codigo = '';
$titulo = '';
$descripcion = '';
$categoria = 'Hardware';
$prioridad = 'media';
$urgente = false;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!validar_csrf()) { $error = 'La sesión del formulario venció. Recargue e intente nuevamente.'; }
    else {
    $titulo = trim($_POST['titulo'] ?? '');
    $descripcion = trim($_POST['descripcion'] ?? '');
    $categoria = in_array($_POST['categoria'] ?? '', $categorias) ? $_POST['categoria'] : 'Hardware';
    $prioridad = isset($prioridades[$_POST['prioridad'] ?? '']) ? $_POST['prioridad'] : 'media';
    $urgente = isset($_POST['urgente']);

    if (mb_strlen($titulo) < 5 || mb_strlen($titulo) > 100) {
        $error = 'El título debe tener entre 5 y 100 caracteres';
    } elseif ($descripcion === '') {
        $error = 'La descripción es obligatoria';
    } elseif (mb_strlen($descripcion) > 5000) {
        $error = 'La descripción no debe superar 5000 caracteres';
    } else {
        $textoPrioridad = $prioridades[$prioridad];
        $u = $urgente ? 1 : 0;
        $temporal = uniqid('TMP');
        // 1. registrar el ticket
        $sql = $conexion->prepare("INSERT INTO tickets (codigo, titulo, descripcion, categoria, prioridad, estado, urgente, usuario_id) VALUES (?, ?, ?, ?, ?, 'Abierto', ?, ?)");
        $sql->bind_param('sssssii', $temporal, $titulo, $descripcion, $categoria, $textoPrioridad, $u, $_SESSION['id']);
        $sql->execute();
        $id = $conexion->insert_id;
        // 2. ponerle su código TK-009, TK-010...
        $codigo = sprintf('TK-%03d', $id);
        $sql = $conexion->prepare('UPDATE tickets SET codigo = ? WHERE id = ?');
        $sql->bind_param('si', $codigo, $id);
        $sql->execute();

        registrar_historial($conexion, (int)$id, 'estado', null, 'Abierto');
        auditar($conexion, 'ticket_creado', 'ticket', $codigo, ['prioridad' => $textoPrioridad, 'categoria' => $categoria, 'urgente' => (bool)$u]);
        $mensaje = 'Ticket registrado: ' . $titulo . ' (' . $textoPrioridad . ($urgente ? ' - URGENTE' : '') . ')';
        $titulo = '';
        $descripcion = '';
        $urgente = false;
    }
    }
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Nuevo ticket - SoporteTI</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header><h1>SoporteTI · Nuevo ticket</h1></header>
<main style="max-width:620px">
    <form class="tarjeta" method="post">
        <?= csrf_field() ?>
        <h2 id="tituloPagina" style="margin-top:0">Registrar ticket</h2>

        <label for="titulo">Título</label>
        <input type="text" id="titulo" name="titulo" placeholder="Mínimo 5 caracteres" value="<?= e($titulo) ?>">

        <label for="descripcion">Descripción</label>
        <textarea id="descripcion" name="descripcion"><?= e($descripcion) ?></textarea>

        <div class="dos-columnas">
            <div>
                <label for="categoria">Categoría</label>
                <select id="categoria" name="categoria">
                    <?php foreach ($categorias as $c): ?>
                        <option <?= $categoria === $c ? 'selected' : '' ?>><?= $c ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
            <div>
                <label for="prioridad">Prioridad</label>
                <select id="prioridad" name="prioridad">
                    <?php foreach ($prioridades as $valor => $texto): ?>
                        <option value="<?= $valor ?>" <?= $prioridad === $valor ? 'selected' : '' ?>><?= $texto ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
        </div>

        <p class="fila" style="margin-top:34px">
            <input type="checkbox" id="urgente" name="urgente" <?= $urgente ? 'checked' : '' ?>><label for="urgente" id="lblUrgente" class="inline">Marcar como urgente</label>
        </p>

        <p class="fila" style="margin-top:34px">
            <button id="btnGuardar" class="verde" type="submit" disabled>Guardar ticket</button>
            <button id="btnVolver" class="gris" type="button" onclick="location.href='panel.php'">Volver al panel</button>
        </p>
        <p id="error" class="error"><?= e($error) ?></p>
        <?php if ($mensaje): ?>
            <div id="mensaje" class="ok"><?= e($mensaje) ?></div>
            <p id="codigoTicket" class="estado">Código de ticket: <?= e($codigo) ?></p>
        <?php endif; ?>
    </form>
</main>
<script>
    // El botón Guardar se habilita con 5 o más caracteres en el título
    var titulo = document.getElementById('titulo');
    function revisar() { document.getElementById('btnGuardar').disabled = titulo.value.trim().length < 5; }
    titulo.addEventListener('input', revisar);
    revisar();
</script>
</body>
</html>
