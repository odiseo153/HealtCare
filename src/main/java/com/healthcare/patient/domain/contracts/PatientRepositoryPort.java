package com.healthcare.patient.domain.contracts;

import com.healthcare.patient.domain.entities.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PatientRepositoryPort {
    Page<Patient> getAll(Pageable pageable);
    Optional<Patient> findById(Long id);
    Patient create(Patient entity);
    Patient update(Long id, Patient entity);
     boolean existsByEmail(String email);
    void delete(Long id);
}
