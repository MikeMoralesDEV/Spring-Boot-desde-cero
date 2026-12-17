package com.example.jwt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Sin Bearer no hay identidad: las reglas de Spring responderán 401 en rutas protegidas.
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String compactToken = authorization.substring("Bearer ".length());
        JwtService.VerifiedToken token;
        try {
            token = jwtService.verify(compactToken);
        } catch (JwtService.InvalidTokenException error) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"error\":\"Token Bearer inválido, caducado o no válido\"}");
            return;
        }

        List<SimpleGrantedAuthority> authorities = token.roles().stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
        // Creamos la autenticación para esta petición con los datos ya verificados.
        // El segundo argumento es null: la contraseña no viaja en el token.
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(token.subject(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }
}
