package com.healthcare.user.adapters.repositories;

import com.healthcare.user.domain.contracts.UserRepositoryPort;
import com.healthcare.user.domain.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepository implements UserRepositoryPort {

    private final UserJpaRepository jpaRepository;

    @Override
    public Page<User> getAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public User create(User entity) {
        return toDomain(jpaRepository.save(toEntity(entity)));
    }

    @Override
    public User update(Long id, User entity) {
        UserEntity existing = jpaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        existing.setEmail(entity.getEmail());
        existing.setPassword(entity.getPassword());
        existing.setRole(UserEntity.Role.valueOf(entity.getRole().name()));
        existing.setEnabled(entity.getEnabled());
        
        return toDomain(jpaRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        jpaRepository.deleteById(id);
    }

    // ── Mappers ───────────────────────────────────────────────
    private User toDomain(UserEntity e) {
        return User.builder()
                .id(e.getId())
                .email(e.getEmail())
                .password(e.getPassword())
                .role(User.Role.valueOf(e.getRole().name()))
                .enabled(e.getEnabled())
                .build();
    }

    private UserEntity toEntity(User d) {
        return UserEntity.builder()
                .id(d.getId())
                .email(d.getEmail())
                .password(d.getPassword())
                .role(UserEntity.Role.valueOf(d.getRole().name()))
                .enabled(d.getEnabled())
                .build();
    }
}
