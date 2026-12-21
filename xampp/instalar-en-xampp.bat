@echo off
REM INSTALACION DESDE CERO: copia la app a XAMPP y recrea la base (BORRA datos previos).
REM Apache y MySQL deben estar encendidos. Si XAMPP no esta en C:\xampp, cambia la ruta.
set XAMPP=C:\xampp
xcopy /E /I /Y "%~dp0soporteti" "%XAMPP%\htdocs\soporteti"
"%XAMPP%\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4 < "%~dp0soporteti.sql"
echo.
echo Listo. Abre http://localhost/soporteti/login.php  (ana / 1234)
pause
