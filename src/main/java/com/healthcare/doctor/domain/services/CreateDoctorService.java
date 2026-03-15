package com.healthcare.doctor.domain.services;

import com.healthcare.doctor.domain.contracts.DoctorRepositoryPort;
import com.healthcare.doctor.domain.entities.Doctor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Equivalente a Create{Module}Service.php en Laravel
// Implementa el ServicePort (contrato)
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateDoctorService {

    private final DoctorRepositoryPort repository;

    @Transactional
    public Doctor create(Doctor entity) {
        return repository.create(entity);
    }
}
