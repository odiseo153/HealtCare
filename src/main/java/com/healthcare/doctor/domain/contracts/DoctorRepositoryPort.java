package com.healthcare.doctor.domain.contracts;

import com.healthcare.doctor.domain.entities.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DoctorRepositoryPort {
    Page<Doctor> getAll(Pageable pageable);
    Optional<Doctor> findById(Long id);
    Doctor create(Doctor entity);
    Doctor update(Long id, Doctor entity);
    void delete(Long id);
}
