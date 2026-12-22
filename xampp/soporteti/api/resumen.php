<?php
// Resumen de tickets por estado. Tarda 1.5 s a propósito (para practicar esperas).
require __DIR__ . '/../conexion.php';
if (empty($_SESSION['id'])) { http_response_code(401); header('Content-Type: application/json; charset=utf-8'); echo json_encode(['error' => 'Sesión no iniciada']); exit; }
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
usleep(1500000);

$cuenta = ['Abierto' => 0, 'En proceso' => 0, 'Cerrado' => 0];
$filtro = tiene_permiso($conexion, 'tickets.ver_todos') ? '' : ' WHERE usuario_id = ' . (int)$_SESSION['id'];
$res = $conexion->query("SELECT estado, COUNT(*) AS n FROM tickets$filtro GROUP BY estado");
while ($fila = $res->fetch_assoc()) {
    $cuenta[$fila['estado']] = (int)$fila['n'];
}
$total = array_sum($cuenta);
echo json_encode([
    'total' => $total,
    'abiertos' => $cuenta['Abierto'],
    'en_proceso' => $cuenta['En proceso'],
    'cerrados' => $cuenta['Cerrado'],
    'texto' => 'Resumen cargado: ' . $total . ' tickets (' . $cuenta['Abierto'] . ' abiertos, '
        . $cuenta['En proceso'] . ' en proceso, ' . $cuenta['Cerrado'] . ' cerrados)',
], JSON_UNESCAPED_UNICODE);
