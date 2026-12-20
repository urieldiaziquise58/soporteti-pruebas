# SoporteTI 2.0 — Testing y Automatización de Pruebas Funcionales

IESTP «Manuel Núñez Butrón» · Desarrollo de Sistemas de Información · 2026-II

SoporteTI es una mesa de ayuda para registrar y gestionar tickets. Mantiene la arquitectura original: **PHP + MySQL en XAMPP**, **JUnit 5**, **Selenium 4 + TestNG**, **JDBC**, **Postman/Newman**, **Selenium IDE** y Git. Esta versión refuerza la seguridad y la repetibilidad de las pruebas sin migrar de tecnología.

## Requisitos

- XAMPP con Apache, MySQL/MariaDB y PHP 8.1 o superior (extensiones `mysqli`, `mbstring` y `json`).
- JDK 21, IntelliJ IDEA y Maven 3.9+.
- Chrome o Firefox para Selenium. Selenium Manager gestiona el driver cuando hay conexión.
- Opcional: Node.js, Newman y Postman.

## 1. Instalar en XAMPP

1. Inicie Apache y MySQL desde XAMPP Control Panel.
2. Ejecute `xampp/instalar-en-xampp.bat` (si XAMPP no está en `C:\xampp`, edite la variable `XAMPP` dentro del BAT).
3. Abra `http://localhost/soporteti/login.php`.
4. Credenciales iniciales:

| Usuario | Clave | Rol |
|---|---|---|
| ana | 1234 | Administrador |
| luis | abcd | Técnico |
| rosa | r2026 | Técnico |
| pedro | 0000 | Técnico bloqueado |

Las claves se guardan en **texto simple** (modo laboratorio, para facilitar las pruebas JDBC y el uso en phpMyAdmin). Son datos ficticios; no use este modo en un sistema real. Si ya tiene la base creada, ejecute `xampp/migrations/002_claves_simples.sql`.

> **Atención:** `xampp/soporteti.sql` recrea la base `soporteti` y elimina sus datos anteriores. Exporte una copia desde phpMyAdmin antes de volver a importarlo si necesita conservar información.

## 2. Configuración local

La configuración predeterminada está en `xampp/soporteti/config.php` (XAMPP típico: `127.0.0.1`, puerto `3306`, usuario `root` sin contraseña). Para personalizarla, cree `xampp/soporteti/config.local.php` devolviendo un array con los mismos campos:

```php
<?php
return [
    'db_host' => '127.0.0.1',
    'db_port' => 3306,
    'db_name' => 'soporteti',
    'db_user' => 'root',
    'db_pass' => '',
    'api_key' => 'reemplace-por-una-clave-larga-y-aleatoria',
];
```

`config.local.php` está excluido de Git. También se admiten variables `SOPORTETI_DB_HOST`, `SOPORTETI_DB_PORT`, `SOPORTETI_DB_NAME`, `SOPORTETI_DB_USER`, `SOPORTETI_DB_PASS` y `SOPORTETI_API_KEY`. En despliegues reales, no use root ni la clave de demostración: cree un usuario MySQL con permisos mínimos y una clave API aleatoria mediante variables de entorno.

## 3. Seguridad incorporada

- Claves en texto simple en modo laboratorio (el login aún acepta hashes `$2y$` de cuentas antiguas).
- Regeneración del ID de sesión después del login; cookies `HttpOnly`, `SameSite=Lax` y `Secure` cuando HTTPS está activo.
- Validación CSRF en formularios que modifican datos.
- Consultas preparadas, escape HTML de salida y validaciones de longitud/listas permitidas.
- Cierre de sesión que invalida la sesión y elimina la cookie.
- API REST de tickets protegida mediante cabecera `X-API-Key`; respuestas JSON con códigos HTTP adecuados.
- Los endpoints de resumen y reporte requieren una sesión iniciada.

La API-key incluida en el entorno Postman es una clave **solo para laboratorio local**. Cámbiela antes de publicar el servicio. No habilite CORS abierto ni exponga XAMPP directamente a Internet.

## 4. API y Postman/Newman

Importe `postman/SoporteTI.postman_collection.json` y `postman/SoporteTI.postman_environment.json`. Seleccione el entorno **SoporteTI - XAMPP local** y ejecute la colección. La variable `apiKey` debe coincidir con `api_key` en la configuración PHP.

Rutas principales:

- `GET api/tickets.php` — listar tickets.
- `GET api/tickets.php?id=1` — consultar uno.
- `POST api/tickets.php` — crear JSON.
- `PUT api/tickets.php?id=1` — actualizar título, prioridad y estado.
- `PATCH api/tickets.php?id=1` — actualizar estado.
- `DELETE api/tickets.php?id=1` — eliminar.

Todas las llamadas a `tickets.php` requieren `X-API-Key`. Los endpoints `resumen.php` y `reporte.php` usan la sesión web iniciada. El script `postman/ejecutar-newman.bat` necesita Newman instalado (`npm install -g newman`).

## 5. Pruebas automatizadas

Abra la carpeta raíz (donde está el `pom.xml`) en IntelliJ y espere a que Maven descargue dependencias.

