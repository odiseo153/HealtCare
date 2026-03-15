package com.healthcare.auth.http.resources;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Equivalente a {Module}Resource extends JsonResource en Laravel
// Transforma el dominio en la respuesta JSON que el cliente recibe
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResource {

    private String token;
    private String role;
}
