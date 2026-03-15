package com.healthcare.user.domain.services;

import com.healthcare.user.domain.contracts.UserRepositoryPort;
import com.healthcare.user.domain.entities.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateUserService {

    private final UserRepositoryPort repository;
    private final FindByIdUserService findByIdUserService;

    @Transactional
    public User update(Long id, User entity) {
        findByIdUserService.find(id);
        log.info("Updating user with id: {}", id);
        return repository.update(id, entity);
    }
}
