package com.healthcare.auth.adapters.repositories;

import com.healthcare.auth.domain.contracts.AuthRepositoryPort;
import com.healthcare.auth.domain.entities.Auth;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AuthRepository implements AuthRepositoryPort {

    private final AuthJpaRepository jpaRepository;

    @Override
    public Page<Auth> getAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    @Override
    public Optional<Auth> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Auth create(Auth entity) {
        return toDomain(jpaRepository.save(toEntity(entity)));
    }

    // ── Mappers ───────────────────────────────────────────────
    private Auth toDomain(AuthEntity e) {
        return Auth.builder()
                .id(e.getId())
                // TODO: mapear el resto de campos
                .build();
    }

    private AuthEntity toEntity(Auth d) {
        return AuthEntity.builder()
                .id(d.getId())
                // TODO: mapear el resto de campos
                .build();
    }
}
