# Soluciones y mitigaciones

Este documento describe las soluciones y mitigaciones para cada vulnerabilidad intencional en la aplicación New Stafford Hospital. Está diseñado para que los estudiantes aprendan a identificar, entender y corregir vulnerabilidades de seguridad en aplicaciones Spring Boot.

## Enfoque de corrección

**Principios clave**:
1. **Defensa en profundidad**: Múltiples capas de seguridad
2. **Principio de mínimo privilegio**: Solo los permisos necesarios
3. **Validación de entrada**: Nunca confiar en datos del usuario
4. **Configuración segura por defecto**
5. **Monitoreo y logging seguro**

---

## VULN-001: SQL Injection

### Solución 1: Usar Spring Data JPA con queries parametrizadas

**Código vulnerable**:
```java
String sql = "SELECT * FROM patients WHERE first_name LIKE '%" + query + "%'";
List<Patient> patients = entityManager.createNativeQuery(sql, Patient.class).getResultList();
```

**Código seguro**:
```java
// Usando Spring Data JPA con @Query
public interface PatientRepository extends JpaRepository<Patient, Long> {
    @Query("SELECT p FROM Patient p WHERE p.firstName LIKE %:query% OR p.lastName LIKE %:query%")
    List<Patient> searchPatients(@Param("query") String query);
}
```

### Solución 2: Usar JPA Criteria API

```java
CriteriaBuilder cb = entityManager.getCriteriaBuilder();
CriteriaQuery<Patient> query = cb.createQuery(Patient.class);
Root<Patient> patient = query.from(Patient.class);

query.where(cb.or(
    cb.like(patient.get("firstName"), "%" + searchTerm + "%"),
    cb.like(patient.get("lastName"), "%" + searchTerm + "%")
));

return entityManager.createQuery(query).getResultList();
```

### Solución 3: Validación y sanitización

```java
import org.springframework.web.util.HtmlUtils;

public String sanitizeSearchQuery(String query) {
    // Eliminar caracteres peligrosos
    query = query.replace("'", "").replace("\"", "").replace(";", "");
    // Limitar longitud
    if (query.length() > 100) {
        query = query.substring(0, 100);
    }
    return query;
}
```

### Mitigaciones adicionales
- **Usar un WAF** (Web Application Firewall) que detecte SQL Injection
- **Preparar statements** a nivel de base de datos
- **Limitar permisos** de la cuenta de base de datos
- **Logging y monitoreo** de queries inusuales

---

## VULN-002 y VULN-003: IDOR (Insecure Direct Object Reference)

### Solución 1: Verificación de propiedad

**Código vulnerable**:
```java
@GetMapping("/medical-records/{id}")
public String viewMedicalRecord(@PathVariable Long id, Model model) {
    MedicalRecord record = medicalRecordRepository.findById(id).orElseThrow();
    model.addAttribute("record", record);
    return "patients/medical-record";
}
```

**Código seguro**:
```java
@GetMapping("/medical-records/{id}")
public String viewMedicalRecord(@PathVariable Long id, Model model, 
                                Authentication authentication) {
    // Obtener usuario actual
    String username = authentication.getName();
    User user = userRepository.findByUsername(username);
    
    // Buscar registro verificando propiedad
    MedicalRecord record = medicalRecordRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Record not found"));
    
    // Verificar que el usuario tiene acceso
    if (!record.getPatient().getUser().getId().equals(user.getId())) {
        throw new AccessDeniedException("No tiene permiso para ver este registro");
    }
    
    model.addAttribute("record", record);
    return "patients/medical-record";
}
```

### Solución 2: Usar identificadores no predecibles

```java
// En la entidad MedicalRecord
@Entity
public class MedicalRecord {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id; // En lugar de Long autoincremental
    
    // ...
}

// Endpoint usa UUID
@GetMapping("/medical-records/{uuid}")
public String viewMedicalRecord(@PathVariable UUID uuid, ...) {
    // ...
}
```

### Solución 3: Implementar control de acceso a nivel de objeto (OAL)

```java
@Service
public class AccessControlService {
    
    public boolean canAccessMedicalRecord(User user, Long recordId) {
        // Lógica compleja de autorización
        return medicalRecordRepository.existsByPatientUserIdAndId(user.getId(), recordId);
    }
    
    @PreAuthorize("@accessControlService.canAccessMedicalRecord(authentication.principal, #id)")
    @GetMapping("/medical-records/{id}")
    public MedicalRecord getMedicalRecord(@PathVariable Long id) {
        // ...
    }
}
```

