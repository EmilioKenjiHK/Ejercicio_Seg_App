package com.hospital.stafford.controller;

import com.hospital.stafford.model.MedicalRecord;
import com.hospital.stafford.repository.DoctorRepository;
import com.hospital.stafford.repository.MedicalRecordRepository;
import com.hospital.stafford.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping({"/medical-records", "/records"})
public class MedicalRecordController {

    private static final Logger log = LoggerFactory.getLogger(MedicalRecordController.class);

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping
    public String listRecords(@RequestParam(required = false) Long patientId, Model model) {
        List<MedicalRecord> records;
        if (patientId != null) {
            records = medicalRecordRepository.findByPatientId(patientId);
            log.debug("AUDIT: Usuario accediendo a registros del paciente ID: {}", patientId);
        } else {
            records = medicalRecordRepository.findAll();
        }
        model.addAttribute("records", records);
        model.addAttribute("patients", patientRepository.findAll());
        return "medical-records/list";
    }

    @GetMapping("/{id}")
    public String recordDetail(@PathVariable Long id, Model model) {
        log.info("Consulta de registro médico ID: {}", id);
        Optional<MedicalRecord> record = medicalRecordRepository.findById(id);
        if (record.isEmpty()) {
            return "redirect:/medical-records?error=not-found";
        }
        model.addAttribute("record", record.get());
        return "medical-records/detail";
    }

    @GetMapping("/new")
    public String newRecordForm(Model model) {
        model.addAttribute("record", new MedicalRecord());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("doctors", doctorRepository.findAll());
        return "medical-records/form";
    }

    @PostMapping
    public String saveRecord(@ModelAttribute MedicalRecord record,
                             @RequestParam Long patientId,
                             @RequestParam(required = false) Long doctorId) {
        record.setPatient(patientRepository.findById(patientId).orElse(null));
        if (doctorId != null) {
            record.setDoctor(doctorRepository.findById(doctorId).orElse(null));
        }
        medicalRecordRepository.save(record);
        log.info("Registro médico creado para paciente ID: {} - diagnóstico: {}", patientId, record.getDiagnosis());
        return "redirect:/medical-records";
    }
}
