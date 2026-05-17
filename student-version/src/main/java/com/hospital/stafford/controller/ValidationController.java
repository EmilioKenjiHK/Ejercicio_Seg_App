package com.hospital.stafford.controller;

import com.hospital.stafford.service.ValidationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;


@Controller
@RequestMapping("/validation")
public class ValidationController {

    private final ValidationService validationService;
    
    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }
    
    
    @PostMapping("/ssn/check")
    public String validateSSN(
            @RequestParam("ssn") String ssn,
            @RequestParam(value = "validationType", defaultValue = "standard") String validationType,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        long startTime = System.nanoTime();
        boolean isValid;
        String methodUsed;
        
        try {
            if ("strict".equals(validationType)) {
                isValid = validationService.validateSSNSafe(ssn);
                methodUsed = "Validación estricta";
            } else {
                isValid = validationService.validateSSNComplex(ssn);
                methodUsed = "Validación estándar";
            }
            
            long endTime = System.nanoTime();
            long durationMs = (endTime - startTime) / 1_000_000;
            
            model.addAttribute("ssn", ssn);
            model.addAttribute("isValid", isValid);
            model.addAttribute("methodUsed", methodUsed);
            model.addAttribute("durationMs", durationMs);
            model.addAttribute("validationType", validationType);
            

            
        } catch (StackOverflowError e) {
            model.addAttribute("error", "💥 STACK OVERFLOW ERROR");
            model.addAttribute("ssn", ssn);
            model.addAttribute("isValid", false);
            model.addAttribute("methodUsed", "Complejo (causó StackOverflow)");
            model.addAttribute("durationMs", "N/A (crash)");
            
        } catch (Exception e) {
            model.addAttribute("error", "Error durante validación: " + e.getMessage());
        }
        
        model.addAttribute("pageTitle", "Resultado de Validación SSN");
        return "validation/ssn-result";
    }
    
    /**
     * Página de prueba de ReDoS con ejemplos y generador de payloads
     */
    @GetMapping("/redos-test")
    public String showReDoSTestPage(Model model) {
        model.addAttribute("pageTitle", "Prueba de Validación SSN");
        model.addAttribute("validationInfo", validationService.getSSNValidationInfo());
        
        // Ejemplos de SSNs de prueba
        Map<String, String> exampleSSNs = new HashMap<>();
        exampleSSNs.put("Normal (válido)", "123-45-6789");
        exampleSSNs.put("Segmentos cortos (5 dígitos)", validationService.generateTestSSN(5));
        exampleSSNs.put("Segmentos medios (10 dígitos)", validationService.generateTestSSN(10));
        exampleSSNs.put("Segmentos largos (15 dígitos)", validationService.generateTestSSN(15));
        exampleSSNs.put("Segmentos muy largos (20 dígitos)", validationService.generateTestSSN(20));
        
        model.addAttribute("exampleSSNs", exampleSSNs);
        
        return "validation/redos-test";
    }
    
    /**
     * Ejecuta prueba de validación con SSNs largos
     */
    @PostMapping("/test-long-ssn")
    public String executeLongSSNTest(
            @RequestParam("segmentLength") int segmentLength,
            @RequestParam(value = "iterations", defaultValue = "1") int iterations,
            Model model) {
        
        if (segmentLength > 50) {
            model.addAttribute("error", "⚠️ Longitud demasiado grande. Máximo 50.");
            return showReDoSTestPage(model);
        }
        
        if (iterations > 10) {
            model.addAttribute("error", "⚠️ Demasiadas iteraciones. Máximo 10.");
            return showReDoSTestPage(model);
        }
        
        String testSSN = validationService.generateTestSSN(segmentLength);
        
        Map<String, Object> results = new HashMap<>();
        long totalTime = 0;
        boolean causedStackOverflow = false;
        
        for (int i = 0; i < iterations; i++) {
            try {
                long startTime = System.nanoTime();
                boolean isValid = validationService.validateSSNComplex(testSSN);
                long endTime = System.nanoTime();
                long durationMs = (endTime - startTime) / 1_000_000;
                
                results.put("Iteración " + (i + 1), 
                    Map.of(
                        "ssn", testSSN,
                        "válido", isValid,
                        "duración_ms", durationMs,
                        "longitud", testSSN.length()
                    ));
                
                totalTime += durationMs;
                
                if (durationMs > 5000) {
                    results.put("ALERTA_" + i, "⚠️ Validación muy lenta");
                }
                
            } catch (StackOverflowError e) {
                results.put("Iteración " + (i + 1), 
                    Map.of(
                        "ssn", testSSN,
                        "error", "💥 STACK OVERFLOW",
                        "duración_ms", "N/A (error)",
                        "longitud", testSSN.length()
                    ));
                causedStackOverflow = true;
                break;
            }
        }
        
        model.addAttribute("pageTitle", "Resultado Prueba SSN Largo");
        model.addAttribute("segmentLength", segmentLength);
        model.addAttribute("iterations", iterations);
        model.addAttribute("results", results);
        model.addAttribute("totalTime", totalTime);
        model.addAttribute("averageTime", iterations > 0 ? totalTime / iterations : 0);
        model.addAttribute("causedStackOverflow", causedStackOverflow);
        model.addAttribute("warning", 
            causedStackOverflow ? 
            "💥 Error de Stack Overflow" :
            (totalTime > 10000 ? "⚠️ Validación muy lenta" : "✅ Prueba completada"));
        
        return "validation/long-ssn-result";
    }
    
    /**
     * API REST para validación (para herramientas automáticas)
     */
    @PostMapping("/api/validate")
    @ResponseBody
    public Map<String, Object> validateSSNApi(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        String ssn = request.get("ssn");
        String type = request.getOrDefault("type", "standard");
        
        if (ssn == null || ssn.trim().isEmpty()) {
            response.put("error", "SSN requerido");
            return response;
        }
        
        long startTime = System.nanoTime();
        
        try {
            boolean isValid;
            if ("strict".equals(type)) {
                isValid = validationService.validateSSNSafe(ssn);
            } else {
                isValid = validationService.validateSSNComplex(ssn);
            }
            
            long endTime = System.nanoTime();
            long durationMs = (endTime - startTime) / 1_000_000;
            
            response.put("ssn", ssn);
            response.put("valid", isValid);
            response.put("type", type);
            response.put("duration_ms", durationMs);
            response.put("length", ssn.length());
            
            if (durationMs > 1000) {
                response.put("warning", "Slow validation");
            }
            
        } catch (StackOverflowError e) {
            response.put("ssn", ssn);
            response.put("valid", false);
            response.put("error", "StackOverflowError");
            response.put("duration_ms", "N/A (error)");
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
        }
        
        return response;
    }
    
    /**
     * Información sobre validación de SSN
     */
    @GetMapping("/info")
    public String showValidationInfo(Model model) {
        model.addAttribute("pageTitle", "Información Validación SSN");
        model.addAttribute("validationInfo", validationService.getSSNValidationInfo());
        return "validation/info";
    }
}
