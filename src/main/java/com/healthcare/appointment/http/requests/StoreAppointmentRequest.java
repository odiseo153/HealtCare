package com.healthcare.appointment.http.requests;

import com.healthcare.appointment.domain.entities.Appointment;
import com.healthcare.appointment.http.validations.EntityIsActive;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record StoreAppointmentRequest(

    @NotNull(message = "patientId is required")
    @EntityIsActive(table = "patients", message = "Patient does not exist or is inactive")
    Long patientId,

    @NotNull(message = "doctorId is required")
    @EntityIsActive(table = "doctors", message = "Doctor does not exist or is inactive")
    Long doctorId,

    @NotNull(message = "scheduledAt is required")
    @FutureOrPresent(message = "scheduledAt must be in the future")
    LocalDateTime scheduledAt,

    @NotNull(message = "status is required")
    Appointment.Status status,

    @NotBlank(message = "reason is required")
    @Size(min = 5, max = 500)
    String reason,

    @Size(max = 500)
    String notes
) {}
