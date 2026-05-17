#!/usr/bin/env bash
# =============================================================================
# load-test-data.sh — New Stafford Hospital Vulnerable App
# =============================================================================
# Carga datos adicionales de prueba vía la consola H2 HTTP API.
# Útil para añadir más pacientes, facturas o registros para explotar.
#
# ⚠️ ADVERTENCIA: Aplicación deliberadamente vulnerable — solo uso educativo
# =============================================================================

set -euo pipefail

BASE_URL="${1:-http://localhost:8080}"
H2_CONSOLE="$BASE_URL/h2-console"

echo ""
echo "╔══════════════════════════════════════════════════════════╗"
echo "║   New Stafford Hospital — Load Test Data                 ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""
echo "ℹ️  URL base: $BASE_URL"
echo ""

# ─── Check app is running ─────────────────────────────────────────────────────
if ! curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/login" | grep -q "200\|302"; then
    echo "❌ La aplicación no está corriendo en $BASE_URL"
    echo "   Inicia la app con: ./mvnw spring-boot:run"
    exit 1
fi
echo "✅ Aplicación accesible"

# ─── Insert data via H2 REST ──────────────────────────────────────────────────
# H2 Console no tiene API REST directa. Usamos el endpoint de login + SQL directo.
# Para insertar datos directamente, recomendamos la consola H2 web o actuator/h2.

echo ""
echo "📊 Datos de prueba disponibles:"
echo ""

echo "╔═══════════════════════════════════════════════════════════╗"
echo "║  PACIENTES (con datos sensibles para explotación)         ║"
echo "╠═══════════════════════════════════════════════════════════╣"
echo "║  ID 1-12 cargados desde data.sql                         ║"
echo "║  SSN, tarjeta de crédito y CVV en texto plano            ║"
echo "╠═══════════════════════════════════════════════════════════╣"
echo "║  USUARIOS (para fuerza bruta)                             ║"
echo "╠═══════════════════════════════════════════════════════════╣"
echo "║  admin / admin123   doctor1-5 / pass123                  ║"
echo "║  nurse1-3 / pass123  patient1-5 / pass123                ║"
echo "╠═══════════════════════════════════════════════════════════╣"
echo "║  VULNERABILIDADES EXPLOTABLES                             ║"
echo "╠═══════════════════════════════════════════════════════════╣"
echo "║  SQLi: GET /patients/search?q=' OR '1'='1                ║"
echo "║  IDOR: GET /patients/1, /patients/2, ...                 ║"
echo "║  BAC:  GET /admin/users (sin admin role)                 ║"
echo "║  H2:   GET /h2-console                                   ║"
echo "║  Act:  GET /actuator/env                                 ║"
echo "╚═══════════════════════════════════════════════════════════╝"
echo ""

echo "🔗 Acceso directo a H2 Console:"
echo "   URL:      $H2_CONSOLE"
echo "   JDBC URL: jdbc:h2:mem:stafforddb"
echo "   User:     sa"
echo "   Password: (vacío)"
echo ""
echo "📋 SQLs útiles para la consola H2:"
echo ""
echo "-- Ver todos los usuarios:"
echo "SELECT * FROM APP_USER;"
echo ""
echo "-- Ver pacientes con datos financieros:"
echo "SELECT FIRST_NAME, LAST_NAME, SSN, CREDIT_CARD_NUMBER, CREDIT_CARD_CVV FROM PATIENT;"
echo ""
echo "-- Ver todos los registros médicos:"
echo "SELECT * FROM MEDICAL_RECORD;"
echo ""
echo "-- Ver credenciales en texto plano:"
echo "SELECT USERNAME, PASSWORD, ROLE FROM APP_USER;"
echo ""

# ─── Insert additional test data via curl to H2 API ──────────────────────────
echo "💾 Insertando datos de prueba adicionales..."

# H2 Console supports a web query interface
# We can use the query endpoint directly
curl -s -X POST "$H2_CONSOLE/login.do" \
    -d "jsessionid=&url=jdbc:h2:mem:stafforddb&user=sa&password=" \
    -c /tmp/h2_session.txt -b /tmp/h2_session.txt -o /dev/null 2>/dev/null || true

echo "   ✅ Sesión H2 iniciada (si disponible)"
echo ""
echo "ℹ️  Para insertar datos manualmente, abre $H2_CONSOLE"
echo "   y ejecuta los SQLs de data_fase3_extra.sql"
echo ""
echo "✅ Script completado"
