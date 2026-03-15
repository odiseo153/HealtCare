package com.healthcare.doctor.domain.services;


import com.healthcare.doctor.domain.contracts.DoctorRepositoryPort;
import com.healthcare.doctor.domain.entities.Doctor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
@RequiredArgsConstructor
public class ListDoctorsService {
    private final DoctorRepositoryPort repository;

    @Transactional
    public Page<Doctor> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }
}
