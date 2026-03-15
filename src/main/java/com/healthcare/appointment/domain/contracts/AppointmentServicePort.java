package com.healthcare.appointment.domain.contracts;

import com.healthcare.appointment.domain.entities.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Equivalente al Service de Laravel pero como contrato (interface)
// Los Controllers dependen de este contrato, no de la implementación
public interface AppointmentServicePort {
    Page<Appointment> getAll(Pageable pageable);
    Appointment findById(Long id);
    Appointment create(Appointment entity);
    Appointment update(Long id, Appointment entity);
    void delete(Long id);
}
