package com.healthcare.user.domain.services;

import com.healthcare.shared.exception.ResourceNotFoundException;
import com.healthcare.user.domain.contracts.UserRepositoryPort;
import com.healthcare.user.domain.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindByIdUserService {

    private final UserRepositoryPort repository;

    @Transactional(readOnly = true)
    public User find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
