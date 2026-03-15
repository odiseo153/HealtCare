package com.healthcare.appointment.adapters.controllers;

import com.healthcare.appointment.domain.entities.Appointment;
import com.healthcare.appointment.domain.services.CreateAppointmentService;
import com.healthcare.appointment.domain.services.ListAppointmentsService;
import com.healthcare.appointment.domain.services.FindByIdAppointmentService;
import com.healthcare.appointment.domain.services.UpdateAppointmentService;
import com.healthcare.appointment.domain.services.DeleteAppointmentService;
import com.healthcare.appointment.http.requests.StoreAppointmentRequest;
import com.healthcare.appointment.http.resources.AppointmentResource;
import com.healthcare.appointment.http.resources.AppointmentResourceMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "appointment management")
public class AppointmentController {

    private final AppointmentResourceMapper mapper;
    private final ListAppointmentsService listAppointmentsService;
    private final FindByIdAppointmentService findByIdAppointmentService;
    private final CreateAppointmentService createAppointmentService;
    private final UpdateAppointmentService updateAppointmentService;
    private final DeleteAppointmentService deleteAppointmentService;

    @GetMapping
    public ResponseEntity<Page<AppointmentResource>> getAll(
            @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Appointment> appointments = listAppointmentsService.getAll(pageable);
        Page<AppointmentResource> response = mapper.toResourcePage(appointments);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResource> getById(@PathVariable Long id) {
        Appointment appointment = findByIdAppointmentService.find(id);
        AppointmentResource response = mapper.toResource(appointment);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<AppointmentResource> create(@Valid @RequestBody StoreAppointmentRequest request) {
        Appointment appointment = Appointment.builder()
                .patientId(request.patientId())
                .doctorId(request.doctorId())
                .scheduledAt(request.scheduledAt())
                .status(request.status())
                .reason(request.reason())
                .notes(request.notes())
                .created_at(request.scheduledAt())
                .build();

        AppointmentResource response = mapper.toResource(createAppointmentService.create(appointment));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResource> update(
            @PathVariable Long id,
            @Valid @RequestBody StoreAppointmentRequest request) {
        Appointment appointment = Appointment.builder()
                .patientId(request.patientId())
                .doctorId(request.doctorId())
                .scheduledAt(request.scheduledAt())
                .status(request.status())
                .reason(request.reason())
                .notes(request.notes())
                .build();

        AppointmentResource response = mapper.toResource(updateAppointmentService.update(id, appointment));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteAppointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
















