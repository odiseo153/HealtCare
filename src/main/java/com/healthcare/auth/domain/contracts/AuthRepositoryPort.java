package com.healthcare.auth.domain.contracts;

import com.healthcare.auth.domain.entities.Auth;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

// Equivalente a tu {Module}RepositoryPort en Laravel
// El dominio define este contrato — la infraestructura lo implementa
public interface AuthRepositoryPort {
    Page<Auth> getAll(Pageable pageable);
    Optional<Auth> findById(Long id);
    Auth create(Auth entity);
}
