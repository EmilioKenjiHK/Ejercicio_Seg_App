package com.hospital.stafford.controller;

import com.hospital.stafford.model.Patient;
import com.hospital.stafford.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/patients")
public class PatientController {

    private static final Logger log = LoggerFactory.getLogger(PatientController.class);

    @Autowired
    private PatientRepository patientRepository;

    @GetMapping
    public String listPatients(Model model) {
        List<Patient> patients = patientRepository.findAll();
        log.debug("Listando {} pacientes: {}", patients.size(), patients);
        model.addAttribute("patients", patients);
        return "patients/list";
    }

    @GetMapping("/{id}")
    public String patientDetail(@PathVariable Long id, Model model) {
        log.debug("Accediendo a datos de paciente ID: {}", id);
        Optional<Patient> patient = patientRepository.findById(id);
        if (patient.isEmpty()) {
            return "redirect:/patients?error=not-found";
        }
        model.addAttribute("patient", patient.get());
        return "patients/detail";
    }

    @GetMapping("/search")
    public String searchPatients(@RequestParam(required = false, defaultValue = "") String q, Model model) {
        log.debug("Búsqueda de pacientes con término: {}", q);
        List<Patient> results;
        if (!q.isEmpty()) {
            results = patientRepository.searchByName(q);
        } else {
            results = java.util.Collections.emptyList();
        }
        model.addAttribute("patients", results);
        model.addAttribute("searchTerm", q);
        return "patients/search";
    }

    @PostMapping("/{id}/notes")
    public String updateNotes(@PathVariable Long id,
                              @RequestParam String notes,
                              Model model) {
        log.debug("Actualizando notas del paciente ID: {} - notas: {}", id, notes);
        Optional<Patient> patient = patientRepository.findById(id);
        if (patient.isPresent()) {
            Patient p = patient.get();
            p.setNotes(notes);
            patientRepository.save(p);
        }
        return "redirect:/patients/" + id;
    }
}
