package com.healthcare.doctor.domain.services;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import com.healthcare.doctor.domain.contracts.DoctorRepositoryPort;
import com.healthcare.shared.exception.BusinessRuleException;
import com.healthcare.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteDoctorService {

    private final DoctorRepositoryPort repository;
    private final AppointmentRepositoryPort Appointment_repository;

    @Transactional
    public void delete(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));

        if(Appointment_repository.doctorHasFutureAppointment(id))
            throw new BusinessRuleException("The doctor cant be eliminated because has Appointment in Schedule or CONFIRMED ");


        repository.delete(id);
    }
}
