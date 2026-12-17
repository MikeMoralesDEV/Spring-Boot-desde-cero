package com.example.apirelacional.controlador;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CsrfControlador {
    // Acceder al token lo genera en la sesión si todavía no existe.
    // La respuesta indica el nombre exacto de la cabecera que Postman debe enviar.
    @GetMapping("/api/csrf")
    public TokenRespuesta csrf(CsrfToken token) {
        return new TokenRespuesta(token.getHeaderName(), token.getToken());
    }

    public record TokenRespuesta(String headerName, String token) {}
}
