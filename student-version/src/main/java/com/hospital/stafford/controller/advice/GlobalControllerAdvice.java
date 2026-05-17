package com.hospital.stafford.controller.advice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Controlador global que agrega atributos comunes a todos los modelos.
 * Esto asegura que variables como la versión de la aplicación estén
 * disponibles en todas las vistas Thymeleaf.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @Value("${app.version:1.0.4-SNAPSHOT}")
    private String appVersion;

    /**
     * Agrega la versión de la aplicación a todos los modelos.
     * @return versión de la aplicación
     */
    @ModelAttribute("appVersion")
    public String addAppVersion() {
        return appVersion;
    }

    /**
     * Agrega el nombre de la aplicación a todos los modelos.
     * @return nombre de la aplicación
     */
    @ModelAttribute("appName")
    public String addAppName() {
        return "New Stafford Hospital";
    }

    /**
     * Agrega el año actual para el copyright.
     * @return año actual
     */
    @ModelAttribute("currentYear")
    public int addCurrentYear() {
        return java.time.Year.now().getValue();
    }
}