package com.healthcare.user.domain.services;

import com.healthcare.user.domain.contracts.UserRepositoryPort;
import com.healthcare.user.domain.contracts.UserServicePort;
import com.healthcare.user.domain.entities.User;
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
public class CreateUserService implements UserServicePort {

    private final UserRepositoryPort repository;

    @Override
    @Transactional(readOnly = true)
    public Page<User> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new com.healthcare.shared.exception.ResourceNotFoundException("User", id));
    }

    @Override
    @Transactional
    public User create(User entity) {
        log.info("Creating user");
        // TODO: agregar validaciones de negocio antes de guardar
        return repository.create(entity);
    }

    @Override
    @Transactional
    public User update(Long id, User entity) {
        findById(id); // valida que existe
        log.info("Updating user with id: {}", id);
        return repository.update(id, entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id); // valida que existe
        repository.delete(id);
        log.info("Deleted user with id: {}", id);
    }
}
