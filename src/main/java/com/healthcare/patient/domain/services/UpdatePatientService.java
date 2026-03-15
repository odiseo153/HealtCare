package com.healthcare.patient.domain.services;

import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import com.healthcare.patient.domain.entities.Patient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdatePatientService {

    private final PatientRepositoryPort repository;
    private final FindByIdPatientService findByIdPatientService;

    @Transactional
    public Patient update(Long id, Patient entity) {
        findByIdPatientService.find(id)
                .orElseThrow(() -> new com.healthcare.shared.exception.ResourceNotFoundException("Patient", id));

        log.info("Updating patient with id: {}", id);
        return repository.update(id, entity);
    }
}
