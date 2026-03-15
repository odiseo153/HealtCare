package com.healthcare.patient.domain.services;

import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import com.healthcare.patient.domain.entities.Patient;
import com.healthcare.shared.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FindByIdPatientService {
    private final PatientRepositoryPort repository;

    public Optional<Patient> find(Long id) {
        return repository.findById(id);
    }
}
