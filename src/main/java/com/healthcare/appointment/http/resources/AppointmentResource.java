package com.healthcare.appointment.http.resources;

import com.healthcare.appointment.domain.entities.Appointment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResource {

    private Long id;
    private Long patientId;
    private Long doctorId;
    private LocalDateTime scheduledAt;
    private Appointment.Status status;
    private String reason;
    private String notes;
}
