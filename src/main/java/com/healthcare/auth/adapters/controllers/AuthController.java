package com.healthcare.auth.adapters.controllers;

import com.healthcare.auth.domain.services.LoginAuthService;
import com.healthcare.auth.http.requests.LoginRequest;
import com.healthcare.auth.http.resources.AuthResource;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Login y logout")
public class AuthController {

    private final LoginAuthService loginAuthService;

    // Inyecta el tiempo de expiración del JWT desde application.properties
    // Equivalente a config('jwt.ttl') en Laravel
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // ── POST /api/v1/auth/login ───────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<AuthResource> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {

        AuthResource auth = loginAuthService.login(request);

        // Guarda el token en una cookie HttpOnly
        // Equivalente a que Laravel haga Auth::login($user) y ponga la sesión en una cookie
        response.addHeader(HttpHeaders.SET_COOKIE, buildJwtCookie(auth.getToken()).toString());

        return ResponseEntity.ok(auth);
    }

    // ── POST /api/v1/auth/logout ──────────────────────────────────────────────
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        // Borra la cookie poniendo maxAge=0
        // Equivalente a Auth::logout() en Laravel
        response.addHeader(HttpHeaders.SET_COOKIE, buildJwtCookie("").maxAge(0).build().toString());
        return ResponseEntity.noContent().build();
    }

    // ── Builder de la cookie JWT ──────────────────────────────────────────────
    private ResponseCookie.ResponseCookieBuilder buildJwtCookie(String value) {
        return ResponseCookie.from("jwt", value)
                .httpOnly(true)              // JavaScript NO puede leer esta cookie (seguridad XSS)
                .secure(false)               // ← true en producción con HTTPS
                .path("/")                   // válida para TODAS las rutas
                .maxAge(jwtExpiration / 1000) // convierte ms → segundos (86400 = 24h)
                .sameSite("Strict");         // protección CSRF
    }
}
