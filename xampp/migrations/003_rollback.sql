-- SoporteTI 3.0 | Reversión de la migración 003 (no toca usuarios ni los datos básicos de tickets).
-- ADVERTENCIA: se pierden los comentarios, el historial, las asignaciones y las fechas de cierre.
USE soporteti;
DROP TABLE IF EXISTS comentarios;
DROP TABLE IF EXISTS historial_ticket;
ALTER TABLE tickets DROP FOREIGN KEY fk_tickets_asignado;
ALTER TABLE tickets DROP INDEX idx_tickets_asignado;
ALTER TABLE tickets DROP COLUMN asignado_a, DROP COLUMN actualizado, DROP COLUMN cerrado_en;
DELETE FROM permisos WHERE codigo = 'tickets.comentar';
