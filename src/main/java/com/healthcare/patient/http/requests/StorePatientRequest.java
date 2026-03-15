package com.healthcare.patient.http.requests;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record StorePatientRequest(

    @NotBlank(message = "firstName is required")
    @Size(min = 2, max = 100)
    String firstName,

    @NotBlank(message = "lastName is required")
    @Size(min = 2, max = 100)
    String lastName,

    @NotBlank(message = "email is required")
    @Email(message = "invalid email format")
    String email,

    @NotBlank(message = "phone is required")
    @Pattern(regexp = "^[0-9]{7,15}$", message = "invalid phone format")
    String phone,

    @NotNull(message = "dateOfBirth is required")
    @Past(message = "dateOfBirth must be in a date of past")
    LocalDate dateOfBirth,

    @NotBlank(message = "bloodType is required")
    @Pattern(regexp = "^(O|A|B|AB)[+-]$", message = "invalid blood type")
    String bloodType,

    @NotBlank(message = "address is required")
    @Size(min = 5, max = 255)
    String address
) {}
