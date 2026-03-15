package com.healthcare.user;

// Equivalente a UserServiceProvider en Laravel
//
// En Laravel necesitas registrar manualmente el binding:
//   $this->app->bind(UserRepositoryPort::class, UserRepository::class);
//
// En Spring Boot ese binding es AUTOMÁTICO:
//   @Component en UserRepository es suficiente para que Spring
//   lo inyecte donde se pida un UserRepositoryPort.
//
// Este archivo existe solo si necesitas configuración especial del módulo.
// Si no necesitas nada extra, puedes eliminarlo.

import org.springframework.context.annotation.Configuration;

@Configuration
public class UserModuleConfig {
    // Spring resuelve los bindings automáticamente via @Component y @Service.
    // Agrega aquí @Bean si necesitas instanciación manual o configuración especial.
}