Desde `automatizacion/`:

```bash
mvn test
mvn test -Dsuite=testng-humo.xml
mvn test -Dsuite=testng-crossbrowser.xml
mvn test -Dsuite=testng-final.xml
mvn test -Dnavegador=chrome
```

Si Apache usa otro puerto/base URL:

```bash
mvn test -Dbase.url=http://localhost:8080/soporteti/
```

Pruebas unitarias y cobertura: desde `unitarias/`, ejecute `mvn test`; el informe JaCoCo se genera en `target/site/jacoco/index.html`.

Configuración JDBC: `BaseDatos.java` admite `-Dbd.url`, `-Dbd.usuario`, `-Dbd.clave` o variables `SOPORTETI_JDBC_URL`, `SOPORTETI_DB_USER`, `SOPORTETI_DB_PASS`.

Informes TestNG: `automatizacion/target/surefire-reports/`. Capturas de fallos: `automatizacion/capturas/`.

## 6. Aislamiento de datos de prueba

`ConsultasBD.restaurarDatosIniciales()` restaura los tickets semilla por sus códigos `TK-001` a `TK-008`, no por IDs autoincrementales. Elimina los tickets de prueba y usuarios no pertenecientes al conjunto semilla. Se ejecuta después de cada prueba Selenium y al finalizar el recorrido final.

**Importante:** la limpieza automatizada opera sobre la base configurada. Use exclusivamente una base de datos de pruebas; nunca apunte las pruebas a una base de producción o con datos reales.

## 7. Estructura

```text
pom.xml                      proyecto padre (2 módulos)
xampp/                       aplicación PHP, SQL e instalador
  soporteti/                 páginas, API y configuración local
unitarias/                   JUnit 5 + JaCoCo
automatizacion/              Selenium + TestNG + JDBC
postman/                     colección, entorno y scripts Newman
selenium-ide/                proyecto Selenium IDE
docs/                        casos de prueba y camino básico
git/                         scripts de historial y entregas
```

## 8. GitHub

Use `git/crear-historial.bat` en Windows o `bash git/crear-historial.sh` en Git Bash. Configure el remoto del repositorio y suba la rama `main`. Nunca agregue `config.local.php`, claves reales, datos personales ni credenciales de producción.

## 9. Diagnóstico rápido

| Síntoma | Qué revisar |
|---|---|
| No conecta a MySQL | Servicio MySQL activo, puerto y credenciales en `config.php` o `config.local.php`. |
| Login no acepta la clave | Importe el SQL 2.0; las claves semilla se verifican como hashes. |
| API devuelve 401 | Cabecera `X-API-Key` y variable `apiKey` coincidentes. |
| Resumen/reporte devuelve 401 | Inicie sesión en el navegador; estos endpoints usan sesión. |
| Error CSRF | Recargue el formulario para obtener un token vigente. |
| Selenium no encuentra elementos | Confirme URL, Apache activo, navegador instalado y revise las capturas. |
| Conteos distintos | Ejecute la limpieza de pruebas o importe el SQL después de respaldar los datos. |

## Cambios de la versión 2.0

Se reforzaron autenticación, sesiones, formularios, validación de datos, API, configuración y limpieza de pruebas. Se conservó el stack PHP/MySQL/XAMPP y el conjunto Maven con JUnit, Selenium y TestNG.


## SoporteTI 3.0 — Fase 1 (RBAC, auditoría y SLA)

Plan completo en `docs/04-plan-tecnico-3.0.md`; casos de prueba en `docs/05-casos-rbac-auditoria.md`.

- **Instalación nueva:** `xampp/instalar-en-xampp.bat` (recrea la base).
- **Actualizar una instalación 2.0 sin perder datos:** `xampp/actualizar-a-3.0.bat` o `.sh` (hacen copia de seguridad y aplican `xampp/migrations/001_fundacion_rbac_auditoria.sql`). **No** vuelva a importar `soporteti.sql`: borra los datos.
- **Verificar:** `xampp/migrations/001_verificacion.sql` y la suite `automatizacion/testng-v3.xml` (clase `S17_RbacAuditoriaTest`).
- **Revertir:** `xampp/migrations/001_rollback.sql`.
- Nuevos helpers en `xampp/soporteti/authz.php`: `tiene_permiso()`, `requiere_permiso()`, `auditar()`, `sincronizar_rol_rbac()`.
- La interfaz aún usa las comprobaciones de rol 2.0; el cambio completo a permisos RBAC es la Fase 2.

## Instalación desde cero (recomendada)
1. Encienda Apache y MySQL en XAMPP.
2. Opción A: ejecute `xampp/instalar-en-xampp.bat`. Opción B (manual): copie `xampp/soporteti` a `C:\xampp\htdocs\soporteti` e importe `xampp/soporteti.sql` en phpMyAdmin (pestaña Importar).
3. Abra `http://localhost/soporteti/login.php` e ingrese con `ana` / `1234`.

`soporteti.sql` ya incluye todo lo de la versión 3.0 (roles, permisos, auditoría, SLA e índices) y las claves en texto simple. Las carpetas `migrations/` solo sirven para actualizar una base antigua.
