package com.healthcare.appointment.domain.services;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import com.healthcare.appointment.domain.entities.Appointment;
import com.healthcare.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindByIdAppointmentService {

    private final AppointmentRepositoryPort repository;

    @Transactional(readOnly = true)
    public Appointment find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
    }
}
