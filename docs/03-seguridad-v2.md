# SoporteTI 2.0 — Casos de prueba de seguridad

Estos casos complementan `01-casos-de-prueba.md`. Ejecutarlos únicamente en la instalación local de pruebas.

| ID | Área | Prueba | Resultado esperado |
|---|---|---|---|
| SEC-01 | Login | Iniciar sesión con clave correcta | Acceso permitido y regeneración de sesión |
| SEC-02 | Login | Iniciar sesión con clave incorrecta | Mensaje genérico, sin revelar si el usuario existe |
| SEC-03 | Login | Iniciar sesión con usuario bloqueado | Acceso rechazado |
| SEC-04 | Registro | Crear usuario con clave menor de 8 caracteres | Validación y no inserción |
| SEC-05 | Registro | Crear usuario con nombre de usuario fuera del patrón | Validación y no inserción |
| SEC-06 | CSRF | Enviar formulario sin token o con token alterado | HTTP 403 / rechazo de la operación |
| SEC-07 | API | Consultar tickets sin `X-API-Key` | HTTP 401 |
| SEC-08 | API | Enviar una clave API incorrecta | HTTP 401 |
| SEC-09 | API | Enviar categoría o prioridad no permitida | HTTP 400 |
| SEC-10 | Sesión | Consultar resumen sin iniciar sesión | HTTP 401 |
| SEC-11 | XSS | Introducir etiquetas HTML en título/nombre | La salida se muestra escapada, no se ejecuta |
| SEC-12 | SQLi | Introducir comillas y operadores SQL en búsquedas | Se trata como dato, sin alterar la consulta |

## Observaciones

- Las claves están en texto simple (modo laboratorio): se puede comparar `usuarios.clave` directamente con la clave digitada.
- La API de tickets utiliza una API-key de laboratorio. La clave de ejemplo no es adecuada para producción.
- La limpieza automatizada debe ejecutarse solo sobre una base de datos descartable.
- La recuperación de contraseña real, el envío de correo, el control granular de roles y el registro de auditoría quedan fuera del alcance de esta entrega local.
