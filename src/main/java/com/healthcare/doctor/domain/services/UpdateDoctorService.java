package com.healthcare.doctor.domain.services;

import com.healthcare.doctor.domain.contracts.DoctorRepositoryPort;
import com.healthcare.doctor.domain.entities.Doctor;
import com.healthcare.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateDoctorService {

    private final DoctorRepositoryPort repository;

    @Transactional
    public Doctor update(Long id, Doctor entity) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));

        return repository.update(id, entity);
    }
}
