<?php
$configPath = __DIR__ . '/config.local.php';
$config = require (is_file($configPath) ? $configPath : __DIR__ . '/config.php');
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
try {
    $conexion = new mysqli($config['db_host'], $config['db_user'], $config['db_pass'], $config['db_name'], $config['db_port']);
    $conexion->set_charset('utf8mb4');
} catch (mysqli_sql_exception $ex) {
    error_log('SoporteTI DB: ' . $ex->getMessage());
    http_response_code(500);
    exit(defined('API_REQUEST') ? json_encode(['error' => 'Servicio de base de datos no disponible']) : 'No se pudo conectar a la base de datos. Revise la configuración local.');
}
if (!defined('SIN_SESION')) {
    if (session_status() !== PHP_SESSION_ACTIVE) {
        $secure = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off');
        session_set_cookie_params(['httponly' => true, 'secure' => $secure, 'samesite' => 'Lax', 'path' => '/']);
        session_start();
    }
}
function e($texto) { return htmlspecialchars((string)$texto, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8'); }
function csrf_token() {
    if (empty($_SESSION['csrf_token'])) $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
    return $_SESSION['csrf_token'];
}
function csrf_field() { return '<input type="hidden" name="csrf_token" value="' . e(csrf_token()) . '">'; }
function validar_csrf() {
    $token = $_POST['csrf_token'] ?? '';
    return is_string($token) && !empty($_SESSION['csrf_token']) && hash_equals($_SESSION['csrf_token'], $token);
}
function requiere_usuario() {
    if (empty($_SESSION['id'])) { header('Location: login.php'); exit; }
}

// SoporteTI 3.0: helpers RBAC y auditoría (requieren la migración 001).
require_once __DIR__ . '/authz.php';
require_once __DIR__ . '/negocio.php';
