package com.healthcare.patient.adapters.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientJpaRepository extends JpaRepository<PatientEntity, Long> {
    boolean existsByEmail(String email);
}
