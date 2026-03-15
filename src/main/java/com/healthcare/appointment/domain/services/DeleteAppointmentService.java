package com.healthcare.appointment.domain.services;

import com.healthcare.appointment.domain.contracts.AppointmentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteAppointmentService {

    private final AppointmentRepositoryPort repository;
    private final FindByIdAppointmentService findByIdAppointmentService;

    @Transactional
    public void delete(Long id) {
        findByIdAppointmentService.find(id);
        repository.delete(id);
        log.info("Deleted appointment with id: {}", id);
    }
}
