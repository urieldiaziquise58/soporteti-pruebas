@echo off
REM ACTUALIZACION SEGURA 2.0 -> 3.0: copia el codigo y aplica la migracion incremental.
REM NO recrea la base ni borra datos. Antes hace una copia de seguridad en backup-soporteti-AAAAMMDD.sql
set XAMPP=C:\xampp
set MYSQL=%XAMPP%\mysql\bin
set COPIA=%~dp0backup-soporteti-%date:~-4%%date:~3,2%%date:~0,2%.sql
"%MYSQL%\mysqldump.exe" -u root --default-character-set=utf8mb4 soporteti > "%COPIA%"
if errorlevel 1 ( echo No se pudo crear la copia de seguridad. Cancelado. & pause & exit /b 1 )
echo Copia creada: %COPIA%
xcopy /E /I /Y "%~dp0soporteti" "%XAMPP%\htdocs\soporteti"
"%MYSQL%\mysql.exe" -u root --default-character-set=utf8mb4 < "%~dp0migrations\001_fundacion_rbac_auditoria.sql"
if errorlevel 1 ( echo Fallo la migracion. Restaure con: mysql -u root soporteti ^< "%COPIA%" & pause & exit /b 1 )
"%MYSQL%\mysql.exe" -u root --default-character-set=utf8mb4 < "%~dp0migrations\003_funciones_v3.sql"
if errorlevel 1 ( echo Fallo la migracion 003. Restaure con: mysql -u root soporteti ^< "%COPIA%" & pause & exit /b 1 )
echo Migracion aplicada. Verifique con migrations\001_verificacion.sql
pause
