package com.healthcare.auth.domain.services;

import com.healthcare.auth.http.requests.LoginRequest;
import com.healthcare.auth.http.resources.AuthResource;
import com.healthcare.shared.config.JwtService;
import com.healthcare.shared.exception.ResourceNotFoundException;
import com.healthcare.user.adapters.repositories.UserEntity;
import com.healthcare.user.adapters.repositories.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// auth/domain/services/AuthService.java
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    public AuthResource login(LoginRequest request) {

        // 1. Autenticar — si falla lanza BadCredentialsException automáticamente
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        // 2. Cargar el usuario
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", 0L));

        // 3. Generar y retornar el token
        return AuthResource.builder()
                .token(jwtService.generateToken(user))
                .role(user.getRole().name())
                .build();
    }
}