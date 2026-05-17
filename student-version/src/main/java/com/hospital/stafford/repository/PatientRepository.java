package com.hospital.stafford.repository;

import com.hospital.stafford.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findBySsn(String ssn);
    List<Patient> findByLastNameContainingIgnoreCase(String lastName);
    List<Patient> findByAssignedDoctorId(Long doctorId);
    Optional<Patient> findByEmail(String email);

    @Query(value = "SELECT * FROM patients WHERE last_name LIKE %?1% OR first_name LIKE %?1%", nativeQuery = true)
    List<Patient> searchByName(String name);

    // Nota: Esta query se construye dinámicamente en el controller con concatenación
    @Query("SELECT p FROM Patient p WHERE p.firstName LIKE :#{#query} OR p.lastName LIKE :#{#query}")
    List<Patient> searchByNameJpql(@org.springframework.data.repository.query.Param("query") String query);
}
