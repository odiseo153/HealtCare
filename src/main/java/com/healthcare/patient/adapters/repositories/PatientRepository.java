package com.healthcare.patient.adapters.repositories;

import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import com.healthcare.patient.domain.entities.Patient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PatientRepository implements PatientRepositoryPort {

    private final PatientJpaRepository jpaRepository;

    @Override
    public Page<Patient> getAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    @Override
    public Optional<Patient> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Patient create(Patient entity) {
        return toDomain(jpaRepository.save(toEntity(entity)));
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public Patient update(Long id, Patient entity) {
        PatientEntity existing = jpaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));
        
        existing.setFirstName(entity.getFirstName());
        existing.setLastName(entity.getLastName());
        existing.setEmail(entity.getEmail());
        existing.setPhone(entity.getPhone());
        existing.setDateOfBirth(entity.getDateOfBirth());
        existing.setBloodType(entity.getBloodType());
        existing.setAddress(entity.getAddress());
        existing.setActive(entity.getActive());
        
        return toDomain(jpaRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        jpaRepository.deleteById(id);
    }

    // ── Mappers ───────────────────────────────────────────────
    private Patient toDomain(PatientEntity e) {
        return Patient.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .dateOfBirth(e.getDateOfBirth())
                .bloodType(e.getBloodType())
                .address(e.getAddress())
                .active(e.getActive())
                .deleteAt(e.getDeletedAt())
                .build();
    }

    private PatientEntity toEntity(Patient d) {
        return PatientEntity.builder()
                .id(d.getId())
                .firstName(d.getFirstName())
                .lastName(d.getLastName())
                .email(d.getEmail())
                .phone(d.getPhone())
                .dateOfBirth(d.getDateOfBirth())
                .bloodType(d.getBloodType())
                .address(d.getAddress())
                .active(d.getActive())
                .deletedAt(d.getDeleteAt())
                .build();
    }
}
