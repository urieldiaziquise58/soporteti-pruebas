# Sesión 1 – Fundamentos y diseño de casos de prueba

**Sistema bajo prueba:** SoporteTI, mesa de ayuda para registrar y atender tickets de soporte técnico. Es una aplicación **PHP + MySQL que corre en XAMPP** (`xampp/soporteti`, base `soporteti`).
**Usuarios de prueba:** `ana / 1234` (Administrador), `luis / abcd` y `rosa / r2026` (Técnicos), `pedro / 0000` (bloqueado).

## 1. QA, QC y Testing (en este proyecto)

| Concepto | Qué significa aquí |
|---|---|
| **QA** (aseguramiento de la calidad) | Definir *cómo* se trabaja: requerimientos con criterios de aceptación, Page Object Model, suites de humo y regresión, revisión del reporte. |
| **QC** (control de la calidad) | Verificar el producto: ejecutar las pruebas y revisar que cada criterio de aceptación se cumpla. |
| **Testing** | Las pruebas concretas: unitarias (JUnit), de API (Postman) y funcionales (Selenium + TestNG). |

## 2. Pirámide de pruebas del proyecto

| Nivel | Herramienta | Dónde está | Sesión |
|---|---|---|---|
| Unitarias (caja blanca) | JUnit 5 + JaCoCo | `unitarias/` | 2 y 3 |
| Integración / API | Postman + Newman sobre `http://localhost/soporteti/api` | `postman/` | 4 y 5 |
| Funcionales de interfaz + base de datos | Selenium IDE, WebDriver, TestNG y JDBC (MySQL) | `selenium-ide/`, `automatizacion/` | 6 – 16 |

## 3. Requerimientos y criterios de aceptación

| ID | Requerimiento | Criterio de aceptación |
|---|---|---|
| RF-01 | Iniciar sesión | Con usuario y clave correctos se entra al panel; con datos incorrectos, vacíos o de un usuario bloqueado se muestra el mensaje de error correspondiente. |
| RF-02 | Control de acceso | Sin sesión, el panel devuelve al login. Solo el Administrador ve la sección *Administración*. |
| RF-03 | Resumen del panel | El resumen llega de la API (tarda 1.5 s) y muestra el total de tickets y cuántos hay abiertos, en proceso y cerrados. |
| RF-04 | Buscar y filtrar tickets | La búsqueda no distingue mayúsculas y muestra «N tickets encontrados». El filtro por estado coincide con la base de datos. |
| RF-05 | Cerrar un ticket | Pide confirmación; si se acepta, el ticket pasa a *Cerrado* **en la base de datos** y su botón se deshabilita. |
| RF-06 | Registrar un ticket | El botón *Guardar* se habilita con 5 o más caracteres en el título. La descripción es obligatoria. El ticket se guarda en MySQL con un código TK-nnn. |
| RF-07 | Generar reporte | La API tarda 2 s y aparece «Reporte listo». |
| RF-08 | Integridad de datos | Lo que muestra la pantalla coincide con la base de datos y lo que se hace en pantalla queda guardado. |
| RF-09 | Crear una cuenta | Se crea un usuario Técnico en la base de datos; no se permiten campos vacíos ni usuarios repetidos. |
| RF-10 | API de tickets | La API REST lista, consulta, crea, actualiza y elimina tickets con los códigos HTTP correctos (200, 201, 400, 404). |

## 4. Casos de prueba

Técnicas usadas: partición de equivalencia, valores límite y tabla de decisión (login).

