package com.healthcare.appointment.adapters.repositories;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import com.healthcare.appointment.domain.entities.Appointment;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AppointmentRepository implements AppointmentRepositoryPort {

    private final AppointmentJpaRepository jpaRepository;

    @Override
    public Page<Appointment> getAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    @Override
    public Optional<Appointment> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Appointment create(Appointment entity) {
        return toDomain(jpaRepository.save(toEntity(entity)));
    }

    @Override
    public boolean doctorHasFutureAppointment(Long doctorId) {
        Long count = jpaRepository.countFutureAppointmentsByDoctorId(doctorId);
        return count != null && count > 0;
    }

    @Override
    public boolean doctorHasConflictingAppointment(Long doctorId, LocalDateTime scheduledAt, Long excludeId) {
        Long count = jpaRepository.countConflictingAppointments(doctorId, scheduledAt, excludeId);
        return count != null && count > 0;
    }


    @Override
    public Appointment update(Long id, Appointment entity) {
        AppointmentEntity existing = jpaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));
        
        existing.setPatientId(entity.getPatientId());
        existing.setDoctorId(entity.getDoctorId());
        existing.setScheduledAt(entity.getScheduledAt());
        existing.setStatus(AppointmentEntity.Status.valueOf(entity.getStatus().name()));
        existing.setReason(entity.getReason());
        existing.setNotes(entity.getNotes());
        
        return toDomain(jpaRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        jpaRepository.deleteById(id);
    }

    // ── Mappers ───────────────────────────────────────────────
    private Appointment toDomain(AppointmentEntity e) {
        return Appointment.builder()
                .id(e.getId())
                .patientId(e.getPatientId())
                .doctorId(e.getDoctorId())
                .scheduledAt(e.getScheduledAt())
                .status(Appointment.Status.valueOf(e.getStatus().name()))
                .reason(e.getReason())
                .notes(e.getNotes())
                .build();
    }

    private AppointmentEntity toEntity(Appointment d) {
        return AppointmentEntity.builder()
                .id(d.getId())
                .patientId(d.getPatientId())
                .doctorId(d.getDoctorId())
                .scheduledAt(d.getScheduledAt())
                .status(AppointmentEntity.Status.valueOf(d.getStatus().name()))
                .reason(d.getReason())
                .notes(d.getNotes())
                .build();
    }
}
