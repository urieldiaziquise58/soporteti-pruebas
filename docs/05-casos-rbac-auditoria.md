# SoporteTI 3.0 — Casos de prueba Fase 1 (RBAC y auditoría)

Ejecutar sobre una base de pruebas con la migración 001 aplicada.

| ID | Área | Prueba | Resultado esperado |
|---|---|---|---|
| RBAC-01 | Migración | Ejecutar 001 dos veces | Sin errores; sin filas duplicadas |
| RBAC-02 | Migración | Contar usuarios y tickets antes y después | Cantidades iguales |
| RBAC-03 | Roles | Cuentas demo | ana=ADMIN; luis, rosa, pedro=TECNICO |
| RBAC-04 | Permisos | Permisos por rol | ADMIN 10, TECNICO 7, SOLICITANTE 2 |
| RBAC-05 | Permisos | Técnico sin `usuarios.gestionar` ni `auditoria.ver` | Permiso ausente |
| RBAC-06 | Índices | `SHOW INDEX FROM tickets` | Existen los 3 `idx_tickets_*` |
| AUD-01 | Auditoría | Login correcto | Fila `login_ok` con el usuario |
| AUD-02 | Auditoría | Clave incorrecta | Fila `login_fallido`; `detalle` sin la clave |
| AUD-03 | Auditoría | Usuario bloqueado (pedro) | Fila `login_bloqueado` |
| AUD-04 | Auditoría | Cerrar sesión | Fila `logout` |
| AUD-05 | Auditoría | Crear ticket desde el formulario | Fila `ticket_creado` con código TK-nnn |
| AUD-06 | Auditoría | Cerrar ticket | Fila `ticket_cerrado` |
| AUD-07 | Auditoría | POST/PATCH/DELETE por API | Filas `ticket_*_api` |
| AUD-08 | Resiliencia | Quitar la migración (rollback) y usar la app | Login y tickets siguen funcionando |
| RBAC-07 | Reversión | Ejecutar `001_rollback.sql` | Tablas 3.0 e índices eliminados; datos 2.0 intactos |

Consulta útil: `SELECT accion, entidad, entidad_id, usuario_id, creado FROM auditoria ORDER BY id DESC LIMIT 20;`
