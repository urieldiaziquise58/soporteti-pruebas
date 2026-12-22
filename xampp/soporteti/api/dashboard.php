<?php
// GET api/dashboard.php[?desde=AAAA-MM-DD&hasta=AAAA-MM-DD]  -> indicadores en JSON.
// Requiere sesión iniciada y el permiso dashboard.ver (401 sin sesión, 403 sin permiso).
define('API_REQUEST', true);
require __DIR__ . '/../conexion.php';
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
if (empty($_SESSION['id'])) { http_response_code(401); echo json_encode(['error' => 'No autorizado']); exit; }
if (!tiene_permiso($conexion, 'dashboard.ver')) { http_response_code(403); echo json_encode(['error' => 'Sin permiso']); exit; }
if ($_SERVER['REQUEST_METHOD'] !== 'GET') { http_response_code(405); echo json_encode(['error' => 'Método no permitido']); exit; }
echo json_encode(indicadores($conexion, fecha_o_null($_GET['desde'] ?? null), fecha_o_null($_GET['hasta'] ?? null)), JSON_UNESCAPED_UNICODE);
