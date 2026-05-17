package com.hospital.stafford.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "record_type", length = 100)
    private String recordType; // LAB_RESULT, IMAGING, PRESCRIPTION, SURGERY, DIAGNOSIS

    @Column(name = "diagnosis", length = 2000)
    private String diagnosis;

    @Column(name = "treatment", length = 3000)
    private String treatment;

    @Column(name = "medications_prescribed", length = 3000)
    private String medicationsPrescribed;

    @Column(name = "lab_results", length = 5000)
    private String labResults;

    @Column(name = "imaging_results", length = 3000)
    private String imagingResults;

    @Column(name = "mental_health_notes", length = 3000)
    private String mentalHealthNotes;

    @Column(name = "sti_test_results", length = 1000)
    private String stiTestResults;

    @Column(name = "substance_abuse_history", length = 2000)
    private String substanceAbuseHistory;

    @Column(name = "surgical_history", length = 2000)
    private String surgicalHistory;

    @Column(name = "vital_signs", length = 500)
    private String vitalSigns;

    @Column(name = "blood_pressure", length = 20)
    private String bloodPressure;

    @Column(name = "weight_kg")
    private Double weightKg;

    @Column(name = "height_cm")
    private Double heightCm;

    @Column(name = "notes", length = 5000)
    private String notes;

    @Column(name = "is_confidential")
    private Boolean isConfidential;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public MedicalRecord() {}

    public MedicalRecord(Long id, Patient patient, Doctor doctor, LocalDate recordDate, String recordType, String diagnosis, String treatment, String medicationsPrescribed, String labResults, String imagingResults, String mentalHealthNotes, String stiTestResults, String substanceAbuseHistory, String surgicalHistory, String vitalSigns, String bloodPressure, Double weightKg, Double heightCm, String notes, Boolean isConfidential, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.recordDate = recordDate;
        this.recordType = recordType;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.medicationsPrescribed = medicationsPrescribed;
        this.labResults = labResults;
        this.imagingResults = imagingResults;
        this.mentalHealthNotes = mentalHealthNotes;
        this.stiTestResults = stiTestResults;
        this.substanceAbuseHistory = substanceAbuseHistory;
        this.surgicalHistory = surgicalHistory;
        this.vitalSigns = vitalSigns;
        this.bloodPressure = bloodPressure;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.notes = notes;
        this.isConfidential = isConfidential;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getMedicationsPrescribed() { return medicationsPrescribed; }
    public void setMedicationsPrescribed(String medicationsPrescribed) { this.medicationsPrescribed = medicationsPrescribed; }

    public String getLabResults() { return labResults; }
    public void setLabResults(String labResults) { this.labResults = labResults; }

    public String getImagingResults() { return imagingResults; }
    public void setImagingResults(String imagingResults) { this.imagingResults = imagingResults; }

    public String getMentalHealthNotes() { return mentalHealthNotes; }
    public void setMentalHealthNotes(String mentalHealthNotes) { this.mentalHealthNotes = mentalHealthNotes; }

    public String getStiTestResults() { return stiTestResults; }
    public void setStiTestResults(String stiTestResults) { this.stiTestResults = stiTestResults; }

    public String getSubstanceAbuseHistory() { return substanceAbuseHistory; }
    public void setSubstanceAbuseHistory(String substanceAbuseHistory) { this.substanceAbuseHistory = substanceAbuseHistory; }

    public String getSurgicalHistory() { return surgicalHistory; }
    public void setSurgicalHistory(String surgicalHistory) { this.surgicalHistory = surgicalHistory; }

    public String getVitalSigns() { return vitalSigns; }
    public void setVitalSigns(String vitalSigns) { this.vitalSigns = vitalSigns; }

    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }

    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }

    public Double getHeightCm() { return heightCm; }
    public void setHeightCm(Double heightCm) { this.heightCm = heightCm; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getIsConfidential() { return isConfidential; }
    public void setIsConfidential(Boolean isConfidential) { this.isConfidential = isConfidential; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
