#!/bin/bash

# Script para ejecutar análisis de cobertura con JaCoCo
# Autor: Spring Boot Test Concepts
# Fecha: $(date)

echo "🔍 INICIANDO ANÁLISIS DE COBERTURA CON JACOCO"
echo "================================================"

# Verificar que estamos en el directorio correcto
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: No se encontró pom.xml. Ejecuta este script desde el directorio raíz del proyecto."
    exit 1
fi

# Limpiar y compilar el proyecto
echo "📦 Limpiando y compilando el proyecto..."
./mvn clean compile

if [ $? -ne 0 ]; then
    echo "❌ Error en la compilación. Revisa los errores antes de continuar."
    exit 1
fi

# Ejecutar tests con coverage
echo "🧪 Ejecutando tests con cobertura..."
./mvn test jacoco:report

if [ $? -ne 0 ]; then
    echo "❌ Error en la ejecución de tests. Revisa los errores antes de continuar."
    exit 1
fi

# Verificar cobertura mínima
echo "✅ Verificando cobertura mínima..."
./mvn jacoco:check

if [ $? -ne 0 ]; then
    echo "⚠️  La cobertura no cumple con los requisitos mínimos."
    echo "   - Líneas: mínimo 80%"
    echo "   - Ramas: mínimo 70%"
    echo "   - Métodos: mínimo 85%"
    echo "   - Clases: mínimo 90%"
else
    echo "🎉 ¡Cobertura exitosa! Todos los requisitos se cumplen."
fi

# Mostrar ubicación de reportes
echo ""
echo "📊 REPORTES DE COBERTURA GENERADOS:"
echo "====================================="
echo "📁 HTML: target/coverage-reports/jacoco-html/index.html"
echo "📁 XML:  target/coverage-reports/jacoco.xml"
echo "📁 CSV:  target/coverage-reports/jacoco.csv"
echo "📁 Exec: target/coverage-reports/jacoco.exec"

# Abrir reporte HTML si está disponible
if [ -f "target/coverage-reports/jacoco-html/index.html" ]; then
    echo ""
    echo "🌐 ¿Deseas abrir el reporte HTML en tu navegador? (y/n)"
    read -r response
    if [[ "$response" =~ ^[Yy]$ ]]; then
        if command -v open >/dev/null 2>&1; then
            open target/coverage-reports/jacoco-html/index.html
        elif command -v xdg-open >/dev/null 2>&1; then
            xdg-open target/coverage-reports/jacoco-html/index.html
        else
            echo "💡 Abre manualmente: target/coverage-reports/jacoco-html/index.html"
        fi
    fi
fi

echo ""
echo "✅ Análisis de cobertura completado."
echo "====================================="
