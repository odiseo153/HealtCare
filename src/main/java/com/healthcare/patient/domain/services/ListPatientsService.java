package com.healthcare.patient.domain.services;

import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import com.healthcare.patient.domain.entities.Patient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListPatientsService {
    private final PatientRepositoryPort repository;

    public Page<Patient> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }
}
