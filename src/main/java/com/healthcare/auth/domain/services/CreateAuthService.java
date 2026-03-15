package com.healthcare.auth.domain.services;

import com.healthcare.auth.domain.contracts.AuthRepositoryPort;
import com.healthcare.auth.domain.contracts.AuthServicePort;
import com.healthcare.auth.domain.entities.Auth;
import com.healthcare.shared.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Equivalente a Create{Module}Service.php en Laravel
// Implementa el ServicePort (contrato)
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateAuthService implements AuthServicePort {

    private final AuthRepositoryPort repository;

    @Override
    @Transactional(readOnly = true)
    public Page<Auth> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Auth findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new com.healthcare.shared.exception.ResourceNotFoundException("Auth", id));
    }

    @Override
    @Transactional
    public Auth create(Auth entity) {
        log.info("Creating auth");
        // TODO: agregar validaciones de negocio antes de guardar
        return repository.create(entity);
    }

    @Override
    @Transactional
    public Auth update(Long id, Auth entity) {
        findById(id); // valida que existe
        // TODO: implementar lógica de actualización
        return repository.create(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id); // valida que existe
        // TODO: implementar eliminación
        log.info("Deleted auth with id: {}", id);
    }
}
