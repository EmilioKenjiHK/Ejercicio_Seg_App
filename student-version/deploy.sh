#!/bin/bash
# deploy.sh - Despliega New Stafford Hospital (versión para estudiantes)
set -e

echo "🚀 Desplegando New Stafford Hospital (versión estudiantes)..."

# Variables
IMAGE_NAME="new-stafford-hospital-student"
CONTAINER_NAME="new-stafford-hospital"
PORT="5002"
APP_PORT="8080"

# 1. Verificar Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker no está instalado"
    exit 1
fi

# 2. Limpiar y forzar recompilación
echo "🧹 Limpiando build anterior..."
# Opción A: Si Maven está disponible, hacer clean
if command -v mvn &> /dev/null; then
    echo "📦 Ejecutando mvn clean..."
    mvn clean
else
    echo "⚠️  Maven no disponible, Docker hará clean build"
fi

# 3. Construir imagen SIN cache para forzar recompilación
echo "📦 Construyendo imagen Docker (sin cache)..."
docker build --no-cache -t $IMAGE_NAME:latest .

# 4. Detener y eliminar contenedor anterior si existe
echo "🛑 Deteniendo contenedor anterior..."
docker stop $CONTAINER_NAME 2>/dev/null || true
docker rm $CONTAINER_NAME 2>/dev/null || true

# 5. Desplegar nuevo contenedor
echo "🚀 Desplegando contenedor..."
docker run -d \
  --name $CONTAINER_NAME \
  -p $PORT:$APP_PORT \
  $IMAGE_NAME:latest

# 6. Esperar que arranque
echo "⏳ Esperando arranque (5s)..."
sleep 5

# 7. Verificar
echo "🔍 Verificando despliegue..."
if docker ps --filter "name=$CONTAINER_NAME" --format "table {{.Names}}\t{{.Status}}" | grep -q "$CONTAINER_NAME"; then
    echo "✅ Contenedor en ejecución"
else
    echo "❌ Contenedor no está corriendo"
    exit 1
fi

# 8. Verificar salud
HEALTH_CHECK="http://localhost:$PORT/actuator/health"
if command -v curl &> /dev/null; then
    echo "🏥 Verificando salud..."
    if curl -s $HEALTH_CHECK | grep -q '"status":"UP"'; then
        echo "✅ Aplicación saludable"
    else
        echo "⚠️  Salud no verificada (puede necesitar más tiempo)"
    fi
fi

# 9. Mostrar información
echo ""
echo "========================================"
echo "✅ DESPLIEGUE COMPLETADO"
echo "========================================"
echo "📱 Aplicación: http://localhost:$PORT"
echo "📱 Aplicación (red): http://192.168.2.144:$PORT"
echo "🏥 Health check: http://localhost:$PORT/actuator/health"
echo "🐳 Contenedor: $CONTAINER_NAME"
echo "🖼️  Imagen: $IMAGE_NAME:latest"
echo "========================================"
echo ""
echo "📋 Comandos útiles:"
echo "   Ver logs: docker logs -f $CONTAINER_NAME"
echo "   Detener: docker stop $CONTAINER_NAME"
echo "   Eliminar: docker rm $CONTAINER_NAME"
echo "   Reiniciar: ./deploy.sh"
echo ""