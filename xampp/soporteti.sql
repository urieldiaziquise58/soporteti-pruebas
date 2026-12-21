-- =====================================================
-- Base de datos SoporteTI (Mesa de ayuda)
-- Importar en phpMyAdmin: pestaña Importar -> este archivo
-- Instalación DESDE CERO (versión 3.0): borra y recrea la base. Se puede reimportar cuando quiera.
-- =====================================================
DROP DATABASE IF EXISTS soporteti;
CREATE DATABASE soporteti CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE soporteti;

CREATE TABLE usuarios (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    usuario   VARCHAR(30)  NOT NULL UNIQUE,
    clave     VARCHAR(255) NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    rol       VARCHAR(20)  NOT NULL DEFAULT 'Técnico',
    bloqueado TINYINT(1)   NOT NULL DEFAULT 0
);

CREATE TABLE tickets (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(20)  NOT NULL UNIQUE,
    titulo      VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria   VARCHAR(20)  NOT NULL DEFAULT 'Hardware',
    prioridad   VARCHAR(10)  NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'Abierto',
    urgente     TINYINT(1)   NOT NULL DEFAULT 0,
    usuario_id  INT NOT NULL,
    creado      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    INDEX idx_tickets_estado_prioridad (estado, prioridad),
    INDEX idx_tickets_usuario_fecha (usuario_id, creado),
    INDEX idx_tickets_categoria (categoria)
);

-- Casos de prueba de login que deben FALLAR (pruebas basadas en datos, sesión 15)
CREATE TABLE casos_login (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    usuario          VARCHAR(30) NOT NULL,
    clave            VARCHAR(100) NOT NULL,
    mensaje_esperado VARCHAR(60) NOT NULL
);

INSERT INTO usuarios (usuario, clave, nombre, rol, bloqueado) VALUES
    ('ana',   '1234', 'Ana Quispe',    'Administrador', 0),
    ('luis',  'abcd', 'Luis Mamani',   'Técnico',       0),
    ('rosa',  'r2026', 'Rosa Apaza',    'Técnico',       0),
    ('pedro', '0000', 'Pedro Condori', 'Técnico',       1);

INSERT INTO tickets (codigo, titulo, categoria, prioridad, estado, usuario_id) VALUES
    ('TK-001', 'Impresora sin tinta',       'Hardware', 'Media', 'Abierto',    2),
    ('TK-002', 'Sin acceso a WiFi',         'Redes',    'Alta',  'En proceso', 2),
    ('TK-003', 'Correo no sincroniza',      'Cuentas',  'Baja',  'Cerrado',    3),
    ('TK-004', 'PC no enciende',            'Hardware', 'Alta',  'Abierto',    1),
    ('TK-005', 'Instalar Office',           'Software', 'Baja',  'Abierto',    3),
    ('TK-006', 'Error en sistema de notas', 'Software', 'Alta',  'En proceso', 1),
    ('TK-007', 'Cambiar contraseña',        'Cuentas',  'Media', 'Cerrado',    2),
    ('TK-008', 'Proyector no detecta HDMI', 'Hardware', 'Media', 'Abierto',    3);

INSERT INTO casos_login (usuario, clave, mensaje_esperado) VALUES
    ('ana',   '9999', 'Usuario o clave incorrectos'),
    ('maria', '1234', 'Usuario o clave incorrectos'),
    ('',      '',     'Ingrese usuario y clave'),
    ('ana',   '',     'Ingrese usuario y clave'),
    ('pedro', '0000', 'Usuario bloqueado');

-- =====================================================
-- SoporteTI 3.0 (Fase 1): roles, permisos, auditoría y SLA
-- (instalación nueva: ya incluida; los índices de tickets están en CREATE TABLE)
-- =====================================================

