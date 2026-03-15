package com.healthcare.user.domain.contracts;

import com.healthcare.user.domain.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserRepositoryPort {
    Page<User> getAll(Pageable pageable);
    Optional<User> findById(Long id);
    User create(User entity);
    User update(Long id, User entity);
    void delete(Long id);
}
