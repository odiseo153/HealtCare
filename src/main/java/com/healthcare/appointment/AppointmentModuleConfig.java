package com.healthcare.appointment;

// Equivalente a AppointmentServiceProvider en Laravel
//
// En Laravel necesitas registrar manualmente el binding:
//   $this->app->bind(AppointmentRepositoryPort::class, AppointmentRepository::class);
//
// En Spring Boot ese binding es AUTOMÁTICO:
//   @Component en AppointmentRepository es suficiente para que Spring
//   lo inyecte donde se pida un AppointmentRepositoryPort.
//
// Este archivo existe solo si necesitas configuración especial del módulo.
// Si no necesitas nada extra, puedes eliminarlo.

import org.springframework.context.annotation.Configuration;

@Configuration
public class AppointmentModuleConfig {
    // Spring resuelve los bindings automáticamente via @Component y @Service.
    // Agrega aquí @Bean si necesitas instanciación manual o configuración especial.
}
