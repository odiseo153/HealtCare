package com.healthcare.patient.domain.services;

import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeletePatientService {

    private final PatientRepositoryPort repository;
    private final FindByIdPatientService findByIdPatientService;

    @Transactional
    public void delete(Long id) {
        findByIdPatientService.find(id)
                .orElseThrow(() -> new com.healthcare.shared.exception.ResourceNotFoundException("Patient", id));

        repository.delete(id);
        log.info("Deleted patient with id: {}", id);
    }
}
