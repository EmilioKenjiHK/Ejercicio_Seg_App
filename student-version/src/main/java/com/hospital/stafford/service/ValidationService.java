package com.hospital.stafford.service;

import org.springframework.stereotype.Service;
import java.util.regex.Pattern;
import java.util.regex.Matcher;


@Service
public class ValidationService {

    
    private static final String SSN_REGEX_COMPLEX = "^(\\d+){1,20}-(\\d+){1,20}-(\\d+){1,20}$";
    private static final Pattern SSN_PATTERN_COMPLEX = Pattern.compile(SSN_REGEX_COMPLEX);
    
    private static final String SAFE_SSN_REGEX = "^\\d{3}-\\d{2}-\\d{4}$";
    private static final Pattern SAFE_SSN_PATTERN = Pattern.compile(SAFE_SSN_REGEX);
    
    public boolean validateSSNSafe(String ssn) {
        if (ssn == null || ssn.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = SAFE_SSN_PATTERN.matcher(ssn.trim());
        return matcher.matches();
    }
    
    public boolean validateSSNComplex(String ssn) {
        if (ssn == null || ssn.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = SSN_PATTERN_COMPLEX.matcher(ssn.trim());
        return matcher.matches();
    }
    
    
    
    
    private static final String PHONE_REGEX_COMPLEX = "^(\\(?\\d{3}\\)?[-.\\s]?)?(\\d{3})[-.\\s]?(\\d{4})(\\s?(ext|x|ext.)\\s?\\d{2,5})?$";
    private static final Pattern PHONE_PATTERN_COMPLEX = Pattern.compile(PHONE_REGEX_COMPLEX);
    
    public boolean validatePhoneComplex(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = PHONE_PATTERN_COMPLEX.matcher(phone.trim());
        return matcher.matches();
    }
    
    /**
     * Mide el tiempo de validación
     * 
     * @param ssn SSN a validar
     * @return tiempo en milisegundos
     */
    public long measureValidationTime(String ssn) {
        long startTime = System.nanoTime();
        boolean isValid = validateSSNComplex(ssn);
        long endTime = System.nanoTime();
        
        return (endTime - startTime) / 1_000_000;
    }
    
    /**
     * Genera un SSN de prueba con segmentos largos
     * 
     * @param length longitud de cada segmento
     * @return SSN de prueba
     */
    public String generateTestSSN(int length) {
        if (length < 1) {
            length = 10;
        }
        
        StringBuilder segment1 = new StringBuilder();
        StringBuilder segment2 = new StringBuilder();
        StringBuilder segment3 = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            segment1.append("1");
            segment2.append("2");
            segment3.append("3");
        }
        
        return segment1.toString() + "-" + segment2.toString() + "-" + segment3.toString();
    }
    
    /**
     * Información sobre validación de SSN
     */
    public String getSSNValidationInfo() {
        return """
               Validación de Número de Seguridad Social (SSN)
               
               Formatos aceptados:
               - Simple: 123-45-6789 (regex: ^\\d{3}-\\d{2}-\\d{4}$)
               - Complejo: permite segmentos de 1-20 dígitos
               
               Nota: El formato complejo puede tener implicaciones de rendimiento
               con entradas muy largas debido a la complejidad del patrón regex.
               """;
    }
}
