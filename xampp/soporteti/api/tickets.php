<?php
// API REST de tickets (para Postman y Newman, sesiones 4 y 5).
//   GET    api/tickets.php              lista (opcional ?estado=Abierto)
//   GET    api/tickets.php?id=1         un ticket (404 si no existe)
//   POST   api/tickets.php              crea (JSON: titulo, descripcion, prioridad, categoria)
//   PUT    api/tickets.php?id=1         reemplaza titulo, prioridad y estado
//   PATCH  api/tickets.php?id=1         cambia solo el estado
//   DELETE api/tickets.php?id=1         elimina
// Requiere la cabecera X-API-Key configurada en config.php/config.local.php.
define('SIN_SESION', true);
define('API_REQUEST', true);
require __DIR__ . '/../conexion.php';
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
$apiKey = $_SERVER['HTTP_X_API_KEY'] ?? '';
if (!is_string($apiKey) || !hash_equals((string)$config['api_key'], $apiKey)) {
    http_response_code(401); echo json_encode(['error' => 'No autorizado']); exit;
}

const PRIORIDADES = ['Baja', 'Media', 'Alta'];
const ESTADOS = ['Abierto', 'En proceso', 'Cerrado'];
const CATEGORIAS = ['Hardware', 'Software', 'Redes', 'Cuentas'];

function responder($http, $datos) {
    http_response_code($http);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE);
    exit;
}

function dar_forma($fila) {
    $fila['id'] = (int)$fila['id'];
    $fila['urgente'] = (bool)$fila['urgente'];
    return $fila;
}

function buscar_ticket($conexion, $id) {
    $sql = $conexion->prepare('SELECT id, codigo, titulo, descripcion, categoria, prioridad, estado, urgente FROM tickets WHERE id = ?');
    $sql->bind_param('i', $id);
    $sql->execute();
    $fila = $sql->get_result()->fetch_assoc();
    return $fila ? dar_forma($fila) : null;
}

$metodo = $_SERVER['REQUEST_METHOD'];
$id = (int)($_GET['id'] ?? 0);
$entrada = json_decode(file_get_contents('php://input'), true);
if (!is_array($entrada)) { $entrada = []; }

if ($metodo === 'GET') {
    if ($id) {
        $t = buscar_ticket($conexion, $id);
        if (!$t) { responder(404, ['error' => 'Ticket no encontrado']); }
        responder(200, $t);
    }
    $estado = $_GET['estado'] ?? '';
    if ($estado !== '') {
        $sql = $conexion->prepare('SELECT id, codigo, titulo, descripcion, categoria, prioridad, estado, urgente FROM tickets WHERE estado = ? ORDER BY id');
        $sql->bind_param('s', $estado);
    } else {
        $sql = $conexion->prepare('SELECT id, codigo, titulo, descripcion, categoria, prioridad, estado, urgente FROM tickets ORDER BY id');
    }
    $sql->execute();
    $lista = array_map('dar_forma', $sql->get_result()->fetch_all(MYSQLI_ASSOC));
    responder(200, $lista);
}

if ($metodo === 'POST') {
    $titulo = trim($entrada['titulo'] ?? '');
    $descripcion = trim($entrada['descripcion'] ?? '');
    $prioridad = $entrada['prioridad'] ?? 'Media';
    $categoria = $entrada['categoria'] ?? 'Hardware';
    if (mb_strlen($titulo) < 5 || mb_strlen($titulo) > 100) { responder(400, ['error' => 'El título debe tener entre 5 y 100 caracteres']); }
    if (mb_strlen($descripcion) > 5000) { responder(400, ['error' => 'La descripción no puede superar 5000 caracteres']); }
    if (!in_array($categoria, CATEGORIAS, true)) { responder(400, ['error' => 'Categoría inválida']); }
    if (!in_array($prioridad, PRIORIDADES, true)) { responder(400, ['error' => 'Prioridad inválida']); }
    $temporal = 'TMP-' . bin2hex(random_bytes(8));
    $usuario = 1;
    $sql = $conexion->prepare("INSERT INTO tickets (codigo, titulo, descripcion, categoria, prioridad, estado, usuario_id) VALUES (?, ?, ?, ?, ?, 'Abierto', ?)");
    $sql->bind_param('sssssi', $temporal, $titulo, $descripcion, $categoria, $prioridad, $usuario);
    $sql->execute();
    $nuevo = $conexion->insert_id;
    $codigo = sprintf('TK-%03d', $nuevo);
    $sql = $conexion->prepare('UPDATE tickets SET codigo = ? WHERE id = ?');
    $sql->bind_param('si', $codigo, $nuevo);
    $sql->execute();
    auditar($conexion, 'ticket_creado_api', 'ticket', $codigo, ['prioridad' => $prioridad, 'categoria' => $categoria], $usuario);
    responder(201, buscar_ticket($conexion, $nuevo));
}

if ($metodo === 'PUT' || $metodo === 'PATCH' || $metodo === 'DELETE') {
    if (!$id || !buscar_ticket($conexion, $id)) { responder(404, ['error' => 'Ticket no encontrado']); }

    if ($metodo === 'DELETE') {
        $sql = $conexion->prepare('DELETE FROM tickets WHERE id = ?');
        $sql->bind_param('i', $id);
        $sql->execute();
        auditar($conexion, 'ticket_eliminado_api', 'ticket', (string)$id);
        responder(200, ['eliminado' => true]);
    }

    if ($metodo === 'PUT') {
        $titulo = trim($entrada['titulo'] ?? '');
        $prioridad = $entrada['prioridad'] ?? '';
        $estado = $entrada['estado'] ?? '';
        if (mb_strlen($titulo) < 5 || mb_strlen($titulo) > 100 || !in_array($prioridad, PRIORIDADES, true) || !in_array($estado, ESTADOS, true)) {
            responder(400, ['error' => 'Datos inválidos: titulo, prioridad y estado son obligatorios']);
        }
        $sql = $conexion->prepare('UPDATE tickets SET titulo = ?, prioridad = ?, estado = ? WHERE id = ?');
        $sql->bind_param('sssi', $titulo, $prioridad, $estado, $id);
        $sql->execute();
    } else { // PATCH: solo el estado
        $estado = $entrada['estado'] ?? '';
        if (!in_array($estado, ESTADOS, true)) { responder(400, ['error' => 'Estado inválido']); }
        $sql = $conexion->prepare('UPDATE tickets SET estado = ? WHERE id = ?');
        $sql->bind_param('si', $estado, $id);
        $sql->execute();
    }
    auditar($conexion, $metodo === 'PUT' ? 'ticket_actualizado_api' : 'ticket_estado_api', 'ticket', (string)$id, ['estado' => $estado]);
    responder(200, buscar_ticket($conexion, $id));
}

responder(405, ['error' => 'Método no permitido']);
