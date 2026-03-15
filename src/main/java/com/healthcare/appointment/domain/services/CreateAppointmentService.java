package com.healthcare.appointment.domain.services;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import com.healthcare.appointment.domain.contracts.AppointmentServicePort;
import com.healthcare.appointment.domain.entities.Appointment;
import com.healthcare.patient.domain.contracts.PatientRepositoryPort;
import com.healthcare.shared.exception.BusinessRuleException;
import com.healthcare.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateAppointmentService implements AppointmentServicePort {

    private final AppointmentRepositoryPort repository;
    private final PatientRepositoryPort     patientRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Appointment> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Appointment findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
    }

    @Override
    @Transactional
    public Appointment create(Appointment entity) {

        // ── Regla 5: Paciente desactivado no puede agendar citas ─────────────
        patientRepository.findById(entity.getPatientId())
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .orElseThrow(() -> new BusinessRuleException(
                        "Patient with id " + entity.getPatientId() + " is inactive and cannot schedule appointments"));

        // ── Regla 1: El médico no puede tener dos citas en el mismo horario ──
        if (repository.doctorHasConflictingAppointment(entity.getDoctorId(), entity.getScheduledAt(), 0L)) {
            throw new BusinessRuleException(
                    "Doctor with id " + entity.getDoctorId() + " already has an appointment scheduled at " + entity.getScheduledAt());
        }

        log.info("Creating appointment for patient={} doctor={} at={}",
                entity.getPatientId(), entity.getDoctorId(), entity.getScheduledAt());

        return repository.create(entity);
    }

    @Override
    @Transactional
    public Appointment update(Long id, Appointment entity) {
        findById(id);
        return repository.update(id, entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id);
        repository.delete(id);
    }
}
