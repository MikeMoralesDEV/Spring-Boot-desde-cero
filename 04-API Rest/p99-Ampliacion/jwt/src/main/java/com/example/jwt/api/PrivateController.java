package com.example.jwt.api;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PrivateController {
    @GetMapping("/api/privado")
    public ApiDtos.MessageResponse privateMessage(Authentication authentication) {
        // Spring entrega la identidad que el filtro ya ha comprobado.
        // Quitamos ROLE_ únicamente para mostrar los nombres de forma legible.
        List<String> roles = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                .toList();
        return new ApiDtos.MessageResponse(
                "Has presentado un token válido.", authentication.getName(), roles);
    }
}
