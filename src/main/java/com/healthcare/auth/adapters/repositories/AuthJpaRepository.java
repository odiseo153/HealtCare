package com.healthcare.auth.adapters.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthJpaRepository extends JpaRepository<AuthEntity, Long> {
    // TODO: agregar queries personalizados si los necesitas
}
