package com.healthcare.patient.adapters.controllers;

import com.healthcare.patient.domain.entities.Patient;
import com.healthcare.patient.domain.services.CreatePatientService;
import com.healthcare.patient.domain.services.FindByIdPatientService;
import com.healthcare.patient.domain.services.ListPatientsService;
import com.healthcare.patient.domain.services.UpdatePatientService;
import com.healthcare.patient.domain.services.DeletePatientService;
import com.healthcare.patient.http.requests.StorePatientRequest;
import com.healthcare.patient.http.resources.PatientResource;
import com.healthcare.patient.http.resources.PatientResourceMapper;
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
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "patient management")
public class PatientController {

    private final PatientResourceMapper mapper;
    private final CreatePatientService createPatientService;
    private final FindByIdPatientService findPatientService;
    private final ListPatientsService listPatientsService;
    private final UpdatePatientService updatePatientService;
    private final DeletePatientService deletePatientService;

    @GetMapping
    public ResponseEntity<Page<PatientResource>> getAll(
            @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Patient> patients = listPatientsService.getAll(pageable);
        Page<PatientResource> response = mapper.toResourcePage(patients);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResource> getById(@PathVariable Long id) {
        Patient patient = findPatientService.find(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", id));
        return ResponseEntity.ok(mapper.toResource(patient));
    }

    @PostMapping
    public ResponseEntity<PatientResource> create(@Valid @RequestBody StorePatientRequest request) {
        Patient patient = Patient.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .dateOfBirth(request.dateOfBirth())
                .bloodType(request.bloodType())
                .address(request.address())
                .active(true)
                .build();

        PatientResource response = mapper.toResource(createPatientService.create(patient));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientResource> update(
            @PathVariable Long id,
            @Valid @RequestBody StorePatientRequest request) {
        Patient patient = Patient.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .dateOfBirth(request.dateOfBirth())
                .bloodType(request.bloodType())
                .address(request.address())
                .active(true)
                .build();

        PatientResource response = mapper.toResource(updatePatientService.update(id, patient));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deletePatientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}