CREATE TABLE IF NOT EXISTS roles (
    id TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(180) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS permisos (
    id SMALLINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(60) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(180) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS rol_permiso (
    rol_id TINYINT UNSIGNED NOT NULL,
    permiso_id SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (rol_id, permiso_id),
    CONSTRAINT fk_rp_rol FOREIGN KEY (rol_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_rp_permiso FOREIGN KEY (permiso_id) REFERENCES permisos(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS usuario_rol (
    usuario_id INT NOT NULL,
    rol_id TINYINT UNSIGNED NOT NULL,
    asignado_por INT NULL,
    asignado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (usuario_id, rol_id),
    CONSTRAINT fk_ur_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_rol FOREIGN KEY (rol_id) REFERENCES roles(id) ON DELETE RESTRICT,
    CONSTRAINT fk_ur_asignador FOREIGN KEY (asignado_por) REFERENCES usuarios(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- detalle se guarda como texto JSON (LONGTEXT): funciona igual en MariaDB y MySQL.
CREATE TABLE IF NOT EXISTS auditoria (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NULL,
    accion VARCHAR(60) NOT NULL,
    entidad VARCHAR(60) NOT NULL,
    entidad_id VARCHAR(80) NULL,
    detalle LONGTEXT NULL,
    ip VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    creado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_auditoria_usuario_fecha (usuario_id, creado),
    INDEX idx_auditoria_entidad (entidad, entidad_id),
    INDEX idx_auditoria_accion_fecha (accion, creado),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS configuracion_sla (
    id TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    prioridad VARCHAR(10) NOT NULL UNIQUE,
    horas_objetivo SMALLINT UNSIGNED NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    actualizado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO roles (codigo,nombre,descripcion) VALUES
('ADMIN','Administrador','Acceso de administración y configuración'),
('TECNICO','Técnico','Atención y resolución de incidencias'),
('SOLICITANTE','Solicitante','Registro y seguimiento de sus incidencias');

INSERT IGNORE INTO permisos (codigo,nombre,descripcion) VALUES
('dashboard.ver','Ver indicadores del sistema','Acceso al panel de indicadores'),
('tickets.ver_todos','Consultar todos los tickets','Consulta global de incidencias'),
('tickets.ver_propios','Consultar tickets propios','Consulta de incidencias creadas por el usuario'),
('tickets.crear','Crear tickets','Registrar incidencias'),
('tickets.actualizar','Actualizar tickets','Cambiar datos y estado'),
('tickets.asignar','Asignar tickets','Asignar responsables técnicos'),
('usuarios.gestionar','Gestionar usuarios','Crear, bloquear y modificar usuarios'),
('roles.gestionar','Gestionar roles','Administrar roles y permisos'),
('auditoria.ver','Consultar auditoría','Consultar acciones registradas'),
('testing.ver','Consultar calidad','Consultar resultados de pruebas');

-- ADMIN: todos los permisos.
INSERT IGNORE INTO rol_permiso (rol_id,permiso_id)
SELECT r.id,p.id FROM roles r CROSS JOIN permisos p WHERE r.codigo='ADMIN';

-- TECNICO: opera tickets, ve dashboard y resultados de calidad.
INSERT IGNORE INTO rol_permiso (rol_id,permiso_id)
SELECT r.id,p.id FROM roles r JOIN permisos p ON p.codigo IN
('dashboard.ver','tickets.ver_todos','tickets.ver_propios','tickets.crear','tickets.actualizar','tickets.asignar','testing.ver')
WHERE r.codigo='TECNICO';

-- SOLICITANTE: registra y consulta solo lo suyo.
INSERT IGNORE INTO rol_permiso (rol_id,permiso_id)
SELECT r.id,p.id FROM roles r JOIN permisos p ON p.codigo IN ('tickets.ver_propios','tickets.crear')
WHERE r.codigo='SOLICITANTE';

-- Compatibilidad con usuarios.rol de SoporteTI 2.0: cada cuenta recibe su rol RBAC equivalente.
INSERT IGNORE INTO usuario_rol (usuario_id,rol_id)
SELECT u.id,r.id FROM usuarios u
JOIN roles r ON r.codigo = CASE
  WHEN LOWER(u.rol) IN ('administrador','admin') THEN 'ADMIN'
  WHEN LOWER(u.rol) IN ('técnico','tecnico') THEN 'TECNICO'
  ELSE 'SOLICITANTE' END;

INSERT IGNORE INTO configuracion_sla (prioridad,horas_objetivo) VALUES ('Alta',4),('Media',12),('Baja',24);
