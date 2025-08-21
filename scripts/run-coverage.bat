@echo off
REM Script para ejecutar análisis de cobertura con JaCoCo
REM Autor: Spring Boot Test Concepts
REM Fecha: %date%

echo 🔍 INICIANDO ANÁLISIS DE COBERTURA CON JACOCO
echo ================================================

REM Verificar que estamos en el directorio correcto
if not exist "pom.xml" (
    echo ❌ Error: No se encontró pom.xml. Ejecuta este script desde el directorio raíz del proyecto.
    pause
    exit /b 1
)

REM Limpiar y compilar el proyecto
echo 📦 Limpiando y compilando el proyecto...
call mvnw clean compile

if %errorlevel% neq 0 (
    echo ❌ Error en la compilación. Revisa los errores antes de continuar.
    pause
    exit /b 1
)

REM Ejecutar tests con coverage
echo 🧪 Ejecutando tests con cobertura...
call mvnw test jacoco:report

if %errorlevel% neq 0 (
    echo ❌ Error en la ejecución de tests. Revisa los errores antes de continuar.
    pause
    exit /b 1
)

REM Verificar cobertura mínima
echo ✅ Verificando cobertura mínima...
call mvnw jacoco:check

if %errorlevel% neq 0 (
    echo ⚠️  La cobertura no cumple con los requisitos mínimos.
    echo    - Líneas: mínimo 80%%
    echo    - Ramas: mínimo 70%%
    echo    - Métodos: mínimo 85%%
    echo    - Clases: mínimo 90%%
) else (
    echo 🎉 ¡Cobertura exitosa! Todos los requisitos se cumplen.
)

REM Mostrar ubicación de reportes
echo.
echo 📊 REPORTES DE COBERTURA GENERADOS:
echo =====================================
echo 📁 HTML: target\coverage-reports\jacoco-html\index.html
echo 📁 XML:  target\coverage-reports\jacoco.xml
echo 📁 CSV:  target\coverage-reports\jacoco.csv
echo 📁 Exec: target\coverage-reports\jacoco.exec

REM Abrir reporte HTML si está disponible
if exist "target\coverage-reports\jacoco-html\index.html" (
    echo.
    echo 🌐 ¿Deseas abrir el reporte HTML en tu navegador? (s/n)
    set /p response=
    if /i "%response%"=="s" (
        start target\coverage-reports\jacoco-html\index.html
    )
)

echo.
echo ✅ Análisis de cobertura completado.
echo =====================================
pause
