package com.healthcare.appointment.domain.services;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import com.healthcare.appointment.domain.entities.Appointment;
import com.healthcare.shared.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateAppointmentService {

    private final AppointmentRepositoryPort      repository;
    private final FindByIdAppointmentService     findByIdAppointmentService;

    @Transactional
    public Appointment update(Long id, Appointment incoming) {

        // Obtiene el estado actual desde la DB
        Appointment current = findByIdAppointmentService.find(id);

        validateStatusTransition(current, incoming);
        validateNotes(incoming);
        validateDoctorSchedule(id, incoming);

        log.info("Updating appointment id={} status={} → {}",
                id, current.getStatus(), incoming.getStatus());

        return repository.update(id, incoming);
    }

    // ── Reglas 2 y 3: transiciones de estado permitidas ──────────────────────
    private void validateStatusTransition(Appointment current, Appointment incoming) {

        Appointment.Status from = current.getStatus();
        Appointment.Status to   = incoming.getStatus();

        // Regla 2: Solo se puede CONFIRMAR una cita en estado SCHEDULED
        if (to == Appointment.Status.CONFIRMED && from != Appointment.Status.SCHEDULED) {
            throw new BusinessRuleException(
                    "Appointment can only be confirmed when in SCHEDULED status (current: " + from + ")");
        }

        // Regla 3: Solo se puede COMPLETAR una cita en estado CONFIRMED
        if (to == Appointment.Status.COMPLETED && from != Appointment.Status.CONFIRMED) {
            throw new BusinessRuleException(
                    "Appointment can only be completed when in CONFIRMED status (current: " + from + ")");
        }
    }

    // ── Regla 4: Notas clínicas solo al completar ─────────────────────────────
    private void validateNotes(Appointment incoming) {
        boolean hasNotes   = incoming.getNotes() != null && !incoming.getNotes().isBlank();
        boolean completing = incoming.getStatus() == Appointment.Status.COMPLETED;

        if (hasNotes && !completing) {
            throw new BusinessRuleException(
                    "Clinical notes can only be added when completing an appointment (status must be COMPLETED)");
        }
    }

    // ── Regla 1: Médico sin doble-booking en el mismo horario ─────────────────
    private void validateDoctorSchedule(Long currentId, Appointment incoming) {
        if (repository.doctorHasConflictingAppointment(
                incoming.getDoctorId(), incoming.getScheduledAt(), currentId)) {
            throw new BusinessRuleException(
                    "Doctor with id " + incoming.getDoctorId()
                    + " already has an appointment scheduled at " + incoming.getScheduledAt());
        }
    }
}