| ID | Req. | Caso | Datos de entrada | Resultado esperado | Prior. | Automatizado en |
|---|---|---|---|---|---|---|
| CP-01 | RF-01 | Login correcto | ana / 1234 | Panel con «Bienvenido(a), Ana Quispe» | Alta | `S13_PomTest.loginCorrecto` |
| CP-02 | RF-01 | Clave incorrecta | ana / 9999 | «Usuario o clave incorrectos» | Alta | `S14_AsercionesYDatosTest.loginInvalido` |
| CP-03 | RF-01 | Usuario inexistente | maria / 1234 | «Usuario o clave incorrectos» | Media | `S15_PruebasConBdTest.loginInvalidoDesdeBd` |
| CP-04 | RF-01 | Campos vacíos | (vacío) / (vacío) | «Ingrese usuario y clave» | Media | `S13_PomTest.loginVacio` |
| CP-05 | RF-01 | Usuario sin clave | ana / (vacío) | «Ingrese usuario y clave» | Media | `S14_AsercionesYDatosTest.loginInvalido` |
| CP-06 | RF-01 | Usuario bloqueado | pedro / 0000 | «Usuario bloqueado» | Alta | `S13_PomTest.usuarioBloqueado` |
| CP-07 | RF-02 | Acceso al panel sin sesión | abrir `panel.php` | Se muestra el login | Alta | `S13_PomTest.accesoSinSesion` |
| CP-08 | RF-02 | Permisos por rol | ana y luis | Solo Ana ve *Administración* | Media | `S13_PomTest.permisosPorRol` |
| CP-09 | RF-03 | Resumen de tickets | ana | «Resumen cargado: 8 tickets (4 abiertos, 2 en proceso, 2 cerrados)» | Media | `S11_EsperasTest.esperaExplicita` |
| CP-10 | RF-04 | Buscar «wifi» | wifi / WIFI | 1 ticket encontrado | Alta | `S14_AsercionesYDatosTest.buscar` |
| CP-11 | RF-04 | Buscar sin resultados | xyz | «0 tickets encontrados» | Media | `S14_AsercionesYDatosTest.buscar` |
| CP-12 | RF-04 | Filtrar por estado | Abierto, En proceso, Cerrado | Filas = tickets de ese estado en la BD | Media | `S15_PruebasConBdTest.filtroCoincideConBd` |
| CP-13 | RF-05 | Cancelar el cierre | TK-001, Cancelar | Sigue «Abierto» | Media | `S13_PomTest.cerrarTicket` |
| CP-14 | RF-05 | Confirmar el cierre | TK-001, Aceptar | «Cerrado», botón deshabilitado y cambio en la BD | Alta | `S15_PruebasConBdTest.cierreSeGuardaEnLaBd` |
| CP-15 | RF-06 | Título corto | «Abc» (3 letras) | *Guardar* deshabilitado | Media | `S09_InteraccionesTest.botonSeHabilita` |
| CP-16 | RF-06 | Descripción vacía | título válido | «La descripción es obligatoria» | Media | `S13_PomTest.descripcionObligatoria` |
| CP-17 | RF-06 | Registrar ticket urgente | Impresora atascada, Alta, urgente | «Ticket registrado: Impresora atascada (Alta - URGENTE)» | Alta | `S13_PomTest.registrarTicket` |
| CP-18 | RF-06 | El ticket queda en la BD | Mouse no responde | La fila existe en MySQL con sus datos | Alta | `S15_PruebasConBdTest.ticketSeGuardaEnLaBd` |
| CP-19 | RF-07 | Generar reporte | clic en el botón | «Reporte listo» a los 2 s | Baja | `S16_ProyectoFinalTest.paso7Reporte` |
| CP-20 | RF-08 | Pantalla = base de datos | ana | Totales iguales a los de la BD | Alta | `S15_PruebasConBdTest.resumenCoincideConBd` |
| CP-21 | RF-09 | Registrar usuarios válidos | 2 cuentas nuevas | Mensaje en pantalla y usuario en la BD | Alta | `S15_RegistroBdTest.registrosValidos` |
| CP-22 | RF-09 | Registros inválidos | sin nombre, sin usuario, sin clave, usuario repetido | Error en pantalla y la BD no cambia | Alta | `S15_RegistroBdTest.registrosInvalidos` |
| CP-23 | RF-10 | API: listar, crear, actualizar, eliminar | JSON | 200 / 201 / 404 según el caso | Alta | `postman/SoporteTI.postman_collection.json` |
| CP-24 | todos | Recorrido completo | ana | Los 8 pasos del flujo pasan | Alta | `S16_ProyectoFinalTest` |

## 5. Qué se automatiza y qué no

Se automatiza todo lo que se repite en cada versión (login, búsqueda, cierre, registro). No se automatiza la revisión visual de colores y estilos: se hace a mano.
