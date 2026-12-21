-- SoporteTI 3.0 | Reversión de la migración 001.
-- Elimina SOLO lo creado por la Fase 1 (RBAC, auditoría, SLA e índices). No toca usuarios ni tickets.
-- ADVERTENCIA: se pierde el contenido de la tabla auditoria.
USE soporteti;
DROP TABLE IF EXISTS rol_permiso;
DROP TABLE IF EXISTS usuario_rol;
DROP TABLE IF EXISTS permisos;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS auditoria;
DROP TABLE IF EXISTS configuracion_sla;
DROP PROCEDURE IF EXISTS sp_soporteti_quitar_indice;
DELIMITER //
CREATE PROCEDURE sp_soporteti_quitar_indice(IN p_indice VARCHAR(64))
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = p_indice) THEN
        SET @ddl = CONCAT('DROP INDEX ', p_indice, ' ON tickets');
        PREPARE s FROM @ddl; EXECUTE s; DEALLOCATE PREPARE s;
    END IF;
END//
DELIMITER ;
CALL sp_soporteti_quitar_indice('idx_tickets_estado_prioridad');
CALL sp_soporteti_quitar_indice('idx_tickets_usuario_fecha');
CALL sp_soporteti_quitar_indice('idx_tickets_categoria');
DROP PROCEDURE sp_soporteti_quitar_indice;
