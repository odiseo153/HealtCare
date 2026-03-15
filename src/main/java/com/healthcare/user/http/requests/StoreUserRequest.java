package com.healthcare.user.http.requests;

import com.healthcare.user.domain.entities.User;
import jakarta.validation.constraints.*;

public record StoreUserRequest(

    @NotBlank(message = "email is required")
    @Email(message = "invalid email format")
    String email,

    @NotBlank(message = "password is required")
    @Size(min = 8, message = "password must be at least 8 characters")
    String password,

    @NotNull(message = "role is required")
    User.Role role
) {}
