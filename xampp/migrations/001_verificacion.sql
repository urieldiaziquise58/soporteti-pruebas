-- Verificación de la migración 001. Cada consulta indica el resultado esperado.
USE soporteti;
-- 1) Tablas nuevas (esperado: 6 filas)
SELECT table_name FROM information_schema.tables WHERE table_schema='soporteti'
 AND table_name IN ('roles','permisos','rol_permiso','usuario_rol','auditoria','configuracion_sla');
-- 2) Cuentas sin rol RBAC (esperado: 0 filas)
SELECT u.usuario FROM usuarios u LEFT JOIN usuario_rol ur ON ur.usuario_id=u.id WHERE ur.usuario_id IS NULL;
-- 3) Mapeo legado -> RBAC (esperado: ana=ADMIN, luis/rosa/pedro=TECNICO)
SELECT u.usuario, u.rol AS rol_legado, r.codigo AS rol_rbac FROM usuarios u
 JOIN usuario_rol ur ON ur.usuario_id=u.id JOIN roles r ON r.id=ur.rol_id ORDER BY u.id;
-- 4) Permisos por rol (esperado: ADMIN=10, TECNICO=7, SOLICITANTE=2)
SELECT r.codigo, COUNT(*) AS permisos FROM roles r JOIN rol_permiso rp ON rp.rol_id=r.id GROUP BY r.codigo;
-- 5) Índices de tickets (esperado: los 3 idx_tickets_*)
SELECT DISTINCT index_name FROM information_schema.statistics
 WHERE table_schema='soporteti' AND table_name='tickets' AND index_name LIKE 'idx_tickets_%';
-- 6) SLA (esperado: Alta=4, Media=12, Baja=24)
SELECT prioridad, horas_objetivo FROM configuracion_sla ORDER BY horas_objetivo;
