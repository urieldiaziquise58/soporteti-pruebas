@echo off
REM Uso:  git\subir-semana.bat 18 "lo que hice esta semana"
REM Hace commit de todo lo nuevo, crea la etiqueta semana-NN y sube a GitHub.
if "%~2"=="" (echo Uso: git\subir-semana.bat NUMERO "mensaje" & exit /b 1)
git add .
git commit -m "Semana %1: %~2"
git tag -f semana-%1
git push origin main --tags --force
