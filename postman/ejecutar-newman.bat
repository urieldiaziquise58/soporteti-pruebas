@echo off
REM Sesión 5: ejecuta la colección con Newman (necesita Node.js: https://nodejs.org)
REM Primera vez:  npm install -g newman
newman run postman\SoporteTI.postman_collection.json -e postman\SoporteTI.postman_environment.json -r cli,json --reporter-json-export postman\resultados.json
pause
