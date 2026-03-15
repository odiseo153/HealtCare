package com.healthcare.doctor.adapters.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DoctorJpaRepository extends JpaRepository<DoctorEntity, Long> , JpaSpecificationExecutor<DoctorEntity> {
    // TODO: agregar queries personalizados si los necesitas

}
