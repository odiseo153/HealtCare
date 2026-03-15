package com.healthcare.auth.domain.contracts;

import com.healthcare.auth.domain.entities.Auth;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Equivalente al Service de Laravel pero como contrato (interface)
// Los Controllers dependen de este contrato, no de la implementación
public interface AuthServicePort {
    Page<Auth> getAll(Pageable pageable);
    Auth findById(Long id);
    Auth create(Auth entity);
    Auth update(Long id, Auth entity);
    void delete(Long id);
}
