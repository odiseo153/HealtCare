package com.healthcare.doctor.http.requests;

import jakarta.validation.constraints.*;

public record UpdateDoctorRequest(

        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email,

        @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$", message = "Phone format is invalid")
        String phone,

        @NotBlank(message = "Specialty is required")
        @Size(max = 100, message = "Specialty must be at most 100 characters")
        String specialty,

        @NotNull(message = "Available status is required")
        Boolean available
) {}
