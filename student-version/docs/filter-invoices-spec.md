# Especificaciones técnicas: Filtrado de facturas por paciente

## Requisito
En el endpoint `/invoices` (donde se muestra una tabla de facturas), si el rol del usuario es "PACIENTE", solo debe cargar las facturas del paciente que está consultando.

## Análisis actual

### Estructura del proyecto
- Proyecto Spring Boot (new-stafford-hospital-vuln, versión student-version)
- Tecnologías: Spring Security, Spring Data JPA, Thymeleaf, H2 (probablemente)
- Roles definidos en `User.role`: ADMIN, DOCTOR, PATIENT, NURSE, etc.

### Endpoint actual
- Controlador: `InvoiceController.java`
- Método: `listInvoices(Model model)`
- Comportamiento actual: carga todas las facturas con `invoiceRepository.findAll()`
- Vista: `templates/invoices/list.html` muestra la lista sin filtros.

### Modelos relevantes
- **User**: contiene username, password, email, role, etc. No tiene relación directa con Patient.
- **Patient**: entidad separada con campos como firstName, lastName, email, etc.
- **Invoice**: tiene relación ManyToOne con Patient (`patient` field). Método `findByPatientId` disponible en InvoiceRepository.

### Autenticación
- Spring Security configurado en `SecurityConfig.java`.
- Autenticación basada en formulario, usuarios en memoria y BD.
- El usuario autenticado se puede obtener mediante `Authentication` object o `SecurityContextHolder`.

### Relación User-Patient
No hay relación explícita. Se asume que un usuario con rol PATIENT tiene un registro en la tabla `patients` con el mismo email (campo `email`). No existe método en PatientRepository para buscar por email.

## Cambios requeridos

### 1. Agregar método de búsqueda por email en PatientRepository
- Archivo: `src/main/java/com/hospital/stafford/repository/PatientRepository.java`
- Agregar: `Optional<Patient> findByEmail(String email);`
- Considerar case-insensitive: `Optional<Patient> findByEmailIgnoreCase(String email);` (opcional)

### 2. Modificar InvoiceController
- Inyectar `UserRepository` (o `UserService`) para obtener el usuario autenticado.
- Modificar método `listInvoices` para aceptar parámetro `Authentication authentication` (o `Principal principal`).
- Lógica:
  1. Obtener username desde authentication.
  2. Buscar User por username.
  3. Determinar rol (`user.getRole()`).
  4. Si rol es "PATIENT":
      - Buscar Patient por email del User (`user.getEmail()`).
      - Si existe Patient, obtener sus facturas con `invoiceRepository.findByPatientId(patient.getId())`.
      - Si no existe Patient, lista vacía (log warning opcional).
  5. Si rol es otro (ADMIN, DOCTOR, NURSE, etc.): cargar todas las facturas (`invoiceRepository.findAll()`).
  6. Pasar lista filtrada al modelo.

### 3. Inyección de dependencias
- Ya existe `PatientRepository` inyectado.
- Agregar `@Autowired private UserRepository userRepository;` (o `UserService`).
- Asegurar que `UserRepository` tenga método `findByUsername`.

### 4. Consideraciones de seguridad
- El filtro debe aplicarse en el servidor. No confiar en el cliente.
- Asegurar que un paciente no pueda ver facturas de otros pacientes.
- Validar que el email no sea nulo antes de buscar Patient.

### 5. Compatibilidad con otros roles
- Comportamiento actual se mantiene para roles no-PATIENT.
- No se requieren cambios en vistas.

### 6. Manejo de errores
- Si usuario no encontrado: redirigir a login o mostrar error (actualmente lanza excepción).
- Si paciente no encontrado: lista vacía (posiblemente mostrar mensaje amigable).

## Código de referencia

### PatientRepository.java
```java
Optional<Patient> findByEmail(String email);
```

### InvoiceController.java (fragmento)
```java
import org.springframework.security.core.Authentication;
import java.util.List;

@GetMapping
public String listInvoices(Model model, Authentication authentication) {
    String username = authentication.getName();
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    
    List<Invoice> invoices;
    if ("PATIENT".equals(user.getRole())) {
        Patient patient = patientRepository.findByEmail(user.getEmail())
            .orElse(null);
        if (patient != null) {
            invoices = invoiceRepository.findByPatientId(patient.getId());
        } else {
            invoices = List.of();
            log.warn("Usuario PATIENT {} no tiene registro en pacientes", username);
        }
    } else {
        invoices = invoiceRepository.findAll();
    }
    
    model.addAttribute("invoices", invoices);
    return "invoices/list";
}
```

### Importaciones necesarias
```java
import com.hospital.stafford.model.User;
import com.hospital.stafford.model.Patient;
import com.hospital.stafford.repository.UserRepository;
import org.springframework.security.core.Authentication;
```

## Archivos a modificar
1. `src/main/java/com/hospital/stafford/repository/PatientRepository.java`
2. `src/main/java/com/hospital/stafford/controller/InvoiceController.java`
3. (Opcional) `src/main/java/com/hospital/stafford/controller/InvoiceController.java` - agregar inyección de UserRepository.

## Pruebas sugeridas
1. Iniciar sesión como usuario con rol PATIENT que tenga facturas asociadas. Verificar que solo se muestran sus facturas.
2. Iniciar sesión como ADMIN, DOCTOR, NURSE. Verificar que se muestran todas las facturas.
3. Usuario PATIENT sin registro en pacientes: debe ver lista vacía.
4. Usuario PATIENT con registro pero sin facturas: lista vacía.

## Notas adicionales
- El campo `role` en User es String, comparar exactamente "PATIENT" (mayúsculas).
- Considerar agregar constante para evitar errores tipográficos.
- Si el proyecto usa Lombok, asegurar que los getters/setters estén disponibles.
- Revisar logs para no exponer información sensible.

## Plan de implementación
1. Agregar método `findByEmail` en PatientRepository.
2. Inyectar UserRepository en InvoiceController.
3. Modificar método listInvoices con la lógica de filtrado.
4. Compilar y ejecutar pruebas básicas.
5. Desplegar y verificar funcionalidad.

---

*Documento generado por Planner para guiar a Coder en la implementación.*