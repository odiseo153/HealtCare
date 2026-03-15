package com.healthcare.shared.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Equivalente al JwtMiddleware de Laravel — se ejecuta en cada request
@RequiredArgsConstructor
public class JwtAuthenticationFilters extends OncePerRequestFilter {

    private final JwtService         jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest  request,
                                    HttpServletResponse response,
                                    FilterChain         filterChain)
            throws ServletException, IOException {

        // 1. Extraer el token: primero del header, luego de la cookie
        //    Equivalente al Middleware que lee el token de la request en Laravel
        String token = extractToken(request);

        // 2. Si no hay token, dejar pasar (Spring Security decide si el endpoint requiere auth)
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extraer el email del payload del token
        String email = jwtService.extractEmail(token);

        // 4. Si hay email y aún no hay usuario autenticado en el contexto
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 5. Buscar el usuario en base de datos
            //    Equivalente a Auth::user() en Laravel después de que el middleware valida el token
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // 6. Validar firma + expiración del token
            if (jwtService.isTokenValid(token, userDetails)) {

                // 7. Poner al usuario autenticado en el contexto de seguridad
                //    Equivalente a $request->setUserResolver() / Auth::setUser() en Laravel
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }

    // ── Extrae el token de dos fuentes posibles ───────────────────────────────
    private String extractToken(HttpServletRequest request) {

        // Fuente 1 — Header "Authorization: Bearer xxx"
        // Para clientes API (Postman, mobile, etc.)
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // Fuente 2 — Cookie HttpOnly "jwt"
        // Para navegadores: el browser la envía automáticamente en cada request
        // Equivalente a cómo Laravel envía la session cookie automáticamente
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }
}
