package com.healthcare.patient.domain.services;

import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import com.healthcare.patient.domain.contracts.PatientServicePort;
import com.healthcare.patient.domain.entities.Patient;
import com.healthcare.shared.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Equivalente a Create{Module}Service.php en Laravel
// Implementa el ServicePort (contrato)
@Slf4j
@Service
@RequiredArgsConstructor
public class CreatePatientService {

    private final PatientRepositoryPort repository;

    public Patient create(Patient entity) {
        if(repository.existsByEmail(entity.getEmail())) {
            throw new BusinessRuleException("Email already exists");
        }
        return repository.create(entity);
    }

}
