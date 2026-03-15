package com.healthcare.appointment.adapters.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AppointmentJpaRepository extends JpaRepository<AppointmentEntity, Long> {

    // ── Verifica si el médico tiene citas activas en el futuro ────────────────
    @Query("""
        SELECT COUNT(a) FROM AppointmentEntity a
        WHERE a.doctorId = :doctorId
        AND a.scheduledAt > CURRENT_TIMESTAMP
        AND a.status IN (
            com.healthcare.appointment.adapters.repositories.AppointmentEntity.Status.SCHEDULED,
            com.healthcare.appointment.adapters.repositories.AppointmentEntity.Status.CONFIRMED
        )
    """)
    Long countFutureAppointmentsByDoctorId(@Param("doctorId") Long doctorId);

    // ── Regla 1: Médico sin doble-booking en el mismo horario ─────────────────
    // excludeId: pasar 0L en create (ninguna cita tiene id=0), el propio id en update
    @Query("""
        SELECT COUNT(a) FROM AppointmentEntity a
        WHERE a.doctorId    = :doctorId
        AND   a.scheduledAt = :scheduledAt
        AND   a.id         <> :excludeId
        AND   a.status NOT IN (
            com.healthcare.appointment.adapters.repositories.AppointmentEntity.Status.CANCELLED,
            com.healthcare.appointment.adapters.repositories.AppointmentEntity.Status.NO_SHOW
        )
    """)
    Long countConflictingAppointments(
            @Param("doctorId")     Long          doctorId,
            @Param("scheduledAt")  LocalDateTime scheduledAt,
            @Param("excludeId")    Long          excludeId
    );
}
