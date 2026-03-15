package com.healthcare.shared.config;

import com.healthcare.user.adapters.repositories.UserJpaRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.LocalDateTime;

// shared/config/SecurityConfig.java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserJpaRepository userRepository;

    // ── Rutas públicas (equivalente a las rutas fuera de auth:api en Laravel) ──
    private static final String[] PUBLIC_ROUTES = {
            "/api/v1/auth/**",    // login y register
            "/swagger-ui/**",     // documentación
            "/swagger-ui.html",
            "/v3/api-docs/**"
    };

    // ── Equivalente al Http/Kernel.php + RouteServiceProvider de Laravel ──────
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilters jwtFilter) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // ── Equivalente al middleware auth:api de Laravel ──────────────
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(PUBLIC_ROUTES).permitAll()  // sin token
                    .anyRequest().authenticated()                // token obligatorio
            )

            // ── Equivalente al JwtMiddleware de Laravel ────────────────────
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

            // ── Respuestas JSON para errores de autenticación/autorización ─
            .exceptionHandling(ex -> ex

                    // 401: sin token o token inválido
                    // (equivalente a unauthenticated() en Handler de Laravel)
                    .authenticationEntryPoint((request, response, authException) -> {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json");
                        response.getWriter().write("""
                            {"status":401,"error":"Unauthorized","message":"Authentication required: no valid token provided","path":"%s","timestamp":"%s"}
                            """.formatted(request.getRequestURI(), LocalDateTime.now()));
                    })

                    // 403: autenticado pero sin permisos
                    // (equivalente a abort(403) / Gate::denies() en Laravel)
                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        response.getWriter().write("""
                            {"status":403,"error":"Forbidden","message":"You don't have permission to access this resource","path":"%s","timestamp":"%s"}
                            """.formatted(request.getRequestURI(), LocalDateTime.now()));
                    })
            );

        return http.build();
    }

    // ── Equivalente al Guard de Laravel ───────────────────────────────────────
    @Bean
    public JwtAuthenticationFilters jwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        return new JwtAuthenticationFilters(jwtService, userDetailsService);
    }

    // ── Equivalente al UserProvider de Laravel (busca el usuario por email) ───
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    // ── Necesario para autenticar credenciales en LoginAuthService ────────────
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── BCrypt (equivalente a Hash::make() / Hash::check() en Laravel) ────────
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
