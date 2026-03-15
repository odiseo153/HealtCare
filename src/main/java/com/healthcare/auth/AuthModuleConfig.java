package com.healthcare.auth;

// Equivalente a AuthServiceProvider en Laravel
//
// En Laravel necesitas registrar manualmente el binding:
//   $this->app->bind(AuthRepositoryPort::class, AuthRepository::class);
//
// En Spring Boot ese binding es AUTOMÁTICO:
//   @Component en AuthRepository es suficiente para que Spring
//   lo inyecte donde se pida un AuthRepositoryPort.
//
// Este archivo existe solo si necesitas configuración especial del módulo.
// Si no necesitas nada extra, puedes eliminarlo.

import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthModuleConfig {
    // Spring resuelve los bindings automáticamente via @Component y @Service.
    // Agrega aquí @Bean si necesitas instanciación manual o configuración especial.
}
