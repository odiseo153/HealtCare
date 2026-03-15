package com.healthcare.appointment.domain.services;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import com.healthcare.appointment.domain.entities.Appointment;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListAppointmentsService {

    private final AppointmentRepositoryPort repository;

    @Transactional(readOnly = true)
    public Page<Appointment> getAll(Pageable pageable) {
        return repository.getAll(pageable);
    }
}
