-- SoporteTI 3.0 | Fase 1: cimientos de arquitectura, RBAC, auditoría y SLA
-- Compatible con MariaDB 10.4+ (XAMPP) y MySQL 5.7+. Incremental: NO elimina tablas ni datos.
-- Se puede ejecutar más de una vez (idempotente). Haga una copia de seguridad antes.
USE soporteti;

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

-- Índices de tickets, creados solo si no existen (CREATE INDEX no es idempotente en MySQL).
DROP PROCEDURE IF EXISTS sp_soporteti_indice;
DELIMITER //
CREATE PROCEDURE sp_soporteti_indice(IN p_tabla VARCHAR(64), IN p_indice VARCHAR(64), IN p_columnas VARCHAR(200))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.statistics
                   WHERE table_schema = DATABASE() AND table_name = p_tabla AND index_name = p_indice) THEN
        SET @ddl = CONCAT('CREATE INDEX ', p_indice, ' ON ', p_tabla, ' (', p_columnas, ')');
        PREPARE s FROM @ddl; EXECUTE s; DEALLOCATE PREPARE s;
    END IF;
END//
DELIMITER ;
CALL sp_soporteti_indice('tickets','idx_tickets_estado_prioridad','estado, prioridad');
CALL sp_soporteti_indice('tickets','idx_tickets_usuario_fecha','usuario_id, creado');
CALL sp_soporteti_indice('tickets','idx_tickets_categoria','categoria');
DROP PROCEDURE sp_soporteti_indice;
