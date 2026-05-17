package com.hospital.stafford.controller;

import com.hospital.stafford.model.User;
import com.hospital.stafford.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Usuario o contraseña incorrectos");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Sesión cerrada correctamente");
        }
        model.addAttribute("debugUser", "debug");
        model.addAttribute("debugPass", "debug123");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("pageTitle", "Registro - New Stafford Hospital");
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam(required = false) String email,
                                 @RequestParam(required = false) String firstName,
                                 @RequestParam(required = false) String lastName,
                                 @RequestParam(defaultValue = "PATIENT") String role,
                                 Model model) {
        log.debug("Registro de usuario: username={}, password={}, role={}", username, password, role);

        if (userService.findByUsername(username).isPresent()) {
            model.addAttribute("errorMessage", "El usuario ya existe");
            return "register";
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setEmail(email != null ? email : username + "@hospital.local");
        // Combinar nombre y apellido en fullName
        if (firstName != null || lastName != null) {
            newUser.setFullName(((firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "")).trim());
        }
        newUser.setRole(role);
        newUser.setIsActive(true);

        userService.save(newUser);
        log.info("Usuario registrado: {} con rol: {}", username, role);

        return "redirect:/login?registered";
    }
}
