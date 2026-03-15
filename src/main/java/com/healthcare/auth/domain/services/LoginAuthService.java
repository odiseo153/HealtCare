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
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginAuthService {

    private final UserJpaRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    public AuthResource login(LoginRequest request) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", 0L));

        return AuthResource.builder()
                .token(jwtService.generateToken(user))
                .role(user.getRole().name())
                .build();
    }
}
