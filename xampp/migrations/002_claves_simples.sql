-- SoporteTI | Claves en texto simple para laboratorio (como BiblioTech).
-- Cambia solo las 4 cuentas de demostración. No borra nada. Ejecutar en phpMyAdmin sobre la base soporteti.
USE soporteti;
UPDATE usuarios SET clave = '1234'  WHERE usuario = 'ana';
UPDATE usuarios SET clave = 'abcd'  WHERE usuario = 'luis';
UPDATE usuarios SET clave = 'r2026' WHERE usuario = 'rosa';
UPDATE usuarios SET clave = '0000'  WHERE usuario = 'pedro';
