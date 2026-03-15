package com.healthcare.appointment.domain.contracts;

import com.healthcare.appointment.domain.entities.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AppointmentRepositoryPort {
    Page<Appointment> getAll(Pageable pageable);
    Optional<Appointment> findById(Long id);
    Appointment create(Appointment entity);
    Appointment update(Long id, Appointment entity);
    boolean doctorHasFutureAppointment(Long doctorId);
    // excludeId: pasar 0L en create, el propio id en update
    boolean doctorHasConflictingAppointment(Long doctorId, LocalDateTime scheduledAt, Long excludeId);
    void delete(Long id);
}