### Mitigaciones adicionales
- **Usar Spring Security ACL** para control de acceso granular
- **Implementar auditoría** de accesos a datos sensibles
- **Usar tokens de acceso** en lugar de IDs en URLs
- **Validar referencias** en el backend, no solo en el frontend

---

## VULN-004: Falta de autorización en panel admin

### Solución 1: Usar anotaciones de Spring Security

**Código vulnerable**:
```java
@GetMapping("/admin/dashboard")
public String adminDashboard(Model model) {
    // Sin verificación de rol
    return "admin/dashboard";
}
```

**Código seguro**:
```java
import org.springframework.security.access.prepost.PreAuthorize;

@GetMapping("/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public String adminDashboard(Model model) {
    return "admin/dashboard";
}
```

### Solución 2: Configurar reglas en SecurityConfig

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/doctor/**").hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers("/patient/**").hasAnyRole("PATIENT", "DOCTOR", "ADMIN")
                .anyRequest().authenticated()
            )
            // ... resto de configuración
        return http.build();
    }
}
```

### Solución 3: Implementar filtros personalizados

```java
@Component
public class AdminAccessFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        
        if (request.getRequestURI().startsWith("/admin/")) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
                response.sendError(HttpStatus.FORBIDDEN.value(), "Acceso denegado");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
```

### Mitigaciones adicionales
- **Implementar doble autenticación** para funciones administrativas
- **Limitar acceso por IP** a paneles admin
- **Monitorear intentos** de acceso no autorizado
- **Usar sesiones con timeout** corto para admin

---

## VULN-005: Bypass de pago en facturas

### Solución 1: Validación en el servidor

**Código vulnerable**:
```java
if (paid != null && paid) {
    invoice.setPaid(true);
    invoice.setPaymentDate(LocalDate.now());
}
```

**Código seguro**:
```java
@PostMapping("/invoices/pay/{id}")
public String payInvoice(@PathVariable Long id, 
                        @RequestParam String paymentToken,
                        Authentication authentication) {
    
    Invoice invoice = invoiceRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
    
    // Verificar propiedad
    User user = userRepository.findByUsername(authentication.getName());
    if (!invoice.getPatient().getUser().getId().equals(user.getId())) {
        throw new AccessDeniedException("No puede pagar esta factura");
    }
    
    // Validar token de pago con gateway real
    PaymentGatewayResponse response = paymentGateway.verifyPayment(paymentToken);
    if (response.isSuccessful()) {
        invoice.setPaid(true);
        invoice.setPaymentDate(LocalDate.now());
        invoice.setPaymentMethod(response.getPaymentMethod());
        invoiceRepository.save(invoice);
    } else {
        throw new PaymentFailedException("Pago fallido");
    }
    
    return "redirect:/invoices/" + id;
}
```

### Solución 2: Estado inmutable

```java
@Entity
public class Invoice {
    // ...
    
    // Método para marcar como pagado con validación
    public void markAsPaid(String paymentToken, PaymentVerifier verifier) {
        if (this.paid) {
            throw new IllegalStateException("La factura ya está pagada");
        }
        
        if (!verifier.verify(paymentToken, this.amount)) {
            throw new PaymentVerificationException("Token de pago inválido");
        }
        
        this.paid = true;
        this.paymentDate = LocalDate.now();
    }
}
```

### Mitigaciones adicionales
- **Implementar nonces** (números usados una vez) para transacciones
- **Usar firma digital** en parámetros críticos
- **Auditoría de cambios** en estados de pago
- **Validación en múltiples capas** (frontend, backend, base de datos)

---

## VULN-006: CSRF deshabilitado

### Solución 1: Habilitar CSRF en Spring Security

**Configuración vulnerable**:
```java
http.csrf().disable()
```

**Configuración segura**:
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf
            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
        )
        // ... resto de configuración
    return http.build();
}
```

### Solución 2: Implementar tokens CSRF manualmente

**En el controller**:
```java
@Controller
public class CsrfController {
    
    @GetMapping("/csrf-token")
    @ResponseBody
    public Map<String, String> getCsrfToken(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return Map.of("token", token.getToken());
    }
}
```

**En el frontend**:
```javascript
// Obtener token CSRF
fetch('/csrf-token')
    .then(response => response.json())
    .then(data => {
        const csrfToken = data.token;
        
        // Incluir en todas las peticiones POST/PUT/DELETE
        fetch('/appointments/cancel/15', {
            method: 'POST',
            headers: {
                'X-CSRF-TOKEN': csrfToken
            }
        });
    });
```

### Solución 3: Usar SameSite cookies

```java
@Bean
public CookieSerializer cookieSerializer() {
    DefaultCookieSerializer serializer = new DefaultCookieSerializer();
    serializer.setSameSite("Strict");  // o "Lax" para mejor UX
    return serializer;
}
```

### Mitigaciones adicionales
- **Validar origen** (Origin/Referer headers)
- **Implementar CAPTCHA** para acciones críticas
- **Usar doble confirmación** para operaciones importantes
- **Limitar tasa de requests** para prevenir CSRF automatizado

---

## VULN-007: SSRF (Server-Side Request Forgery)

### Solución 1: Lista blanca de URLs permitidas

**Código vulnerable**:
```java
@GetMapping("/api/fetch")
public String fetchUrl(@RequestParam String url) {
    RestTemplate restTemplate = new RestTemplate();
    return restTemplate.getForObject(url, String.class);
}
```

**Código seguro**:
```java
@Service
public class SafeFetchService {
    
    private final List<String> allowedDomains = Arrays.asList(
        "api.medical-records.com",
        "lab-results.example.com"
    );
    
    public String safeFetch(String url) throws MalformedURLException {
        URL parsedUrl = new URL(url);
        String host = parsedUrl.getHost();
        
        // Validar dominio
        if (!allowedDomains.contains(host)) {
            throw new SecurityException("Dominio no permitido: " + host);
        }
        
        // Validar protocolo (solo HTTP/HTTPS)
        if (!parsedUrl.getProtocol().matches("https?")) {
            throw new SecurityException("Protocolo no permitido");
        }
        
        // Validar puerto
        int port = parsedUrl.getPort();
        if (port != -1 && port != 80 && port != 443) {
            throw new SecurityException("Puerto no permitido");
        }
        
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }
}
```

### Solución 2: Usar resolvers de DNS seguros

```java
import java.net.InetAddress;

public boolean isInternalAddress(String url) throws Exception {
    URL parsedUrl = new URL(url);
    InetAddress address = InetAddress.getByName(parsedUrl.getHost());
    
    return address.isSiteLocalAddress() || 
           address.isLoopbackAddress() ||
           address.isAnyLocalAddress() ||
           address.getHostAddress().startsWith("10.") ||
           address.getHostAddress().startsWith("192.168.") ||
           address.getHostAddress().startsWith("172.16.") ||
           address.getHostAddress().equals("127.0.0.1") ||
           address.getHostAddress().equals("0.0.0.0") ||
           address.getHostAddress().equals("::1");
}
```

### Solución 3: Usar servicios de fetching con sandbox

```java
@Bean
public RestTemplate secureRestTemplate() {
    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    
    // Configurar proxy para controlar salidas
    Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("proxy.example.com", 8080));
    requestFactory.setProxy(proxy);
    
    // Timeouts
    requestFactory.setConnectTimeout(5000);
    requestFactory.setReadTimeout(5000);
    
    return new RestTemplate(requestFactory);
}
```

### Mitigaciones adicionales
- **Usar network policies** para restringir conectividad del contenedor/pod
- **Implementar WAF** que detecte SSRF
- **Validar respuestas** (tamaño, tipo de contenido)
- **Usar servicios de fetch** dedicados con restricciones estrictas

---

## VULN-008: Path Traversal

### Solución 1: Normalización y validación de paths

**Código vulnerable**:
```java
Path filePath = Paths.get("exports/" + file);
```

**Código seguro**:
```java
import org.apache.commons.io.FilenameUtils;

public Resource safeExport(String filename) throws IOException {
    // Normalizar path
    String normalized = FilenameUtils.normalize(filename);
    
    // Validar que no hay traversal
    if (normalized == null || normalized.contains("..") || normalized.startsWith("/")) {
        throw new SecurityException("Nombre de archivo inválido");
    }
    
    // Crear path relativo al directorio base
    Path baseDir = Paths.get("exports").toAbsolutePath().normalize();
    Path filePath = baseDir.resolve(normalized).normalize();
    
    // Verificar que el archivo está dentro del directorio base
    if (!filePath.startsWith(baseDir)) {
        throw new SecurityException("Acceso fuera del directorio permitido");
    }
    
    // Verificar que el archivo existe y es regular
    if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
        throw new FileNotFoundException("Archivo no encontrado");
    }
    
    return new FileSystemResource(filePath);
}
```

### Solución 2: Usar identificadores en lugar de nombres de archivo

```java
@Entity
public class ExportFile {
    @Id
    private UUID id;
    private String safeName; // Nombre sanitizado
    private String originalName;
    private String path; // Ruta relativa segura
}

@GetMapping("/exports/{fileId}")
public ResponseEntity<Resource> exportFile(@PathVariable UUID fileId) {
    ExportFile exportFile = exportFileRepository.findById(fileId)
        .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado"));
    
    Path filePath = Paths.get("exports", exportFile.getPath());
    // ... validaciones adicionales
}
```

### Mitigaciones adicionales
- **Usar almacenamiento en la nube** con URLs firmadas
- **Implementar CDN** para archivos estáticos
- **Validar tipos MIME** del archivo
- **Limitar extensiones** permitidas

---

## VULN-009: Credenciales hardcodeadas

### Solución 1: Usar Spring Boot Config Server o variables de entorno

**Código vulnerable**:
```java
private static final String ADMIN_PASSWORD = "SuperSecretAdmin123!";
```

**Código seguro**:
```java
@Configuration
public class SecurityConfig {
    
    @Value("${app.admin.username}")
    private String adminUsername;
    
    @Value("${app.admin.password}")
    private String adminPassword;
    
    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        UserDetails admin = User.withUsername(adminUsername)
            .password(passwordEncoder().encode(adminPassword))
            .roles("ADMIN")
            .build();
        return new InMemoryUserDetailsManager(admin);
    }
}
```

**application.properties**:
```properties
# NO hardcodear aquí, usar variables de entorno o Config Server
app.admin.username=${ADMIN_USERNAME:admin}
app.admin.password=${ADMIN_PASSWORD:changeme123}
```

### Solución 2: Usar secrets management

```yaml
# Kubernetes Secret
apiVersion: v1
kind: Secret
metadata:
  name: hospital-secrets
type: Opaque
data:
  admin-username: YWRtaW4=
  admin-password: U3VwZXJTZWNyZXRBZG1pbjEyMyE=
```

```java
@Configuration
public class SecretsConfig {
    
    @Bean
    public String adminPassword(@Value("${admin.password}") String password) {
        return password;
    }
}
```

### Solución 3: Rotación automática de credenciales

```java
@Service
public class CredentialRotationService {
    
    @Scheduled(cron = "0 0 0 1 * ?") // Primer día de cada mes
    public void rotateAdminPassword() {
        String newPassword = generateSecurePassword();
        updateAdminPassword(newPassword);
        notifyAdmin(newPassword);
    }
    
    private String generateSecurePassword() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
```

### Mitigaciones adicionales
- **Usar vaults** (HashiCorp Vault, AWS Secrets Manager, Azure Key Vault)
- **Implementar autenticación multifactor**
- **Usar certificados** en lugar de contraseñas
- **Auditar acceso** a credenciales

---

## VULN-010: Logging excesivo con datos sensibles

### Solución 1: Configurar logging seguro

**Configuración vulnerable**:
```properties
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

**Configuración segura**:
```properties
# En producción
logging.level.root=WARN
logging.level.com.hospital.stafford=INFO
logging.level.org.hibernate.SQL=OFF
logging.level.org.springframework.security=OFF

# Solo en desarrollo
# logging.level.org.hibernate.SQL=DEBUG
# logging.level.org.hibernate.type=ERROR
```

### Solución 2: Implementar patrones de logging que omitan datos sensibles

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PatientService {
    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);
    
    public Patient findPatient(String ssn) {
        // Log seguro - no incluir SSN
        logger.info("Buscando paciente");
        
        // Si necesitas debug, usar hash en lugar de valor completo
        logger.debug("Buscando paciente con SSN hash: {}", hash(ssn));
        
        return patientRepository.findBySsn(ssn);
    }
    
    private String hash(String sensitive) {
        return Integer.toHexString(sensitive.hashCode());
    }
}
```

### Solución 3: Usar log sanitizers

```java
@Component
public class SensitiveDataSanitizer implements ConversionRule {
    
    private final List<Pattern> sensitivePatterns = Arrays.asList(
        Pattern.compile("\\b(\\d{3}-\\d{2}-\\d{4})\\b"), // SSN
        Pattern.compile("\\b(\\d{16})\\b"), // Tarjeta de crédito
        Pattern.compile("password=([^&]+)"),
        Pattern.compile("\"password\":\"([^\"]+)\"")
    );
    
    @Override
    public String format(LoggingEvent event) {
        String message = event.getMessage();
        
        for (Pattern pattern : sensitivePatterns) {
            message = pattern.matcher(message).replaceAll("[REDACTED]");
        }
        
        return message;
    }
}
```

### Mitigaciones adicionales
- **Usar log aggregation** con filtrado de datos sensibles
- **Implementar access control** para logs
- **Cifrar logs** en reposo
- **Definir política de retención** y eliminación de logs

---

## VULN-011: Spring Boot Actuator expuesto

### Solución 1: Restringir endpoints de Actuator

**Configuración vulnerable**:
```properties
management.endpoints.web.exposure.include=*
```

**Configuración segura**:
```properties
# Solo endpoints seguros
management.endpoints.web.exposure.include=health,info

# Endpoints sensibles deshabilitados o con autenticación
management.endpoint.env.enabled=false
management.endpoint.heapdump.enabled=false
management.endpoint.loggers.enabled=false

# Autenticación para Actuator
management.endpoints.web.base-path=/manage
management.endpoints.web.path-mapping.health=healthcheck
```

### Solución 2: Configurar seguridad para Actuator

```java
@Configuration
public class ActuatorSecurityConfig {
    
    @Bean
    public SecurityFilterChain actuatorSecurity(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/actuator/**")
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .anyRequest().hasRole("ADMIN")
            )
            .httpBasic(Customizer.withDefaults())
            .csrf().disable(); // API básica, no necesita CSRF
        
        return http.build();
    }
}
```

### Solución 3: Usar puerto de administración separado

**application.properties**:
```properties
# Puerto principal para la aplicación
server.port=8080

# Puerto separado para Actuator (solo accesible internamente)
management.server.port=8081
management.server.address=127.0.0.1
```

### Mitigaciones adicionales
- **Usar network policies** para restringir acceso a puerto de administración
- **Implementar autenticación mutua TLS** para endpoints de administración
- **Usar proxy inverso** con autenticación para exponer selectivamente
- **Monitorear accesos** a endpoints de administración

---

## VULN-012: CORS abierto globalmente

### Solución 1: Configurar CORS de forma restrictiva

**Código vulnerable**:
```java
configuration.setAllowedOrigins(Arrays.asList("*"));
```

**Código seguro**:
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    
    // Solo orígenes específicos
    configuration.setAllowedOrigins(Arrays.asList(
        "https://hospital.example.com",
        "https://admin.hospital.example.com"
    ));
    
    // Solo métodos necesarios
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
    
    // Solo headers necesarios
    configuration.setAllowedHeaders(Arrays.asList(
        "Authorization", "Content-Type", "X-Requested-With"
    ));
    
    // Cookies solo para orígenes confiables
    configuration.setAllowCredentials(true);
    
    // Tiempo de cache para preflight
    configuration.setMaxAge(3600L);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### Solución 2: Configuración por entorno

```yaml
# application-dev.yml (desarrollo)
cors:
  allowed-origins:
    - http://localhost:3000
    - http://localhost:8080

# application-prod.yml (producción)
cors:
  allowed-origins:
    - https://hospital.example.com
```

### Solución 3: Validación dinámica de origen

```java
@Component
public class DynamicCorsFilter implements Filter {
    
    private final List<String> allowedDomains = Arrays.asList("example.com", "hospital.org");
    
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        
        String origin = request.getHeader("Origin");
        
        if (origin != null) {
            try {
                URL url = new URL(origin);
                String host = url.getHost();
                
                // Verificar que el dominio está permitido
                boolean allowed = allowedDomains.stream()
                    .anyMatch(domain -> host.endsWith(domain));
                
                if (allowed) {
                    response.setHeader("Access-Control-Allow-Origin", origin);
                    response.setHeader("Access-Control-Allow-Credentials", "true");
                }
            } catch (MalformedURLException e) {
                // Origen inválido, no agregar headers CORS
            }
        }
        
        chain.doFilter(req, res);
    }
}
```

### Mitigaciones adicionales
- **Usar CSRF tokens** adicionalmente a CORS
- **Validar Origin header** en el backend para requests sensibles
- **Implementar Content Security Policy** (CSP)
- **Usar subdominios aislados** para APIs

---

## VULN-013: Dependencias vulnerables

### Solución 1: Gestionar dependencias con herramientas de seguridad

**pom.xml seguro**:
```xml
<!-- Versiones actualizadas sin CVEs conocidas -->
<dependency>
    <groupId>commons-fileupload</groupId>
    <artifactId>commons-fileupload</artifactId>
    <version>1.5</version> <!-- Versión segura -->
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.15.2</version> <!-- Versión segura -->
</dependency>
```

### Solución 2: Usar herramientas de análisis de dependencias

**Maven**:
```bash
# Usar OWASP Dependency Check
mvn org.owasp:dependency-check-maven:check

# Configurar en pom.xml
<plugin>
    <groupId>org.owasp</groupId>
    <artifactId>dependency-check-maven</artifactId>
    <version>8.2.1</version>
    <executions>
        <execution>
            <goals><goal>check</goal></goals>
        </execution>
    </executions>
</plugin>
```

**Gradle**:
```gradle
plugins {
    id 'org.owasp.dependencycheck' version '8.2.1'
}

dependencyCheck {
    format = 'ALL'
    failBuildOnCVSS = 7
    suppressionFile = 'dependency-check-suppressions.xml'
}
```

### Solución 3: Implementar SBOM (Software Bill of Materials)

```bash
# Generar SBOM con CycloneDX
mvn org.cyclonedx:cyclonedx-maven-plugin:makeAggregateBom

# Analizar SBOM con herramientas de seguridad
```

### Mitigaciones adicionales
- **Implementar escaneo continuo** en CI/CD
- **Usar dependencias firmadas** y verificar integrity
- **Minimizar superficie de ataque** (eliminar dependencias no usadas)
- **Mantener parches de seguridad** aplicados regularmente

---

## Implementación de seguridad en el ciclo de vida

### 1. Desarrollo seguro

- **Code reviews** con foco en seguridad
- **Pair programming** para código crítico
- **Static Application Security Testing** (SAST)
- **Secure coding guidelines** específicas para Spring Boot

### 2. Pruebas de seguridad

- **Dynamic Application Security Testing** (DAST)
- **Penetration testing** regular
- **Security unit tests** para vulnerabilidades comunes
- **Integration tests** para controles de seguridad

### 3. Despliegue seguro

- **Infrastructure as Code** con configuraciones seguras
- **Secrets management** apropiado
- **Network segmentation** para componentes sensibles
- **WAF** en frente de la aplicación

### 4. Operaciones seguras

- **Monitoring** de eventos de seguridad
- **Incident response plan** para brechas
- **Regular patching** de dependencias
- **Backup and recovery** probado regularmente

---

## Checklist de seguridad para Spring Boot

### Configuración
- [ ] CSRF habilitado para requests de estado cambiante
- [ ] CORS configurado restrictivamente
- [ ] Headers de seguridad HTTP configurados (HSTS, CSP, etc.)
- [ ] Actuator endpoints asegurados o deshabilitados
- [ ] Logging configurado para no exponer datos sensibles

### Autenticación y autorización
- [ ] Contraseñas almacenadas con hash fuerte (bcrypt, Argon2)
- [ ] MFA implementado para roles administrativos
- [ ] Control de acceso a nivel de objeto implementado
- [ ] Sesiones con timeout apropiado
- [ ] Protección contra brute force

### Validación de entrada
- [ ] Validación en backend (no solo frontend)
- [ ] Sanitización de output (XSS prevention)
- [ ] Protección contra SQL Injection (ORM parametrizado)
- [ ] Límites de tamaño para uploads

### Dependencias y construcción
- [ ] Dependencias actualizadas sin CVEs conocidas
- [ ] Escaneo de dependencias en CI/CD
- [ ] Build reproducible
- [ ] Container images escaneadas

### Despliegue y operaciones
- [ ] Secrets no hardcodeados
- [ ] Network policies restrictivas
- [ ] WAF configurado
- [ ] Monitoring de eventos de seguridad

---

## Recursos adicionales

- [Spring Security Official Documentation](https://docs.spring.io/spring-security/reference/index.html)
- [OWASP Spring Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Spring_Security_Cheat_Sheet.html)
- [Spring Boot Security Best Practices](https://www.baeldung.com/spring-boot-security-best-practices)
- [SANS Secure Coding in Java](https://www.sans.org/secure-coding-java/)

**Nota**: La seguridad es un proceso continuo, no un estado. Revisa y actualiza regularmente las medidas de seguridad según evolucionan las amenazas y la aplicación.