package com.healthcare.user.domain.contracts;

import com.healthcare.user.domain.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Equivalente al Service de Laravel pero como contrato (interface)
// Los Controllers dependen de este contrato, no de la implementación
public interface UserServicePort {
    Page<User> getAll(Pageable pageable);
    User findById(Long id);
    User create(User entity);
    User update(Long id, User entity);
    void delete(Long id);
}
