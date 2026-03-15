package com.healthcare.patient;

// Equivalente a PatientServiceProvider en Laravel
//
// En Laravel necesitas registrar manualmente el binding:
//   $this->app->bind(PatientRepositoryPort::class, PatientRepository::class);
//
// En Spring Boot ese binding es AUTOMÁTICO:
//   @Component en PatientRepository es suficiente para que Spring
//   lo inyecte donde se pida un PatientRepositoryPort.
//
// Este archivo existe solo si necesitas configuración especial del módulo.
// Si no necesitas nada extra, puedes eliminarlo.

import org.springframework.context.annotation.Configuration;

@Configuration
public class PatientModuleConfig {
    // Spring resuelve los bindings automáticamente via @Component y @Service.
    // Agrega aquí @Bean si necesitas instanciación manual o configuración especial.
}
