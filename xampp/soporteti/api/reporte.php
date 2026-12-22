<?php
// Genera el reporte. Tarda 2 s a propósito (para practicar esperas).
require __DIR__ . '/../conexion.php';
if (empty($_SESSION['id'])) { http_response_code(401); header('Content-Type: application/json; charset=utf-8'); echo json_encode(['error' => 'Sesión no iniciada']); exit; }
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
sleep(2);
$filtro = tiene_permiso($conexion, 'tickets.ver_todos') ? '' : ' WHERE usuario_id = ' . (int)$_SESSION['id'];
$total = (int)$conexion->query("SELECT COUNT(*) FROM tickets$filtro")->fetch_row()[0];
echo json_encode(['mensaje' => 'Reporte listo', 'total' => $total], JSON_UNESCAPED_UNICODE);
