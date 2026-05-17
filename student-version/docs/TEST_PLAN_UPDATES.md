# Actualizaciones al Plan de Pruebas

## Fecha
2026-04-06

## Cambios realizados

### 1. Nuevos tests añadidos a VulnerabilityTests.java

#### a) Validación del endpoint `/records`
- **Test:** `recordsEndpointResponds()`
- **Orden:** VULN-007
- **Propósito:** Verificar que el endpoint `/records` (alias de `/medical-records`) responde con HTTP 200.
- **Usuario de prueba:** patient1 (rol PATIENT)
- **Endpoint probado:** GET `/records`
- **Expectativa:** status 200 OK

#### b) Validación de IDOR a través del alias `/records/{id}`
- **Test:** `idorViaRecordsEndpoint()`
- **Orden:** VULN-008
- **Propósito:** Confirmar que la vulnerabilidad IDOR sigue presente cuando se accede mediante el alias `/records/{id}`.
- **Usuario de prueba:** patient2 (rol PATIENT)
- **Endpoint probado:** GET `/records/1`
- **Expectativa:** status 200 OK (acceso sin verificación de propiedad)

#### c) Verificación de ausencia de pistas explícitas
- **Test:** `noExplicitVulnerabilityHints()`
- **Orden:** VULN-036
- **Propósito:** Asegurar que el dashboard no contiene el widget "Vulnerabilidades activas" u otras pistas explícitas que guíen al estudiante.
- **Usuario de prueba:** (sin autenticación específica, usa el contexto por defecto)
- **Endpoint probado:** GET `/dashboard`
- **Expectativa:** La respuesta no debe contener el texto "Vulnerabilidades activas".

### 2. Criterios de validación actualizados

#### Validación técnica
1. **Endpoint `/records` responde:** Se debe obtener HTTP 200 al acceder autenticado.
2. **IDOR sigue funcional:** Un usuario autenticado puede acceder a registros médicos de otros pacientes mediante `/records/{id}`.
3. **No hay pistas explícitas:** No deben existir referencias directas a vulnerabilidades en la interfaz de usuario (ej. widgets, mensajes, enlaces con nombres explícitos).

#### Validación pedagógica
1. **Aspecto de aplicación de producción:** La interfaz debe parecer una aplicación hospitalaria realista, sin elementos artificiales que delaten su propósito educativo.
2. **Vulnerabilidades descubribles sin guías:** Las vulnerabilidades deben ser identificables mediante técnicas estándar de testing (ej. enumeración de IDs, inyección SQL, etc.), sin necesidad de pistas textuales.

### 3. Ejecución de los nuevos tests

Para ejecutar los tests actualizados:

```bash
cd /home/openclaw/.openclaw/workspace/new-stafford-hospital-vuln/student-version
mvn test -Dtest=VulnerabilityTests
```

### 4. Resultados esperados

- Los tests VULN-007 y VULN-008 deben pasar (confirmando que los fixes no rompieron funcionalidad).
- El test VULN-036 debe pasar (confirmando que el widget "Vulnerabilidades activas" fue eliminado).

### 5. Observaciones

- **Pendiente:** El enlace "Búsqueda (SQL Injection)" en la barra de navegación sigue siendo una pista explícita. Se recomienda evaluar si debe ser removido para mantener el realismo de la aplicación.
- **Recomendación:** Realizar una revisión manual de la interfaz para asegurar que no existan otras pistas explícitas (textos, comentarios HTML, atributos de depuración).

---

*Este documento forma parte de la validación realizada por el agente Reviewer.*