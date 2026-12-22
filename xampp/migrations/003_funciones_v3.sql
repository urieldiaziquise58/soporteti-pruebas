-- SoporteTI 3.0 | Migración 003: asignación, comentarios, historial y permiso de comentar.
-- Para bases que ya aplicaron la 001. Requiere MariaDB 10.4+ (XAMPP) por "ADD COLUMN IF NOT EXISTS".
-- Incremental e idempotente: no elimina datos. Haga una copia de seguridad antes.
USE soporteti;

ALTER TABLE tickets
    ADD COLUMN IF NOT EXISTS asignado_a  INT NULL,
    ADD COLUMN IF NOT EXISTS actualizado DATETIME NULL,
    ADD COLUMN IF NOT EXISTS cerrado_en  DATETIME NULL;
ALTER TABLE tickets ADD INDEX IF NOT EXISTS idx_tickets_asignado (asignado_a);
DROP PROCEDURE IF EXISTS sp_soporteti_fk_asignado;
DELIMITER //
CREATE PROCEDURE sp_soporteti_fk_asignado()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE table_schema = DATABASE() AND table_name = 'tickets' AND constraint_name = 'fk_tickets_asignado') THEN
        ALTER TABLE tickets ADD CONSTRAINT fk_tickets_asignado FOREIGN KEY (asignado_a) REFERENCES usuarios(id) ON DELETE SET NULL;
    END IF;
END//
DELIMITER ;
CALL sp_soporteti_fk_asignado();
DROP PROCEDURE sp_soporteti_fk_asignado;

CREATE TABLE IF NOT EXISTS comentarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id INT NOT NULL, usuario_id INT NOT NULL,
    texto VARCHAR(1000) NOT NULL, interno TINYINT(1) NOT NULL DEFAULT 0,
    creado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_comentarios_ticket (ticket_id, creado),
    FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS historial_ticket (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id INT NOT NULL, usuario_id INT NULL,
    campo VARCHAR(30) NOT NULL, valor_anterior VARCHAR(100) NULL, valor_nuevo VARCHAR(100) NULL,
    creado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_historial_ticket (ticket_id, creado),
    FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO permisos (codigo,nombre,descripcion) VALUES
('tickets.comentar','Comentar tickets','Agregar comentarios a tickets visibles');
INSERT IGNORE INTO rol_permiso (rol_id,permiso_id)
SELECT r.id,p.id FROM roles r JOIN permisos p ON p.codigo='tickets.comentar';
