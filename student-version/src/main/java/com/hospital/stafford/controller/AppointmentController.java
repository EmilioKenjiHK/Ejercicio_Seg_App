package com.hospital.stafford.controller;

import com.hospital.stafford.model.Appointment;
import com.hospital.stafford.model.Doctor;
import com.hospital.stafford.model.Patient;
import com.hospital.stafford.repository.AppointmentRepository;
import com.hospital.stafford.repository.DoctorRepository;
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
@RequestMapping("/appointments")
public class AppointmentController {

    private static final Logger log = LoggerFactory.getLogger(AppointmentController.class);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping
    public String listAppointments(Model model) {
        List<Appointment> appointments = appointmentRepository.findAll();
        log.debug("Listando {} citas", appointments.size());
        model.addAttribute("appointments", appointments);
        return "appointments/list";
    }

    @GetMapping("/{id}")
    public String appointmentDetail(@PathVariable Long id, Model model) {
        log.debug("Accediendo a cita ID: {}", id);
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isEmpty()) {
            return "redirect:/appointments?error=not-found";
        }
        model.addAttribute("appointment", appointment.get());
        return "appointments/detail";
    }

    @GetMapping("/book")
    public String bookForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("doctors", doctorRepository.findAll());
        return "appointments/book";
    }

    @PostMapping("/book")
    public String bookAppointment(@ModelAttribute Appointment appointment,
                                  @RequestParam Long patientId,
                                  @RequestParam Long doctorId) {
        Patient patient = patientRepository.findById(patientId).orElse(null);
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus("SCHEDULED");
        appointmentRepository.save(appointment);
        log.info("Cita reservada para paciente ID: {} con doctor ID: {}", patientId, doctorId);
        return "redirect:/appointments";
    }

    @PostMapping("/{id}/comments")
    public String addComment(@PathVariable Long id, @RequestParam String comments) {
        log.debug("Añadiendo comentario a cita ID: {} - comentario: {}", id, comments);
        appointmentRepository.findById(id).ifPresent(appointment -> {
            appointment.setComments(comments);
            appointmentRepository.save(appointment);
        });
        return "redirect:/appointments/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id) {
        Optional<Appointment> apt = appointmentRepository.findById(id);
        apt.ifPresent(a -> {
            a.setStatus("CANCELLED");
            appointmentRepository.save(a);
        });
        return "redirect:/appointments";
    }
}
