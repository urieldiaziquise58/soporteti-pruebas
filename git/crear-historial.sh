#!/usr/bin/env bash
# Crea UN COMMIT POR SEMANA (con su etiqueta semana-NN) usando TU usuario de Git.
# Ejecutar UNA vez, desde la carpeta raíz del proyecto:   bash git/crear-historial.sh
# Después:  git remote add origin https://github.com/TU_USUARIO/soporteti-pruebas.git
#           git push -u origin main --tags
set -e
[ -d .git ] || git init
git branch -M main

semana() {            # semana NN "mensaje" ruta1 ruta2 ...
  local num="$1" msg="$2"; shift 2
  git add -- "$@"
  git commit -q -m "Semana $num: $msg"
  git tag -f "semana-$num" >/dev/null
  echo "OK semana $num - $msg"
}

git add -- .gitignore pom.xml README.md git
git commit -q -m "Proyecto base SoporteTI (Maven multimódulo)"
echo "OK proyecto base"

semana 02 "Fundamentos y diseño de casos de prueba"      docs/01-casos-de-prueba.md
semana 03 "Camino básico y cobertura de código"           docs/02-camino-basico.md unitarias/pom.xml unitarias/src/main
semana 04 "Pruebas unitarias con JUnit 5 (AAA)"           unitarias/src/test
semana 05 "Diseño de pruebas de integración con Postman"  postman/SoporteTI.postman_collection.json postman/SoporteTI.postman_environment.json
semana 06 "Automatización de la API con Newman"           postman/ejecutar-newman.bat postman/ejecutar-newman.sh
semana 07 "SoporteTI en XAMPP (PHP + MySQL) y Selenium IDE" xampp automatizacion/pom.xml automatizacion/src/test/java/basedatos selenium-ide
semana 08 "Selenium WebDriver y cross browser"            automatizacion/src/test/java/utilidades automatizacion/src/test/java/pruebas/PruebaBase.java automatizacion/src/test/java/pruebas/S07_WebDriverTest.java automatizacion/testng-crossbrowser.xml
semana 09 "Localizadores tradicionales y selectores"      automatizacion/src/test/java/pruebas/S08_LocalizadoresTest.java
semana 10 "Interacciones con elementos web"               automatizacion/src/test/java/pruebas/S09_InteraccionesTest.java
semana 11 "Localizadores relativos y Select"              automatizacion/src/test/java/pruebas/S10_RelativosTest.java
semana 12 "Sincronización y esperas"                      automatizacion/src/test/java/pruebas/S11_EsperasTest.java
semana 13 "Manejo de excepciones"                         automatizacion/src/test/java/pruebas/S12_ExcepcionesTest.java
semana 14 "Page Object Model"                             automatizacion/src/test/java/pages automatizacion/src/test/java/pruebas/S13_PomTest.java
semana 15 "TestNG: anotaciones, aserciones y DataProvider" automatizacion/src/test/java/datos automatizacion/src/test/java/pruebas/S14_CicloDeVidaTest.java automatizacion/src/test/java/pruebas/S14_AsercionesYDatosTest.java automatizacion/testng.xml automatizacion/testng-humo.xml
semana 16 "Pruebas con base de datos (JDBC y MySQL)"       automatizacion/src/test/java/pruebas/S15_ConsultasBdTest.java automatizacion/src/test/java/pruebas/S15_PruebasConBdTest.java automatizacion/src/test/java/pruebas/S15_RegistroBdTest.java
semana 17 "Proyecto final: recorrido completo"            automatizacion/src/test/java/pruebas/S16_ProyectoFinalTest.java automatizacion/testng-final.xml

echo; git log --oneline
