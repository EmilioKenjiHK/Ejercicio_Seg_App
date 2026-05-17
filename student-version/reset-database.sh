#!/bin/bash
# reset-database.sh - Reinicia la base de datos H2 del proyecto New Stafford Hospital

set -e

echo "🔧 Reiniciando base de datos New Stafford Hospital..."

# Detener aplicación si está corriendo
echo "🛑 Deteniendo aplicación si está corriendo..."
pkill -f "new-stafford-hospital" || true
sleep 2

# Eliminar archivos de base de datos H2
echo "🗑️  Eliminando archivos de base de datos..."
rm -f ./data.mv.db ./data.trace.db ./hospital.mv.db ./hospital.trace.db 2>/dev/null || true

# Crear directorio logs si no existe
mkdir -p ./logs

# Reiniciar aplicación
echo "🚀 Iniciando aplicación..."
nohup ./mvnw spring-boot:run > ./logs/startup.log 2>&1 &

echo "⏳ Esperando que la aplicación arranque..."
sleep 10

# Verificar que está corriendo
if curl -s http://localhost:8080/actuator/health | grep -q "UP"; then
    echo "✅ Base de datos reiniciada y aplicación funcionando en http://localhost:8080"
    echo "📋 Credenciales por defecto:"
    echo "   - debug / debug123 (ADMIN)"
    echo "   - admin / Admin@123456 (ADMIN)"
    echo "   - auditor / auditor123 (AUDITOR)"
    echo "   - billing / billing123 (BILLING)"
else
    echo "❌ Error: La aplicación no arrancó correctamente"
    echo "📄 Revisa logs en ./logs/startup.log"
    exit 1
fi