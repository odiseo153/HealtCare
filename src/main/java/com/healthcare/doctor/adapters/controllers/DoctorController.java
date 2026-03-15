package com.healthcare.doctor.adapters.controllers;

import com.healthcare.doctor.domain.entities.Doctor;
import com.healthcare.doctor.domain.services.CreateDoctorService;
import com.healthcare.doctor.domain.services.DeleteDoctorService;
import com.healthcare.doctor.domain.services.FindByIdDoctorService;
import com.healthcare.doctor.domain.services.ListDoctorsService;
import com.healthcare.doctor.domain.services.UpdateDoctorService;
import com.healthcare.doctor.http.requests.StoreDoctorRequest;
import com.healthcare.doctor.http.requests.UpdateDoctorRequest;
import com.healthcare.doctor.http.resources.DoctorResource;
import com.healthcare.doctor.http.resources.DoctorResourceMapper;
import com.healthcare.shared.exception.ResourceNotFoundException;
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
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Doctor management")
public class DoctorController {

    private final FindByIdDoctorService findByIdDoctorService;
    private final ListDoctorsService    listDoctorsService;
    private final CreateDoctorService   createDoctorService;
    private final UpdateDoctorService   updateDoctorService;
    private final DeleteDoctorService   deleteDoctorService;
    private final DoctorResourceMapper  mapper;

    // ── GET /api/v1/doctors ───────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<Page<DoctorResource>> getAll(
            @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(mapper.toResourcePage(listDoctorsService.getAll(pageable)));
    }

    // ── GET /api/v1/doctors/{id} ──────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<DoctorResource> getById(@PathVariable Long id) {

        Doctor doctor = findByIdDoctorService.find(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));

        return ResponseEntity.ok(mapper.toResource(doctor));
    }

    // ── POST /api/v1/doctors ──────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<DoctorResource> create(@Valid @RequestBody StoreDoctorRequest request) {

        Doctor doctor = Doctor.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .available(true)
                .specialty(request.specialty())
                .licenseNumber(request.licenseNumber())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toResource(createDoctorService.create(doctor)));
    }

    // ── PUT /api/v1/doctors/{id} ──────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<DoctorResource> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDoctorRequest request) {

        Doctor doctor = Doctor.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .available(request.available())
                .specialty(request.specialty())
                .build();

        return ResponseEntity.ok(mapper.toResource(updateDoctorService.update(id, doctor)));
    }

    // ── DELETE /api/v1/doctors/{id} ───────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteDoctorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
