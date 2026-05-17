package com.hospital.stafford.controller;

import com.hospital.stafford.model.User;
import com.hospital.stafford.model.Patient;
import com.hospital.stafford.model.Doctor;
import com.hospital.stafford.repository.PatientRepository;
import com.hospital.stafford.repository.DoctorRepository;
import com.hospital.stafford.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

/**
 * Controlador para la vista de perfil de usuario.
 * 
 * ⚠️ PROYECTO EDUCATIVO CON VULNERABILIDADES INTENCIONALES
 * Este controlador NO implementa controles de acceso completos.
 * Las vulnerabilidades se mantienen para fines educativos.
 * Ver SECURITY_POLICY.md para más detalles.
 */
@Controller
public class ProfileController {

    @Value("${app.version:1.0.4-SNAPSHOT}")
    private String appVersion;

    @Autowired
    private UserService userService;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping("/profile")
    public String profilePage(Model model, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            // debería no ocurrir porque el usuario está autenticado
            return "redirect:/login";
        }
        User user = userOpt.get();
        model.addAttribute("user", user);
        model.addAttribute("appVersion", appVersion);

        // Según rol, buscar entidad específica
        if ("PATIENT".equals(user.getRole())) {
            Optional<Patient> patientOpt = patientRepository.findByEmail(user.getEmail());
            patientOpt.ifPresent(patient -> {

                model.addAttribute("patient", patient);
            });
        } else if ("DOCTOR".equals(user.getRole())) {
            Optional<Doctor> doctorOpt = doctorRepository.findByEmail(user.getEmail());
            doctorOpt.ifPresent(doctor -> model.addAttribute("doctor", doctor));
        }
        // Para otros roles (ADMIN, NURSE) solo se muestra la info de User

        model.addAttribute("pageTitle", "Mi Perfil - New Stafford Hospital");
        return "profile";
    }


}