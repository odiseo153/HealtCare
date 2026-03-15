package com.healthcare.doctor;

// Equivalente a DoctorServiceProvider en Laravel
//
// En Laravel necesitas registrar manualmente el binding:
//   $this->app->bind(DoctorRepositoryPort::class, DoctorRepository::class);
//
// En Spring Boot ese binding es AUTOMÁTICO:
//   @Component en DoctorRepository es suficiente para que Spring
//   lo inyecte donde se pida un DoctorRepositoryPort.
//
// Este archivo existe solo si necesitas configuración especial del módulo.
// Si no necesitas nada extra, puedes eliminarlo.

import org.springframework.context.annotation.Configuration;

@Configuration
public class DoctorModuleConfig {
    // Spring resuelve los bindings automáticamente via @Component y @Service.
    // Agrega aquí @Bean si necesitas instanciación manual o configuración especial.
}
