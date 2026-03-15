// doctor/http/resources/DoctorResourceMapper.java
package com.healthcare.doctor.http.resources;

import com.healthcare.doctor.domain.entities.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DoctorResourceMapper {

    // convierte un solo Doctor
    public DoctorResource toResource(Doctor doctor) {
        return DoctorResource.builder()
                .id(doctor.getId())
                .firstName(doctor.getFirstName())
                .lastName(doctor.getLastName())
                .email(doctor.getEmail())
                .phone(doctor.getPhone())
                .specialty(doctor.getSpecialty())
                .licenseNumber(doctor.getLicenseNumber())
                .available(doctor.getAvailable())
                .build();
    }

    // convierte un Optional<Doctor> (lanza NoSuchElementException si vacío)
    public DoctorResource toResource(Optional<Doctor> doctor) {
        return toResource(doctor.orElseThrow());
    }

    // convierte una página de Doctors
    public Page<DoctorResource> toResourcePage(Page<Doctor> doctors) {
        return doctors.map(this::toResource);
    }
}
