# Makefile para New Stafford Hospital Vulnerable App

.PHONY: help run build test check clean reset deploy

help:
	@echo "🏥 New Stafford Hospital - Comandos disponibles:"
	@echo ""
	@echo "  run        - Inicia la aplicación (localhost:8080)"
	@echo "  build      - Compila y empaqueta la aplicación"
	@echo "  test       - Ejecuta tests de vulnerabilidades"
	@echo "  check      - Verifica que vulnerabilidades están activas"
	@echo "  clean      - Limpia archivos generados"
	@echo "  reset      - Reinicia base de datos y aplicación"
	@echo "  deploy     - Despliega con Docker"
	@echo "  docs       - Genera documentación"
	@echo ""

run:
	@echo "🚀 Iniciando New Stafford Hospital..."
	./mvnw spring-boot:run

build:
	@echo "🔨 Compilando aplicación..."
	./mvnw clean package

test:
	@echo "🧪 Ejecutando tests de vulnerabilidades..."
	./mvnw test
	@echo "✅ Tests completados"

check:
	@echo "🔍 Verificando vulnerabilidades..."
	./check-vulnerabilities.sh

clean:
	@echo "🧹 Limpiando archivos..."
	./mvnw clean
	rm -f data.mv.db data.trace.db
	rm -rf logs/
	rm -rf target/

reset:
	@echo "🔄 Reiniciando base de datos..."
	./reset-database.sh

deploy:
	@echo "🐳 Construyendo imagen Docker..."
	docker build -t new-stafford-hospital .
	@echo "🚀 Ejecutando contenedor..."
	docker run -d -p 5002:8080 --name new-stafford-hospital new-stafford-hospital
	@echo "✅ Desplegado en http://localhost:5002"

docs:
	@echo "📚 Generando documentación..."
	@echo "Documentación disponible en:"
	@echo "  - README.md              - Información general"
	@echo "  - docs/VULNERABILITIES.md - 21+ vulnerabilidades"
	@echo "  - docs/EXPLOITATION_GUIDE.md - Guía de explotación"
	@echo "  - docs/SOLUTIONS.md      - Soluciones y mitigaciones"
	@echo "  - ARCHITECTURE.md        - Arquitectura técnica"
	@echo "  - SETUP.md               - Guía de configuración"

# Comando especial para demostraciones
demo:
	@echo "🎬 Iniciando demostración de vulnerabilidades..."
	@echo "1. SQL Injection: http://localhost:8080/patients/search?q=' OR '1'='1"
	@echo "2. IDOR: http://localhost:8080/medical-records/1"
	@echo "3. Actuator: http://localhost:8080/actuator/env"
	@echo "4. H2 Console: http://localhost:8080/h2-console"
	@echo "5. Login: debug/debug123"
	@echo ""
	@echo "⚠️  ADVERTENCIA: Solo para entorno educativo"