package com.healthcare.auth.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// POJO puro — sin @Entity, sin Spring, sin JPA
// Equivalente a tu Domain/Entities/{Module}.php
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Auth {

    private Long id;
    // TODO: agregar los campos del dominio

    // TODO: agregar lógica de negocio aquí si aplica
    // Ej: public String getFullName() { return firstName + " " + lastName; }
}
