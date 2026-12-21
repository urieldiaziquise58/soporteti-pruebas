<?php
// Configuración local. Copie este archivo como config.local.php para personalizarla.
// No suba credenciales reales a Git.
return [
    'db_host' => getenv('SOPORTETI_DB_HOST') ?: '127.0.0.1',
    'db_port' => (int)(getenv('SOPORTETI_DB_PORT') ?: 3306),
    'db_name' => getenv('SOPORTETI_DB_NAME') ?: 'soporteti',
    'db_user' => getenv('SOPORTETI_DB_USER') ?: 'root',
    'db_pass' => getenv('SOPORTETI_DB_PASS') !== false ? getenv('SOPORTETI_DB_PASS') : '',
    // Cambiar antes de exponer la API fuera del equipo local.
    'api_key' => getenv('SOPORTETI_API_KEY') ?: 'cambiar-esta-clave-local-2026',
];
