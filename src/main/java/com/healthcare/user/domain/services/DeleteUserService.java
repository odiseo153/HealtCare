package com.healthcare.user.domain.services;

import com.healthcare.user.domain.contracts.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteUserService {

    private final UserRepositoryPort repository;
    private final FindByIdUserService findByIdUserService;

    @Transactional
    public void delete(Long id) {
        findByIdUserService.find(id);
        repository.delete(id);
        log.info("Deleted user with id: {}", id);
    }
}
