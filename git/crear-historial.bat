@echo off
REM Crea UN COMMIT POR SEMANA (con su etiqueta semana-NN) usando TU usuario de Git.
REM Ejecutar UNA vez, desde la carpeta raiz del proyecto:   git\crear-historial.bat
REM Despues:  git remote add origin https://github.com/TU_USUARIO/soporteti-pruebas.git
REM           git push -u origin main --tags
if not exist .git git init
git branch -M main

git add -- .gitignore pom.xml README.md git
git commit -q -m "Proyecto base SoporteTI (Maven multimodulo)"

git add -- docs/01-casos-de-prueba.md
git commit -q -m "Semana 02: Fundamentos y diseno de casos de prueba" && git tag -f semana-02
git add -- docs/02-camino-basico.md unitarias/pom.xml unitarias/src/main
git commit -q -m "Semana 03: Camino basico y cobertura de codigo" && git tag -f semana-03
git add -- unitarias/src/test
git commit -q -m "Semana 04: Pruebas unitarias con JUnit 5 (AAA)" && git tag -f semana-04
git add -- postman/SoporteTI.postman_collection.json postman/SoporteTI.postman_environment.json
git commit -q -m "Semana 05: Pruebas de integracion con Postman" && git tag -f semana-05
git add -- postman/ejecutar-newman.bat postman/ejecutar-newman.sh
git commit -q -m "Semana 06: Automatizacion de la API con Newman" && git tag -f semana-06
git add -- xampp automatizacion/pom.xml automatizacion/src/test/java/basedatos selenium-ide
git commit -q -m "Semana 07: SoporteTI en XAMPP (PHP + MySQL) y Selenium IDE" && git tag -f semana-07
git add -- automatizacion/src/test/java/utilidades automatizacion/src/test/java/pruebas/PruebaBase.java automatizacion/src/test/java/pruebas/S07_WebDriverTest.java automatizacion/testng-crossbrowser.xml
git commit -q -m "Semana 08: Selenium WebDriver y cross browser" && git tag -f semana-08
git add -- automatizacion/src/test/java/pruebas/S08_LocalizadoresTest.java
git commit -q -m "Semana 09: Localizadores tradicionales y selectores" && git tag -f semana-09
git add -- automatizacion/src/test/java/pruebas/S09_InteraccionesTest.java
git commit -q -m "Semana 10: Interacciones con elementos web" && git tag -f semana-10
git add -- automatizacion/src/test/java/pruebas/S10_RelativosTest.java
git commit -q -m "Semana 11: Localizadores relativos y Select" && git tag -f semana-11
git add -- automatizacion/src/test/java/pruebas/S11_EsperasTest.java
git commit -q -m "Semana 12: Sincronizacion y esperas" && git tag -f semana-12
git add -- automatizacion/src/test/java/pruebas/S12_ExcepcionesTest.java
git commit -q -m "Semana 13: Manejo de excepciones" && git tag -f semana-13
git add -- automatizacion/src/test/java/pages automatizacion/src/test/java/pruebas/S13_PomTest.java
git commit -q -m "Semana 14: Page Object Model" && git tag -f semana-14
git add -- automatizacion/src/test/java/datos automatizacion/src/test/java/pruebas/S14_CicloDeVidaTest.java automatizacion/src/test/java/pruebas/S14_AsercionesYDatosTest.java automatizacion/testng.xml automatizacion/testng-humo.xml
git commit -q -m "Semana 15: TestNG anotaciones, aserciones y DataProvider" && git tag -f semana-15
git add -- automatizacion/src/test/java/pruebas/S15_ConsultasBdTest.java automatizacion/src/test/java/pruebas/S15_PruebasConBdTest.java automatizacion/src/test/java/pruebas/S15_RegistroBdTest.java
git commit -q -m "Semana 16: Pruebas con base de datos (JDBC y MySQL)" && git tag -f semana-16
git add -- automatizacion/src/test/java/pruebas/S16_ProyectoFinalTest.java automatizacion/testng-final.xml
git commit -q -m "Semana 17: Proyecto final, recorrido completo" && git tag -f semana-17

git log --oneline
pause
