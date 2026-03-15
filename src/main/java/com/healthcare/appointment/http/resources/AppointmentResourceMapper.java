package com.healthcare.appointment.http.resources;

import com.healthcare.appointment.domain.entities.Appointment;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Page;

@Component
public class AppointmentResourceMapper {

    public AppointmentResource toResource(Appointment appointment) {
        return AppointmentResource.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .scheduledAt(appointment.getScheduledAt())
                .status(appointment.getStatus())
                .reason(appointment.getReason())
                .notes(appointment.getNotes())
                .build();
    }

    public Page<AppointmentResource> toResourcePage(Page<Appointment> appointments) {
        return appointments.map(this::toResource);
    }
}
