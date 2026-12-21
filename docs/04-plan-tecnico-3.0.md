# SoporteTI 3.0 — Plan técnico profesional

## Objetivo
Evolucionar SoporteTI sin cambiar el stack: PHP 8.1+, MySQL/MariaDB en XAMPP, Java 21, Maven, JUnit 5, Selenium 4, TestNG, JDBC y Postman/Newman. Arquitectura: **monolito modular** desplegable en XAMPP, sin microservicios.

## Arquitectura objetivo
```text
Navegador -> Presentación PHP/HTML/CSS/JS
          -> Módulos: Identidad y acceso | Mesa de ayuda | Seguimiento | Indicadores | Calidad
          -> Servicios comunes: validación, RBAC (authz.php), auditoría, errores
          -> MySQL / MariaDB
```
La automatización Java sigue como proyecto Maven independiente (navegador + JDBC); Postman/Newman valida el contrato HTTP.

## Matriz de permisos (política inicial, a validar con el responsable)
| Permiso | Administrador | Técnico | Solicitante |
|---|:---:|:---:|:---:|
| dashboard.ver | Sí | Sí | No |
| tickets.ver_todos | Sí | Sí | No |
| tickets.ver_propios / tickets.crear | Sí | Sí | Sí |
| tickets.actualizar / tickets.asignar | Sí | Sí | No |
| usuarios.gestionar / roles.gestionar / auditoria.ver | Sí | No | No |
| testing.ver | Sí | Sí | No |

## Fases
1. **Cimientos (esta entrega):** RBAC, auditoría, SLA, índices, helpers, auditoría de login/logout/registro/tickets, rollback, verificación y pruebas JDBC.
2. **Identidad y permisos:** pantallas de usuarios/roles; reemplazar `$_SESSION['rol']` por `requiere_permiso()`; tickets por propietario; pruebas negativas HTTP 403.
3. **Tickets profesionales:** asignación, comentarios, historial inmutable de estados, adjuntos con lista blanca, reglas de transición.
4. **Dashboard y SLA:** KPIs, distribución, tiempos de respuesta/resolución, vencidos, filtros por fecha.
5. **Centro de calidad:** JUnit, Selenium+TestNG, JDBC, Newman, reportes HTML/XML y evidencias.
6. **Rendimiento y endurecimiento:** JMeter (p50/p95, errores, throughput), seguridad controlada, respaldo y restauración.
7. **Cierre:** manuales, ER, matriz de trazabilidad, instalación limpia y demo.

## Convenciones
PHP con consultas preparadas y escape de salida · InnoDB con claves foráneas · API JSON con códigos HTTP correctos · auditoría sin secretos · base exclusiva para testing · Git con `main`/`develop`/`feature/*`.

## Hallazgos de seguridad a resolver en Fase 2
Detectados al revisar el código 2.0; no se cambiaron en la Fase 1 para no romper las pruebas existentes:
- **Auto-registro como Técnico:** `registro.php` crea cuentas con rol «Técnico». Debe pasar a «Solicitante».
- **`panel.php` muestra todos los tickets y permite cerrar cualquiera** a cualquier usuario autenticado (sin `tickets.actualizar` ni propiedad).
- **`api/tickets.php`** usa una sola API-key compartida y asigna `usuario_id = 1` fijo a los tickets creados; no hay identidad por llamada.
- **Sin límite de intentos de login** (fuerza bruta): la auditoría `login_fallido` ya permite detectarlo; falta bloqueo temporal.
- Las pruebas S15 asumen 8 tickets/4 usuarios: las pruebas que crean datos deben aislarse en una base de testing.

## Instalación Fase 1
**Instalación nueva:** `xampp/instalar-en-xampp.bat` (recrea la base y aplica la migración).
**Actualizar sin perder datos:** `xampp/actualizar-a-3.0.bat` (o `.sh`): hace copia de seguridad, copia el código y aplica `migrations/001_fundacion_rbac_auditoria.sql`.
**Verificar:** `migrations/001_verificacion.sql` (resultados esperados en comentarios) y `mvn -f automatizacion/pom.xml test -DsuiteXmlFile=testng-v3.xml`.
**Revertir:** `migrations/001_rollback.sql` (borra solo lo agregado por la Fase 1).

## Criterios de aceptación
- La migración se puede ejecutar dos veces sin error y no elimina usuarios ni tickets.
- Las cuentas demo reciben el rol RBAC equivalente (ana=ADMIN; luis, rosa, pedro=TECNICO).
- ADMIN 10 permisos, TECNICO 7, SOLICITANTE 2.
- Login ok/fallido/bloqueado, logout, registro, creación y cierre de tickets generan filas en `auditoria`.
- Si la migración no está aplicada, la aplicación sigue funcionando (la auditoría falla abierto, RBAC falla cerrado).
