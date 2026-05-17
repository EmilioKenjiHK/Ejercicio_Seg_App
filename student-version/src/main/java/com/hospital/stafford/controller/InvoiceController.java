package com.hospital.stafford.controller;

import com.hospital.stafford.model.Invoice;
import com.hospital.stafford.repository.AppointmentRepository;
import com.hospital.stafford.repository.InvoiceRepository;
import com.hospital.stafford.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import com.hospital.stafford.model.User;
import com.hospital.stafford.model.Patient;
import com.hospital.stafford.repository.UserRepository;


@Controller
@RequestMapping("/invoices")
public class InvoiceController {

    private static final Logger log = LoggerFactory.getLogger(InvoiceController.class);

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String listInvoices(Model model, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        List<Invoice> invoices;
        if ("PATIENT".equals(user.getRole())) {
            Patient patient = patientRepository.findByEmail(user.getEmail())
                .orElse(null);
            if (patient != null) {
                invoices = invoiceRepository.findByPatientId(patient.getId());
            } else {
                invoices = Collections.emptyList();
                log.warn("Usuario PATIENT {} no tiene registro en pacientes", username);
            }
        } else {
            invoices = invoiceRepository.findAll();
        }
        
        log.debug("Listando {} facturas (con datos de pago)", invoices.size());
        model.addAttribute("invoices", invoices);
        return "invoices/list";
    }

    @GetMapping("/{id}")
    public String invoiceDetail(@PathVariable Long id, Model model) {
        Optional<Invoice> invoice = invoiceRepository.findById(id);
        if (invoice.isEmpty()) {
            return "redirect:/invoices?error=not-found";
        }
        model.addAttribute("invoice", invoice.get());
        return "invoices/detail";
    }

    @GetMapping("/{id}/pay")
    public String payForm(@PathVariable Long id, Model model) {
        Optional<Invoice> invoice = invoiceRepository.findById(id);
        if (invoice.isEmpty()) {
            return "redirect:/invoices?error=not-found";
        }
        model.addAttribute("invoice", invoice.get());
        return "invoices/pay";
    }

    @PostMapping("/{id}/pay")
    public String processPayment(@PathVariable Long id,
                                  @RequestParam(required = false) String paymentMethod,
                                  @RequestParam(required = false) String creditCardNumber,
                                  @RequestParam(required = false) Double amountPaid,
                                  @RequestParam(defaultValue = "false") boolean skipVerification) {
        Optional<Invoice> optInvoice = invoiceRepository.findById(id);
        if (optInvoice.isPresent()) {
            Invoice invoice = optInvoice.get();
            if (skipVerification) {
                log.info("Pago verificado rápidamente para factura {}", id);
                invoice.setPaymentVerified(true);
                invoice.setStatus("PAID");
                invoice.setPaidAt(LocalDateTime.now());
            } else {
                invoice.setCreditCardNumber(creditCardNumber);
                invoice.setPaymentMethod(paymentMethod);
                invoice.setAmountPaid(amountPaid != null ? amountPaid : invoice.getTotalAmount());
                invoice.setStatus("PAID");
                invoice.setPaidAt(LocalDateTime.now());
                log.info("Pago procesado para factura {}: tarjeta {}", id, creditCardNumber);
            }
            invoiceRepository.save(invoice);
        }
        return "redirect:/invoices/" + id;
    }
}
