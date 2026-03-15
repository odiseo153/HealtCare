package com.healthcare.patient.http.resources;

import com.healthcare.patient.domain.entities.Patient;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Page;

import java.util.Optional;

@Component
public class PatientResourceMapper {

    public PatientResource toResource(Patient patient) {
        return PatientResource.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .dateOfBirth(patient.getDateOfBirth())
                .bloodType(patient.getBloodType())
                .address(patient.getAddress())
                .active(patient.getActive())
                .build();
    }

    public PatientResource toResource(Optional<Patient> patient) {
        return patient.map(value -> PatientResource.builder()
                .id(value.getId())
                .firstName(value.getFirstName())
                .lastName(value.getLastName())
                .email(value.getEmail())
                .phone(value.getPhone())
                .dateOfBirth(value.getDateOfBirth())
                .bloodType(value.getBloodType())
                .address(value.getAddress())
                .active(value.getActive())
                .build()).orElse(null);

    }

    public Page<PatientResource> toResourcePage(Page<Patient> patients) {
        return patients.map(this::toResource);
    }
}
