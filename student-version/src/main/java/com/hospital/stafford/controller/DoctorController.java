package com.hospital.stafford.controller;

import com.hospital.stafford.model.Doctor;
import com.hospital.stafford.repository.DoctorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private static final Logger log = LoggerFactory.getLogger(DoctorController.class);

    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping
    public String listDoctors(Model model) {
        List<Doctor> doctors = doctorRepository.findAll();
        log.debug("Listando {} doctores", doctors.size());
        model.addAttribute("doctors", doctors);
        return "doctors/list";
    }

    @GetMapping("/{id}")
    public String doctorDetail(@PathVariable Long id, Model model) {
        log.debug("Accediendo a datos del doctor ID: {}", id);
        Optional<Doctor> doctor = doctorRepository.findById(id);
        if (doctor.isEmpty()) {
            return "redirect:/doctors?error=not-found";
        }
        model.addAttribute("doctor", doctor.get());
        return "doctors/detail";
    }

    @GetMapping("/new")
    public String newDoctorForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "doctors/form";
    }

    @PostMapping
    public String saveDoctor(@ModelAttribute Doctor doctor) {
        doctorRepository.save(doctor);
        log.info("Doctor guardado: {} {} - licencia: {}", doctor.getFirstName(), doctor.getLastName(), doctor.getLicenseNumber());
        return "redirect:/doctors";
    }
}
