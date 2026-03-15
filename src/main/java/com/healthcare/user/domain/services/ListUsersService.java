package com.healthcare.user.domain.services;

import com.healthcare.user.domain.contracts.UserRepositoryPort;
import com.healthcare.user.domain.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListUsersService {

    private final UserRepositoryPort repository;

    @Transactional(readOnly = true)
    public Page<User> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }
}
