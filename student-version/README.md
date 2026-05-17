# New Stafford Hospital - Sistema de Gestión Hospitalaria

Aplicación Spring Boot para la gestión de un hospital, incluyendo:
- Gestión de pacientes, doctores y citas
- Historiales médicos electrónicos
- Facturación y pagos
- Sistema de autenticación y autorización

## 🚀 Instalación Rápida

### Prerrequisitos:
- Java 17 o superior
- Maven 3.8+

### Ejecutar:
```bash
# Clonar repositorio
git clone <repo-url>
cd new-stafford-hospital

# Compilar y ejecutar
mvn clean spring-boot:run

# O construir JAR
mvn clean package
java -jar target/new-stafford-hospital-1.0.0.jar
```

### Acceder:
- **Aplicación:** http://localhost:8080
- **Credenciales de prueba:**
  - admin / admin123
  - doctor / doctor123
  - nurse / nurse123
  - patient / patient123

## 📋 Características

### Gestión de Pacientes
- Registro y actualización de información
- Historial médico completo
- Citas programadas
- Facturación integrada

### Gestión Médica
- Panel para doctores
- Prescripciones y diagnósticos
- Resultados de laboratorio
- Imágenes médicas

### Administración
- Gestión de usuarios
- Reportes y estadísticas
- Configuración del sistema
- Monitoreo de performance

## 🏗️ Arquitectura

- **Backend:** Spring Boot 3.1.5
- **Base de datos:** H2 (memoria) / PostgreSQL (producción)
- **Frontend:** Thymeleaf + Bootstrap 5
- **Seguridad:** Spring Security
- **Monitoreo:** Spring Boot Actuator

## 🔧 Desarrollo

### Estructura del proyecto:
```
src/
├── main/
│   ├── java/com/hospital/stafford/
│   │   ├── config/      # Configuraciones
│   │   ├── controller/  # Controladores REST
│   │   ├── model/       # Entidades JPA
│   │   ├── repository/  # Repositorios Spring Data
│   │   ├── service/     # Lógica de negocio
│   │   └── NewStaffordHospitalApplication.java
│   └── resources/
│       ├── static/      # CSS, JS, imágenes
│       ├── templates/   # Vistas Thymeleaf
│       └── application.properties
```

### Base de datos:
La aplicación usa H2 en memoria por defecto. Los datos se cargan desde `data.sql` al iniciar.

Para producción, configurar PostgreSQL en `application-prod.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hospital
spring.datasource.username=hospital
spring.datasource.password=secret
```

## 📊 Datos de Prueba

La aplicación incluye datos iniciales:
- 12 usuarios con diferentes roles
- 8 doctores especializados
- 11 pacientes con historiales
- 11 citas programadas
- 10 historiales médicos
- 10 facturas

## 🐳 Docker

### Construir imagen:
```bash
docker build -t new-stafford-hospital .
```

### Ejecutar con Docker Compose:
```bash
docker-compose up -d
```

### Acceder:
- **Aplicación:** http://localhost:8080
- **H2 Console:** http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:stafforddb`
  - User: `sa`
  - Password: `password123`

## 📚 Documentación

- `docs/` - Documentación técnica
- `SETUP.md` - Guía de configuración detallada
- `ARCHITECTURE.md` - Arquitectura del sistema

## 🐛 Reportar Problemas

Si encuentras algún problema, por favor:
1. Verificar que cumples los prerrequisitos
2. Revisar logs de la aplicación
3. Crear issue en el repositorio con:
   - Pasos para reproducir
   - Comportamiento esperado vs actual
   - Logs relevantes

## 📄 Licencia

MIT License - ver [LICENSE](LICENSE) para detalles.

---

**Nota:** Esta es una aplicación educativa. No usar con datos reales de pacientes.
