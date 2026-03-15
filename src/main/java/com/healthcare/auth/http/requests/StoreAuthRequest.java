package com.healthcare.auth.http.requests;

import jakarta.validation.constraints.NotNull;

// Equivalente a Store{Module}Request extends FormRequest en Laravel
// En Spring usamos records con anotaciones de Jakarta Validation
public record StoreAuthRequest(

    @NotNull(message = "id is required")
    Long id

    // TODO: reemplazar con los campos reales y sus validaciones
    // Ej:
    // @NotBlank(message = "name is required")
    // @Size(min = 2, max = 100)
    // String name,
    //
    // @Email(message = "invalid email format")
    // String email
) {}
