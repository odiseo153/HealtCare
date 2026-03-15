package com.healthcare.doctor.adapters.repositories;

import com.healthcare.doctor.domain.contracts.DoctorRepositoryPort;
import com.healthcare.doctor.domain.entities.Doctor;
import com.healthcare.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DoctorRepository implements DoctorRepositoryPort {

    private final DoctorJpaRepository jpaRepository;

    @Override
    public Page<Doctor> getAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    @Override
    public Optional<Doctor> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Doctor create(Doctor entity) {
        return toDomain(jpaRepository.save(toEntity(entity)));
    }

    @Override
    public Doctor update(Long id, Doctor entity) {
        DoctorEntity existing = jpaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
        
        existing.setFirstName(entity.getFirstName());
        existing.setLastName(entity.getLastName());
        existing.setEmail(entity.getEmail());
        existing.setPhone(entity.getPhone());
        existing.setAvailable(entity.getAvailable());
        existing.setSpecialty(entity.getSpecialty());
        
        return toDomain(jpaRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        jpaRepository.deleteById(id);
    }

    // ── Mappers ───────────────────────────────────────────────
    private Doctor toDomain(DoctorEntity e) {
        return Doctor.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .available(e.getAvailable())
                .specialty(e.getSpecialty())
                .licenseNumber(e.getLicenseNumber())
                .build();
    }

    private DoctorEntity toEntity(Doctor d) {
        return DoctorEntity.builder()
                .id(d.getId())
                .firstName(d.getFirstName())
                .lastName(d.getLastName())
                .email(d.getEmail())
                .phone(d.getPhone())
                .available(d.getAvailable())
                .specialty(d.getSpecialty())
                .licenseNumber(d.getLicenseNumber())
                .build();
    }
}
