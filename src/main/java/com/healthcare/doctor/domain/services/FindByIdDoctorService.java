package com.healthcare.doctor.domain.services;

import com.healthcare.doctor.domain.contracts.DoctorRepositoryPort;
import com.healthcare.doctor.domain.entities.Doctor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FindByIdDoctorService {

    private final DoctorRepositoryPort repository;

    @Transactional
    public Optional<Doctor> find(Long id) {
        return repository.findById(id);
    }
}
