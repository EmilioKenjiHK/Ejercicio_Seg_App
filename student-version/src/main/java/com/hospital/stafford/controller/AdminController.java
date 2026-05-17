package com.hospital.stafford.controller;

import com.hospital.stafford.model.User;
import com.hospital.stafford.repository.AppointmentRepository;
import com.hospital.stafford.repository.DoctorRepository;
import com.hospital.stafford.repository.InvoiceRepository;
import com.hospital.stafford.repository.MedicalRecordRepository;
import com.hospital.stafford.repository.PatientRepository;
import com.hospital.stafford.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        log.info("Acceso al panel administrativo");
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalPatients", patientRepository.count());
        model.addAttribute("totalDoctors", doctorRepository.count());
        model.addAttribute("totalAppointments", appointmentRepository.count());
        model.addAttribute("totalRecords", medicalRecordRepository.count());
        model.addAttribute("totalInvoices", invoiceRepository.count());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeUserRole(@PathVariable Long id, @RequestParam String role) {
        log.info("Cambio de rol para usuario ID {} a {}", id, role);
        userRepository.findById(id).ifPresent(user -> {
            user.setRole(role);
            userRepository.save(user);
        });
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(user -> {
            user.setIsActive(!user.getIsActive());
            userRepository.save(user);
        });
        return "redirect:/admin/users";
    }

    @GetMapping("/reset-password/{userId}")
    public String resetPasswordForm(@PathVariable Long userId, Model model) {
        log.info("Solicitud de reset de contraseña para usuario ID: {}", userId);
        model.addAttribute("user", userRepository.findById(userId).orElse(null));
        model.addAttribute("userId", userId);
        return "admin/reset-password";
    }

    @PostMapping("/users/{id}/reset-password")
    public String resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        log.info("Reset de contraseña para usuario ID: {}", id);
        userRepository.findById(id).ifPresent(user -> {
            user.setPassword(newPassword);
            userRepository.save(user);
        });
        return "redirect:/admin/users?success=password-reset";
    }
}
