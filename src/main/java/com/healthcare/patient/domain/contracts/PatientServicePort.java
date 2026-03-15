package com.healthcare.patient.domain.contracts;

import com.healthcare.patient.domain.entities.Patient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

// Equivalente al Service de Laravel pero como contrato (interface)
// Los Controllers dependen de este contrato, no de la implementación
public interface PatientServicePort {
    Page<Patient> getAll(Pageable pageable);
    Patient findById(Long id);
    Patient create(Patient entity);
    Patient update(Long id, Patient entity);
    void delete(Long id);
}
